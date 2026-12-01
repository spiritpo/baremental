// Service/impl/InstanceServiceImpl.java
package com.example.baremental.Service.impl;

import com.example.baremental.Entity.*;
import com.example.baremental.Entity.dto.InstanceCreateDto;
import com.example.baremental.Entity.dto.InstanceEditDto;
import com.example.baremental.Service.ImageService;
import com.example.baremental.Service.InstanceService;
import com.example.baremental.Service.LinuxCommandService;
import com.example.baremental.Utils.JwtUtil;
import com.example.baremental.mapper.DpuNodesMapper;
import com.example.baremental.mapper.DiskTemplateMapper;
import com.example.baremental.mapper.ImageMapper;
import com.example.baremental.mapper.InstanceMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class InstanceServiceImpl implements InstanceService {

    @Autowired
    private InstanceMapper instanceMapper;

    @Autowired
    private LinuxCommandService linuxCommandService;

    @Autowired
    private ImageService imageService;

    @Autowired
    private DiskTemplateMapper diskTemplateMapper;

    @Autowired
    private ImageMapper imageMapper;

    @Autowired
    private com.example.baremental.mapper.StorageClusterMapper storageClusterMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private DpuNodesMapper dpuNodesMapper;

    @Autowired
    private com.example.baremental.Service.DpuNodesService dpuNodesService;

    @Autowired
    private com.example.baremental.Service.IpmiService ipmiService;

    @Value("${image.upload.path:/data/images/upload}")
    private String uploadPath;

    @Value("${storagemgr.path:storadm}")
    private String storageManagerPath;



    @Value("${dpu.target.port:4421}")
    private Integer dpuTargetPort;

    private static final String DEFAULT_DEVICE = "/dev/stor_001";
    private static final int MIN_VOLUME_SIZE_GB = 30;
    private static final int DEFAULT_NODE_COUNT = 3;
    private final ConcurrentHashMap<Integer, String> startProgress = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Integer, Long> startProgressUpdatedAt = new ConcurrentHashMap<>();
    private static final long START_STAGE_TTL_MS = TimeUnit.MINUTES.toMillis(5);

    @Value("${instance.start.initial_wait_ms:120000}")
    private long startInitialWaitMs;
    @Value("${instance.start.timeout_ms:900000}")
    private long startTimeoutMs;
    @Value("${instance.start.ping_interval_ms:1000}")
    private long startPingIntervalMs;
    @Value("${instance.start.mount_delay_after_ping_ms:10000}")
    private long startMountDelayAfterPingMs;
    @Value("${instance.default.device:/dev/stor_001}")
    private String defaultDevicePath;
    @Value("${dpu.api.access_token:}")
    private String dpuAccessToken;
    @Value("${dpu.api.port:8081}")
    private int dpuApiPort;
    @Value("${dpu.api.curl_timeout_seconds:120}")
    private long dpuCurlTimeoutSeconds;
    @Value("${instance.start.ping_timeout_seconds:10}")
    private long startPingTimeoutSeconds;
    @Value("${dpu.api.get_status_delay_ms:2000}")
    private long dpuGetStatusDelayMs;

    /**
     * 创建实例
     * 流程：
     * 1. 根据源镜像文件名查找已导入的镜像（母盘）
     * 2. 从母盘克隆实例：storadm cluster lun clone -d /dev/stor_001 -l ImgUbuntu2204 -c Instance1
     *    克隆命令会自动创建卷映射和实例卷，无需提前创建
     * 3. 创建卷映射（卷名与实例名相同，存储大小和节点地址与实例相同）
     * 4. 创建实例记录
     */
    @Override
    public Instance createInstance(InstanceCreateDto createDto) throws Exception {
        // 1. 根据源镜像文件名查找镜像（母盘）
        String sourceImage = createDto.getSourceImage();
        if (sourceImage == null || sourceImage.trim().isEmpty()) {
            throw new IllegalArgumentException("源镜像文件名不能为空");
        }

        // 确保镜像文件名有扩展名
        if (!sourceImage.endsWith(".img")) {
            sourceImage = sourceImage + ".img";
        }

        // 查找镜像文件
        Image sourceImageEntity = imageMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Image>()
                        .eq("file_name", sourceImage)
                        .orderByDesc("create_time")
                        .last("LIMIT 1")
        );

        if (sourceImageEntity == null) {
            throw new IllegalArgumentException("找不到镜像文件: " + sourceImage);
        }

        // 获取源镜像的卷名（已导入的镜像已经有对应的卷，即母盘）
        String sourceVolumeName = sourceImageEntity.getVolumeName();
        if (sourceVolumeName == null || sourceVolumeName.isEmpty()) {
            throw new IllegalArgumentException("源镜像未导入，请先导入镜像");
        }

        // 实例卷名使用实例名称（去除特殊字符）
        String instanceVolumeName = createDto.getName().replaceAll("[^a-zA-Z0-9_-]", "_");
        if (instanceVolumeName.isEmpty()) {
            // 如果实例名称为空或无效，使用镜像文件名
            String imageFileName = sourceImageEntity.getFileName();
            instanceVolumeName = imageFileName.substring(0, imageFileName.lastIndexOf('.'));
            instanceVolumeName = instanceVolumeName.replaceAll("[^a-zA-Z0-9_-]", "_");
        }

        System.out.println("=== 开始创建实例 ===");
        System.out.println("实例名称: " + createDto.getName());
        System.out.println("源镜像文件名: " + sourceImage);
        System.out.println("源镜像卷名（母盘）: " + sourceVolumeName);
        System.out.println("实例卷名: " + instanceVolumeName);

        // 尝试从母盘记录获取存储集群信息（优先使用）
        String clstDev = null;
        try {
            DiskTemplate diskTemplate = diskTemplateMapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<DiskTemplate>()
                            .eq("image_id", sourceImageEntity.getImageId())
                            .last("LIMIT 1")
            );

            if (diskTemplate != null && diskTemplate.getStorageClusterId() != null) {
                com.example.baremental.Entity.StorageCluster cluster = 
                        storageClusterMapper.selectById(diskTemplate.getStorageClusterId());
                if (cluster != null && cluster.getName() != null) {
                    clstDev = cluster.getName();
                    // 确保不重复添加 /dev/ 前缀（后续逻辑会统一处理）
                    if (clstDev.startsWith("/dev/")) {
                        clstDev = clstDev.substring(5);
                    }
                    System.out.println("从母盘记录获取到存储集群: " + clstDev);
                }
            }
        } catch (Exception e) {
            System.err.println("获取母盘存储集群信息失败: " + e.getMessage());
        }

        // 获取母盘的设备名称、类型和容量（实时查询LUN信息）
        LunInfo sourceLunInfo = getLunInfoFromSourceImage(sourceVolumeName);
        
        // 如果数据库没查到设备，尝试从实时LUN信息获取
        if (clstDev == null || clstDev.isEmpty()) {
            clstDev = sourceLunInfo != null ? sourceLunInfo.getClstDev() : null;
        }
        
        String lunType = sourceLunInfo != null ? sourceLunInfo.getType() : null;
        int sourceCapacity = sourceLunInfo != null ? sourceLunInfo.getCapacity() : MIN_VOLUME_SIZE_GB;

        if (clstDev == null || clstDev.isEmpty()) {
            // 尝试从所有LUN中获取一个可用的设备名称和类型
            LunInfo lunInfo = getAvailableLunInfo();
            if (lunInfo != null) {
                clstDev = lunInfo.getClstDev();
                if (lunType == null || lunType.isEmpty()) {
                    lunType = lunInfo.getType();
                }
            }
            if (clstDev == null || clstDev.isEmpty()) {
                clstDev = defaultDevicePath;
                System.out.println("警告: 使用默认设备名称 " + clstDev + "，如果创建失败，请检查设备名称是否正确");
            }
        }

        // 如果类型为空，使用默认值
        if (lunType == null || lunType.isEmpty()) {
            lunType = "nvmeof"; // 默认类型
        }

        // 确保设备名称包含 /dev/ 前缀（克隆命令需要带前缀）
        String clstDevForClone = clstDev;
        if (!clstDev.startsWith("/dev/")) {
            clstDevForClone = "/dev/" + clstDev;
        }

        System.out.println("使用的设备名称（克隆命令）: " + clstDevForClone);
        System.out.println("使用的LUN类型: " + lunType);
        System.out.println("母盘容量: " + sourceCapacity + " GB");

        // 2. 从母盘克隆实例：storadm cluster lun clone -d /dev/stor_001 -l ImgUbuntu2204 -c Instance1
        // 克隆命令会自动创建卷映射，无需提前创建
        // -l, --lun string: lun name，源 lun（母盘）
        // -c, --device string: 新lun（实例卷）
        System.out.println("=== 从母盘克隆实例 ===");
        System.out.println("克隆命令: storadm cluster lun clone -d " + clstDevForClone + " -l " + sourceVolumeName + " -c " + instanceVolumeName);
        boolean cloneSuccess = executeCloneCommand(clstDevForClone, sourceVolumeName, instanceVolumeName);

        if (!cloneSuccess) {
            throw new RuntimeException("克隆实例失败");
        }
        System.out.println("实例克隆成功，实例卷名: " + instanceVolumeName);

        // 3. 创建卷映射（卷名与实例名相同，存储大小和节点地址与实例相同）
        System.out.println("=== 创建卷映射 ===");
        System.out.println("卷名: " + instanceVolumeName);
        System.out.println("设备名称: " + clstDev);
        System.out.println("LUN类型: " + lunType);
        System.out.println("卷容量: " + sourceCapacity + " GB");
        System.out.println("节点数量: " + DEFAULT_NODE_COUNT);

        try {
            // 确保设备名称包含 /dev/ 前缀（创建卷映射需要带前缀）
            String clstDevForVolume = clstDev;
            if (!clstDevForVolume.startsWith("/dev/")) {
                clstDevForVolume = "/dev/" + clstDevForVolume;
            }
            createVolumeMapping(instanceVolumeName, clstDevForVolume, lunType, sourceCapacity);
            System.out.println("卷映射创建成功: " + instanceVolumeName);
        } catch (Exception e) {
            System.err.println("创建卷映射失败: " + e.getMessage());
            e.printStackTrace();
            // 如果创建卷映射失败，可以选择继续或抛出异常
            // 这里选择抛出异常，因为这是创建实例的必要步骤
            throw new RuntimeException("创建卷映射失败: " + e.getMessage(), e);
        }

        // 4. 创建实例记录
        Instance instance = new Instance();
        instance.setName(createDto.getName());
        instance.setDescription(createDto.getDescription() != null ? createDto.getDescription() : "");
        instance.setInstanceType(createDto.getInstanceType());
        instance.setNodeId(createDto.getNodeId());
        instance.setSourceImage(sourceImageEntity.getFileName()); // 源镜像文件名
        instance.setCreateTime(LocalDateTime.now());
        instance.setUpdateTime(LocalDateTime.now());
        instance.setStatus("creating"); // 初始状态为创建中

        // 设置创建用户ID
        Integer userId = getCurrentUserId();
        if (userId != null) {
            instance.setUserId(userId);
        } else {
            System.err.println("警告: 无法获取当前用户ID，实例的userId字段将为null");
        }

        instanceMapper.insert(instance);
        System.out.println("实例记录创建成功，实例ID: " + instance.getInstanceId());

        return instance;
    }

    /**
     * 从源镜像的volumeName对应的LUN中获取完整信息（设备名称、类型、容量）
     */
    private LunInfo getLunInfoFromSourceImage(String sourceVolumeName) {
        if (sourceVolumeName == null || sourceVolumeName.isEmpty()) {
            return null;
        }

        try {
            // 查询所有LUN，找到源镜像对应的LUN
            LunResponse allLuns = linuxCommandService.getLun();
            if (allLuns != null && allLuns.getData() != null) {
                for (LunResponse.NvmeofResponseItem item : allLuns.getData()) {
                    if (item != null && item.getLun() != null
                            && sourceVolumeName.equals(item.getLun().getName())) {
                        String clstDev = item.getLun().getclstDev();
                        String type = item.getType();
                        int capacity = item.getLun().getCapacity();

                        if (clstDev != null && !clstDev.isEmpty()) {
                            System.out.println("从源镜像LUN获取到信息 - 设备名称: " + clstDev + ", 类型: " + type + ", 容量: " + capacity + " GB");
                            return new LunInfo(clstDev, type, capacity);
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("查询LUN信息失败: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("警告: 无法从源镜像获取LUN信息，将使用默认值");
        return null;
    }

    /**
     * 从源镜像的volumeName对应的LUN中获取设备名称（保留用于兼容性）
     */
    private String getClstDevFromSourceImage(String sourceVolumeName) {
        LunInfo lunInfo = getLunInfoFromSourceImage(sourceVolumeName);
        return lunInfo != null ? lunInfo.getClstDev() : null;
    }

    /**
     * 从源镜像的volumeName对应的LUN中获取类型（保留用于兼容性）
     */
    private String getLunTypeFromSourceImage(String sourceVolumeName) {
        LunInfo lunInfo = getLunInfoFromSourceImage(sourceVolumeName);
        return lunInfo != null ? lunInfo.getType() : null;
    }

    /**
     * LUN信息类
     */
    private static class LunInfo {
        private String clstDev;
        private String type;
        private int capacity;

        public LunInfo(String clstDev, String type) {
            this.clstDev = clstDev;
            this.type = type;
            this.capacity = MIN_VOLUME_SIZE_GB; // 默认容量
        }

        public LunInfo(String clstDev, String type, int capacity) {
            this.clstDev = clstDev;
            this.type = type;
            this.capacity = capacity;
        }

        public String getClstDev() {
            return clstDev;
        }

        public String getType() {
            return type;
        }

        public int getCapacity() {
            return capacity;
        }
    }

    /**
     * 从所有LUN中获取一个可用的设备名称和类型
     */
    private LunInfo getAvailableLunInfo() {
        try {
            LunResponse allLuns = linuxCommandService.getLun();
            if (allLuns != null && allLuns.getData() != null && !allLuns.getData().isEmpty()) {
                // 获取第一个LUN的设备名称和类型
                LunResponse.NvmeofResponseItem firstItem = allLuns.getData().get(0);
                if (firstItem != null && firstItem.getLun() != null) {
                    String clstDev = firstItem.getLun().getclstDev();
                    String type = firstItem.getType();
                    int capacity = firstItem.getLun().getCapacity();
                    if (clstDev != null && !clstDev.isEmpty()) {
                        System.out.println("从现有LUN获取到设备名称: " + clstDev + ", 类型: " + type + ", 容量: " + capacity + " GB");
                        return new LunInfo(clstDev, type, capacity);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("查询LUN列表失败: " + e.getMessage());
        }
        return null;
    }

    /**
     * 创建卷映射
     * 直接调用 LinuxCommandService.createLun() 方法创建卷映射
     *
     * @param volumeName 卷名（LUN名）
     * @param clstDev 设备名称
     * @param lunType LUN类型
     * @param capacity 卷容量（GB）
     * @throws RuntimeException 如果创建失败
     */
    private void createVolumeMapping(String volumeName, String clstDev, String lunType, int capacity) throws Exception {
        System.out.println("创建卷映射 - 卷名: " + volumeName + ", 设备: " + clstDev + ", 类型: " + lunType + ", 容量: " + capacity + " GB");

        // 构建LUN创建请求
        LunCreateRequest.Lun lun = new LunCreateRequest.Lun();
        lun.setName(volumeName);
        lun.setclstDev(clstDev);
        lun.setCapacity(capacity);

        LunCreateRequest lunCreateRequest = new LunCreateRequest();
        lunCreateRequest.setLun(lun);
        lunCreateRequest.setNumber(DEFAULT_NODE_COUNT); // 3个节点
        lunCreateRequest.setType(lunType);

        List<LunCreateRequest> requestList = new ArrayList<>();
        requestList.add(lunCreateRequest);

        // 直接调用 LinuxCommandService 的 createLun 方法
        LunCreateResponse createResponse = linuxCommandService.createLun(requestList);
        if (createResponse == null || createResponse.getCode() != 200) {
            String errorMsg = createResponse != null ? createResponse.getMsg() : "创建卷映射失败：响应为空";
            System.err.println("创建卷映射失败: " + errorMsg);
            throw new RuntimeException("创建卷映射失败: " + errorMsg);
        }
        System.out.println("卷映射创建成功: " + volumeName + "，大小: " + capacity + " GB");
    }

    /**
     * 执行 storadm cluster lun clone 命令
     * 命令格式: storadm cluster lun clone -d /dev/{设备名} -l {源卷名（母盘）} -c {新lun（实例卷）}
     * -l, --lun string: lun name，源 lun（母盘）
     * -c, --device string: 新lun（实例卷）
     */
    private boolean executeCloneCommand(String device, String sourceVolumeName, String cloneVolumeName) {
        try {
            String command = String.format("%s cluster lun clone -d %s -l %s -c %s",
                    storageManagerPath, device, sourceVolumeName, cloneVolumeName);

            System.out.println("=== 执行克隆命令 ===");
            System.out.println("执行命令: " + command);
            System.out.println("设备: " + device);
            System.out.println("源卷名（母盘）: " + sourceVolumeName);
            System.out.println("新lun（实例卷）: " + cloneVolumeName);

            ProcessBuilder processBuilder = new ProcessBuilder();
            processBuilder.command("bash", "-c", command);
            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();

            // 读取输出
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream())
            );
            String line;
            StringBuilder output = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
                System.out.println("命令输出: " + line);
            }

            // 等待命令执行完成（克隆可能需要较长时间，设置5分钟超时）
            boolean finished = process.waitFor(5, java.util.concurrent.TimeUnit.MINUTES);

            if (!finished) {
                process.destroyForcibly();
                System.err.println("克隆命令超时");
                return false;
            }

            int exitCode = process.exitValue();
            System.out.println("命令退出码: " + exitCode);
            System.out.println("命令输出: " + output.toString());

            if (exitCode != 0) {
                System.err.println("克隆命令执行失败，退出码: " + exitCode);
                return false;
            }

            return true;
        } catch (Exception e) {
            System.err.println("执行克隆命令异常: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 执行 storadm cluster lun backup import 命令
     * 将镜像导入到指定的LUN中成为母盘
     */
    private boolean executeImportCommand(String imagePath, String volumeName) {
        try {
            java.nio.file.Path path = java.nio.file.Paths.get(imagePath);
            String imageName = path.getFileName().toString();

            // 构建命令: storadm cluster lun backup import -d /dev/{volumeName} -f {imageName}
            String command = String.format("%s cluster lun backup import -d /dev/%s -f %s",
                    storageManagerPath, volumeName, imageName);

            System.out.println("=== 执行镜像导入命令 ===");
            System.out.println("执行命令: " + command);
            System.out.println("文件路径: " + imagePath);
            System.out.println("卷名(LUN): " + volumeName);
            System.out.println("工作目录: " + uploadPath);

            ProcessBuilder processBuilder = new ProcessBuilder();
            processBuilder.command("bash", "-c", command);
            processBuilder.directory(new File(uploadPath));
            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();

            // 读取输出
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream())
            );
            String line;
            StringBuilder output = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }

            boolean finished = process.waitFor(60, java.util.concurrent.TimeUnit.SECONDS);

            if (!finished) {
                process.destroyForcibly();
                System.err.println("导入命令超时");
                return false;
            }

            int exitCode = process.exitValue();
            System.out.println("命令退出码: " + exitCode);
            System.out.println("命令输出: " + output.toString());

            // 根据具体错误码提供更详细的提示
            if (exitCode == 14) {
                System.err.println("错误：镜像文件可能已损坏，请检查文件完整性");
                return false;
            }

            if (exitCode == 22) {
                System.err.println("错误：LUN大小不匹配");
                return false;
            }

            return exitCode == 0;
        } catch (Exception e) {
            System.err.println("执行导入命令异常: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 获取实例列表
     */
    @Override
    public List<Instance> getAllInstances() {
        return instanceMapper.selectList(null);
    }

    /**
     * 获取实例详情
     */
    @Override
    public Instance getInstanceById(Integer instanceId) {
        return instanceMapper.selectById(instanceId);
    }

    /**
     * 编辑实例
     */
    @Override
    public Instance updateInstance(InstanceEditDto editDto) {
        Instance instance = instanceMapper.selectById(editDto.getInstanceId());
        if (instance == null) {
            throw new IllegalArgumentException("实例不存在");
        }

        instance.setName(editDto.getName());
        instance.setDescription(editDto.getDescription());
        instance.setInstanceType(editDto.getInstanceType());
        instance.setNodeId(editDto.getNodeId());
        instance.setUpdateTime(LocalDateTime.now());

        instanceMapper.updateById(instance);
        return instance;
    }

    /**
     * 删除实例
     * 流程：
     * 1. curl 删除 map target
     * 2. storadm close 卷
     * 3. storadm remove 卷
     * 4. 删除数据库记录（命令报不存在可忽略）
     */
    @Override
    public boolean deleteInstance(Integer instanceId) throws Exception {
        Instance instance = instanceMapper.selectById(instanceId);
        if (instance == null) {
            return false;
        }

        try {
            if (instance.getNodeId() != null) {
                DpuNodes node = dpuNodesMapper.selectById(instance.getNodeId());
                if (node != null && node.getStorageNetwork() != null && !node.getStorageNetwork().isBlank()) {
                    try {
                        linuxCommandService.deleteDpuByHost(node.getStorageNetwork());
                    } catch (Exception ignore) {
                    }
                }
            }
            // 从实例名称推断克隆卷名（克隆卷名就是实例名称去除特殊字符）
            String cloneVolumeName = instance.getName().replaceAll("[^a-zA-Z0-9_-]", "_");
            if (cloneVolumeName == null || cloneVolumeName.isEmpty()) {
                throw new IllegalArgumentException("实例名称无效，无法确定卷名");
            }

            System.out.println("=== 开始删除实例 ===");
            System.out.println("实例ID: " + instanceId);
            System.out.println("实例名称: " + instance.getName());
            System.out.println("实例卷名: " + cloneVolumeName);
            System.out.println("当前状态: " + instance.getStatus());

            // 获取设备名称
            String clstDev = null;
            if (instance.getSourceImage() != null) {
                // 从源镜像文件名查找镜像，获取volumeName
                Image sourceImageEntity = imageMapper.selectOne(
                        new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Image>()
                                .eq("file_name", instance.getSourceImage())
                                .orderByDesc("create_time")
                                .last("LIMIT 1")
                );
                if (sourceImageEntity != null && sourceImageEntity.getVolumeName() != null) {
                    LunInfo lunInfo = getLunInfoFromSourceImage(sourceImageEntity.getVolumeName());
                    if (lunInfo != null) {
                        clstDev = lunInfo.getClstDev();
                    }
                }
            }

            if (clstDev == null || clstDev.isEmpty()) {
                LunInfo lunInfo = getAvailableLunInfo();
                if (lunInfo != null) {
                    clstDev = lunInfo.getClstDev();
                }
                if (clstDev == null || clstDev.isEmpty()) {
                    clstDev = "stor_001";
                }
            }

            // 确保设备名称包含 /dev/ 前缀
            String clstDevWithPrefix = clstDev.startsWith("/dev/") ? clstDev : "/dev/" + clstDev;
            System.out.println("使用的设备名称: " + clstDevWithPrefix);

            // 依次执行：删除 map target -> close -> remove
            deleteLunWithCommands(cloneVolumeName, clstDevWithPrefix);

            // 4. 删除数据库记录
            instanceMapper.deleteById(instanceId);
            System.out.println("实例记录删除成功，实例ID: " + instanceId);

            return true;
        } catch (Exception e) {
            System.err.println("删除实例失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 依次删除 map target、关闭卷、删除卷（若报不存在则跳过继续）
     */
    private void deleteLunWithCommands(String lunName, String deviceWithPrefix) {
        // 1. 删除 map target
        String jsonData = String.format("[{\"lun\":{\"name\": \"%s\", \"clstDev\": \"%s\"}}]", lunName, deviceWithPrefix);
        String curlCommand = String.format(
                "curl --request DELETE -H 'Accept: application/json' -H 'ACCESS-TOKEN: " + dpuAccessToken + "' " +
                        "-w \"\\n#-> HTTP_CODE = <%%{http_code}>\\n\" " +
                        "http://localhost:8083/sfadmctl/v0/maptargets/remove --data '%s'",
                jsonData);
        runCommandIgnoreError(curlCommand, "删除 map target");

        // 2. 关闭卷
        String closeCommand = String.format("%s cluster lun close -d %s -l %s", storageManagerPath, deviceWithPrefix, lunName);
        runCommandIgnoreError(closeCommand, "关闭卷");

        // 3. 删除卷
        String removeCommand = String.format("%s cluster lun remove -d %s -l %s", storageManagerPath, deviceWithPrefix, lunName);
        runCommandIgnoreError(removeCommand, "删除卷");
    }

    @Override
    public boolean startInstance(Integer instanceId) throws Exception {
        Instance instance = instanceMapper.selectById(instanceId);
        if (instance == null) {
            throw new IllegalArgumentException("实例不存在");
        }
        if (instance.getNodeId() == null || instance.getNodeId() <= 0) {
            throw new IllegalArgumentException("实例未绑定DPU节点");
        }
        DpuNodes node = dpuNodesMapper.selectById(instance.getNodeId());
        if (node == null) {
            throw new IllegalArgumentException("绑定的DPU节点不存在");
        }
        String storageIp = node.getStorageNetwork();
        if (storageIp == null || storageIp.isBlank()) {
            throw new IllegalArgumentException("绑定的DPU节点未配置存储网IP");
        }

        long start = System.currentTimeMillis();
        long timeout = startTimeoutMs;
        try {
            com.example.baremental.Entity.IpmiResponse statusResp = ipmiService.getStatus(instance.getNodeId());
            boolean isOn = false;
            if (statusResp != null && statusResp.getData() != null) {
                String text = String.valueOf(statusResp.getData()).toLowerCase();
                isOn = text.contains("on");
            }
            com.example.baremental.Entity.IpmiResponse ipmiResp;
            if (isOn) {
                setStartStage(instanceId, "cycle");
                ipmiResp = ipmiService.powerCycle(instance.getNodeId());
            } else {
                setStartStage(instanceId, "power_on");
                ipmiResp = ipmiService.powerOn(instance.getNodeId());
            }
            if (ipmiResp == null) {
                System.err.println("IPMI操作失败: 响应为空");
                setStartStage(instanceId, "error");
                return false;
            }
            System.out.println("IPMI返回: code=" + ipmiResp.getCode() + ", msg=" + ipmiResp.getMsg());
            if (ipmiResp.getCode() != 200) {
                System.err.println("IPMI电源操作失败: " + ipmiResp.getMsg());
                setStartStage(instanceId, "error");
                return false;
            }
        } catch (Exception e) {
            System.err.println("IPMI电源操作异常: " + e.getMessage());
            setStartStage(instanceId, "error");
            return false;
        }
        setStartStage(instanceId, "wait_60s");
        Thread.sleep(startInitialWaitMs);
        boolean reachable = false;
        setStartStage(instanceId, "pinging");
        while (System.currentTimeMillis() - start < timeout) {
            reachable = pingOnce(storageIp);
            if (reachable) break;
            Thread.sleep(startPingIntervalMs);
        }
        if (!reachable) {
            System.err.println("网络不可达: 存储网IP " + storageIp + " 在限定时间内未连通");
            setStartStage(instanceId, "timeout");
            return false;
        }
        setStartStage(instanceId, "ping_ok");
        Thread.sleep(startMountDelayAfterPingMs);
        setStartStage(instanceId, "mounting");
        while (System.currentTimeMillis() - start < timeout) {
            try {
                boolean ok = mountInstance(instanceId);
                if (ok) {
                    setStartStage(instanceId, "mounted");
                    return true;
                }
            } catch (Exception e) {
                System.err.println("挂载过程异常: " + e.getMessage());
                // 如果实际已经挂载成功，直接标记为成功防止前端持续轮询
                try {
                    boolean mounted = checkInitiatorMounted(storageIp);
                    if (mounted) {
                        setStartStage(instanceId, "mounted");
                        return true;
                    }
                } catch (Exception ignore) {
                }
            }
            Thread.sleep(startPingIntervalMs);
        }
        setStartStage(instanceId, "timeout");
        return false;
    }

    @Override
    public void startInstanceAsync(Integer instanceId) {
        setStartStage(instanceId, "cycle");
        new Thread(() -> {
            try {
                boolean ok = startInstance(instanceId);
                if (!ok) {
                    setStartStage(instanceId, "timeout");
                }
            } catch (IllegalArgumentException e) {
                setStartStage(instanceId, "error");
            } catch (Exception e) {
                setStartStage(instanceId, "error");
            }
        }, "start-instance-" + instanceId).start();
    }

    @Override
    public String getStartProgress(Integer instanceId) {
        String stage = resolveStageWithFallback(instanceId);
        if (stage == null || stage.isBlank()) {
            return "idle";
        }
        return stage;
    }

    @Override
    public void syncInstanceStatuses() {
        List<Instance> instances = instanceMapper.selectList(null);
        if (instances == null || instances.isEmpty()) {
            return;
        }
        for (Instance inst : instances) {
            try {
                Integer nodeId = inst.getNodeId();
                if (nodeId == null || nodeId <= 0) {
                    continue;
                }
                DpuNodes node = dpuNodesMapper.selectById(nodeId);
                if (node == null) {
                    continue;
                }
                String host = node.getStorageNetwork();
                if (host == null || host.isBlank()) {
                    continue;
                }
                boolean mounted = checkInitiatorMounted(host);
                String targetStatus = mounted ? "running" : "stopped";
                if (!targetStatus.equals(inst.getStatus())) {
                    inst.setStatus(targetStatus);
                    inst.setUpdateTime(LocalDateTime.now());
                    instanceMapper.updateById(inst);
                    System.out.println("同步实例状态: instanceId=" + inst.getInstanceId() + ", status=" + targetStatus);
                }
            } catch (Exception e) {
                System.err.println("同步实例状态失败: instanceId=" + inst.getInstanceId() + ", error=" + e.getMessage());
            }
        }
    }

    private boolean pingOnce(String ip) throws Exception {
        List<String> command = buildPingCommand(ip);
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
        }
        boolean finished = process.waitFor(startPingTimeoutSeconds, TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            System.err.println("Ping超时: 命令未在" + startPingTimeoutSeconds + "秒内返回");
            return false;
        }
        int exitCode = process.exitValue();
        if (exitCode != 0) {
            System.err.println("Ping失败: 退出码=" + exitCode + ", 输出=" + output.toString());
        }
        return exitCode == 0;
    }

    private List<String> buildPingCommand(String ip) {
        String os = System.getProperty("os.name").toLowerCase();
        List<String> command = new ArrayList<>();
        if (os.contains("win")) {
            command.add("cmd");
            command.add("/c");
            command.add(String.format("ping -n 2 -w 2000 %s", ip));
        } else {
            command.add("bash");
            command.add("-c");
            command.add(String.format("ping -c 2 -W 2 %s", ip));
        }
        return command;
    }

    /**
     * 执行命令，若报不存在等错误仅记录日志不中断后续流程
     */
    private void runCommandIgnoreError(String command, String actionName) {
        try {
            System.out.println("=== " + actionName + " ===");
            System.out.println("执行命令: " + command);

            ProcessBuilder processBuilder = new ProcessBuilder();
            processBuilder.command("bash", "-c", command);
            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            StringBuilder output = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
                System.out.println("命令输出: " + line);
            }

            boolean finished = process.waitFor(2, java.util.concurrent.TimeUnit.MINUTES);
            if (!finished) {
                process.destroyForcibly();
                System.err.println(actionName + " 命令超时，继续后续步骤");
                return;
            }

            int exitCode = process.exitValue();
            System.out.println("命令退出码: " + exitCode);
            System.out.println("命令输出: " + output.toString());

            if (exitCode != 0 && !output.toString().contains("不存在")) {
                System.err.println(actionName + " 命令执行返回非0，已记录日志但继续后续步骤");
            }
        } catch (Exception e) {
            System.err.println(actionName + " 命令异常: " + e.getMessage());
            e.printStackTrace();
        }
    }


    /**
     * 获取当前用户ID
     * 从请求的JWT token中提取用户ID
     *
     * @return 用户ID，如果无法获取则返回null
     */
    private Integer getCurrentUserId() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return null;
            }

            HttpServletRequest request = attributes.getRequest();
            String token = getTokenFromRequest(request);

            if (token != null && jwtUtil.isValidToken(token)) {
                return jwtUtil.getUserIdFromToken(token);
            }
        } catch (Exception e) {
            System.err.println("获取当前用户ID失败: " + e.getMessage());
        }
        return null;
    }

    /**
     * 从请求中获取Token
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    /**
     * 挂载卷
     */
    @Override
    public boolean mountVolume(Integer instanceId, String volumeId) throws Exception {
        Instance instance = instanceMapper.selectById(instanceId);
        if (instance == null) {
            throw new IllegalArgumentException("实例不存在");
        }

        // 更新实例的卷ID
        instance.setUpdateTime(LocalDateTime.now());
        instanceMapper.updateById(instance);

        System.out.println("卷挂载成功，实例ID: " + instanceId + ", 卷ID: " + volumeId);
        return true;
    }

    /**
     * 挂载实例到服务器
     * 将实例挂载到服务器上，挂载成功后更新实例状态为running
     */
    @Override
    public boolean mountInstance(Integer instanceId) throws Exception {
        Instance instance = instanceMapper.selectById(instanceId);
        if (instance == null) {
            throw new IllegalArgumentException("实例不存在");
        }

        // 检查实例当前状态
        String currentStatus = instance.getStatus();
        if ("running".equals(currentStatus) || "mounted".equals(currentStatus)) {
            throw new IllegalArgumentException("实例已经处于挂载状态，无需重复挂载");
        }

        if ("deleted".equals(currentStatus)) {
            throw new IllegalArgumentException("实例已删除，无法挂载");
        }

        System.out.println("=== 开始挂载实例到服务器 ===");
        System.out.println("实例ID: " + instanceId);
        System.out.println("实例名称: " + instance.getName());
        System.out.println("当前状态: " + currentStatus);

        String initiatorHost = null;
        if (instance.getNodeId() != null) {
            DpuNodes node = dpuNodesMapper.selectById(instance.getNodeId());
            if (node != null) {
                initiatorHost = node.getStorageNetwork();
            }
        }
        if (initiatorHost == null || initiatorHost.isBlank()) {
            throw new IllegalArgumentException("未绑定有效的DPU节点或该节点未配置存储网IP");
        }

        // 从实例名称推断实例卷名（与创建时保持一致）
        String instanceVolumeName = instance.getName().replaceAll("[^a-zA-Z0-9_-]", "_");
        if (instanceVolumeName.isEmpty()) {
            throw new IllegalArgumentException("实例名称无效，无法确定卷名");
        }

        if ("running".equals(currentStatus) || "mounted".equals(currentStatus)) {
            boolean actualMounted = checkInitiatorMounted(initiatorHost);
            if (!actualMounted) {
                System.err.println("实例状态与实际挂载不一致，重置状态并执行重新挂载");
                instance.setStatus("stopped");
                instance.setUpdateTime(LocalDateTime.now());
                instanceMapper.updateById(instance);
            } else {
                throw new IllegalArgumentException("实例已经处于挂载状态，无需重复挂载");
            }
        }

        // 获取设备名称
        String clstDev = null;
        if (instance.getSourceImage() != null) {
            // 从源镜像获取设备信息
            Image sourceImageEntity = imageMapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Image>()
                            .eq("file_name", instance.getSourceImage())
                            .orderByDesc("create_time")
                            .last("LIMIT 1")
            );
            if (sourceImageEntity != null && sourceImageEntity.getVolumeName() != null) {
                LunInfo lunInfo = getLunInfoFromSourceImage(sourceImageEntity.getVolumeName());
                if (lunInfo != null) {
                    clstDev = lunInfo.getClstDev();
                }
            }
        }

        if (clstDev == null || clstDev.isEmpty()) {
            LunInfo lunInfo = getAvailableLunInfo();
            if (lunInfo != null) {
                clstDev = lunInfo.getClstDev();
            }
            if (clstDev == null || clstDev.isEmpty()) {
                clstDev = defaultDevicePath;
            }
        }

        // 确保设备名称包含 /dev/ 前缀
        String clstDevForMount = clstDev;
        if (!clstDev.startsWith("/dev/")) {
            clstDevForMount = "/dev/" + clstDev;
        }

        System.out.println("实例卷名: " + instanceVolumeName);
        System.out.println("挂载使用的实例名(nqnName): " + instance.getName());
        System.out.println("设备名称: " + clstDevForMount);

        // 执行挂载操作，通过 DPU 接口发起挂载请求（目标主机为绑定节点的存储网IP）
        boolean mountSuccess = executeMountCommand(clstDevForMount, instance.getName(), initiatorHost);

        if (!mountSuccess) {
            // 挂载失败，更新状态为error
            instance.setStatus("error");
            instance.setUpdateTime(LocalDateTime.now());
            instanceMapper.updateById(instance);
            throw new RuntimeException("挂载实例失败");
        }

        // 挂载成功，更新实例状态为running
        instance.setStatus("running");
        instance.setUpdateTime(LocalDateTime.now());
        instanceMapper.updateById(instance);

        // 记录实例挂载到 dpu_nodes 表的 dpu_os_IP 字段（存储实例名称）
        try {
            if (instance.getNodeId() != null && instance.getNodeId() > 0) {
                dpuNodesService.updateOsMountByNodeId(instance.getNodeId(), instance.getName());
            }
        } catch (Exception e) {
            System.err.println("更新 DPU 实例挂载记录失败: " + e.getMessage());
        }

        System.out.println("实例挂载成功，实例ID: " + instanceId + ", 状态已更新为: running");
        return true;
    }

    /**
     * 执行挂载实例的命令
     * 使用 curl 命令替代原有的 DPU 服务调用
     *
     * @param device 设备名称（如 /dev/stor_001）
     * @param instanceName 实例名（用于 nqnName）
     * @param initiatorHost DPU 发起端主机地址
     * @return 是否挂载成功
     */
    private boolean executeMountCommand(String device, String instanceName, String initiatorHost) {
        try {
            System.out.println("=== 通过 curl 命令挂载实例 ===");
            System.out.println("设备: " + device);
            System.out.println("实例名: " + instanceName);
            System.out.println("DPU 发起端主机: " + initiatorHost);

            // 构建 curl 命令
            String curlCommand = String.format(
                    "curl -k --request POST " +
                            "-H 'Accept: application/json' " +
                            "-H 'ACCESS-TOKEN:%s' " +
                            "-w \"\\n#->HTTP_CODE=<%%{http_code}>\\n\" " +
                            "https://%s:%d/initiator " +
                            "--data '{\"Luns\":[{\"nqnName\":\"%s\",\"clstDev\":\"%s\",\"type\":\"nvmeof\"}]}'",
                    dpuAccessToken, initiatorHost, dpuApiPort, instanceName, device
            );

            String redacted = curlCommand.replace(dpuAccessToken, "****");
            System.out.println("执行命令: " + redacted);

            ProcessBuilder processBuilder = new ProcessBuilder();
            processBuilder.command("bash", "-c", curlCommand);
            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();

            // 读取输出
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream())
            );
            String line;
            StringBuilder output = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
                System.out.println("命令输出: " + line);
            }

            boolean finished = process.waitFor(dpuCurlTimeoutSeconds, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                System.err.println("挂载命令超时: 等待" + dpuCurlTimeoutSeconds + "秒");
                return false;
            }

            int exitCode = process.exitValue();
            System.out.println("命令退出码: " + exitCode);
            System.out.println("完整输出: " + output.toString());

            java.util.regex.Pattern p = java.util.regex.Pattern.compile("#->HTTP_CODE=<(\\d+)>");
            java.util.regex.Matcher m = p.matcher(output.toString());
            int httpCode = -1;
            if (m.find()) {
                try {
                    httpCode = Integer.parseInt(m.group(1));
                } catch (NumberFormatException ignore) {
                }
            }
            if (exitCode != 0) {
                System.err.println("挂载失败: 退出码非0, 退出码=" + exitCode);
            }
            if (httpCode != 200) {
                if (httpCode == 401 || httpCode == 403) {
                    System.err.println("挂载失败: 认证失败或令牌无效, HTTP_CODE=" + httpCode);
                } else if (httpCode == 404) {
                    System.err.println("挂载失败: 接口路径不存在, HTTP_CODE=404");
                } else if (httpCode >= 500) {
                    System.err.println("挂载失败: DPU服务内部错误, HTTP_CODE=" + httpCode);
                } else if (httpCode != -1) {
                    System.err.println("挂载失败: 非成功HTTP状态, HTTP_CODE=" + httpCode);
                } else {
                    System.err.println("挂载失败: 未解析到HTTP状态码");
                }
            }
            boolean ok = exitCode == 0 && httpCode == 200;
            if (!ok) {
                String tail = output.length() > 1024 ? output.substring(output.length() - 1024) : output.toString();
                System.err.println("挂载失败调试: 主机=" + initiatorHost + ", 设备=" + device + ", 实例=" + instanceName + ", 输出尾部=" + tail);
            }
            if (!ok) {
                return false;
            }
            try {
                Thread.sleep(dpuGetStatusDelayMs);
            } catch (InterruptedException ignore) {
            }
            boolean mounted = checkInitiatorMounted(initiatorHost);
            if (!mounted) {
                System.err.println("挂载状态检查失败: GET返回为空挂载, 主机=" + initiatorHost);
            }
            return mounted;

        } catch (Exception e) {
            System.err.println("通过 curl 命令挂载实例异常: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private boolean checkInitiatorMounted(String initiatorHost) {
        try {
            String curlGet = String.format(
                    "curl -k --request GET " +
                            "-H 'Accept: application/json' " +
                            "-H 'ACCESS-TOKEN:%s' " +
                            "-w \"\\n#->HTTP_CODE=<%%{http_code}>\\n\" " +
                            "https://%s:%d/initiator",
                    dpuAccessToken, initiatorHost, dpuApiPort
            );
            String redacted = curlGet.replace(dpuAccessToken, "****");
            System.out.println("执行状态查询: " + redacted);
            ProcessBuilder pb = new ProcessBuilder();
            pb.command("bash", "-c", curlGet);
            pb.redirectErrorStream(true);
            Process process = pb.start();
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }
            boolean finished = process.waitFor(dpuCurlTimeoutSeconds, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                System.err.println("状态查询超时: 等待" + dpuCurlTimeoutSeconds + "秒");
                return false;
            }
            int exitCode = process.exitValue();
            String out = output.toString();
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("#->HTTP_CODE=<(\\d+)>").matcher(out);
            int httpCode = -1;
            if (m.find()) {
                try {
                    httpCode = Integer.parseInt(m.group(1));
                } catch (NumberFormatException ignore) {
                }
            }
            if (exitCode != 0 || httpCode != 200) {
                System.err.println("状态查询失败: 退出码=" + exitCode + ", HTTP_CODE=" + httpCode);
                return false;
            }
            java.util.regex.Matcher statusM = java.util.regex.Pattern.compile("\"status\"\\s*:\\s*(\\d+)").matcher(out);
            int status = -1;
            if (statusM.find()) {
                try {
                    status = Integer.parseInt(statusM.group(1));
                } catch (NumberFormatException ignore) {
                }
            }
            if (status == 3) {
                return true;
            }
            java.util.regex.Matcher ctrlsM = java.util.regex.Pattern.compile("\"NvmeCtrls\"\\s*:\\s*\\[(.*?)\\]", java.util.regex.Pattern.DOTALL).matcher(out);
            if (ctrlsM.find()) {
                String ctrlsContent = ctrlsM.group(1);
                if (ctrlsContent != null && ctrlsContent.trim().length() > 0) {
                    return true;
                }
            }
            if (out.contains("\"NvmeCtrls\":null")) {
                return false;
            }
            return false;
        } catch (Exception e) {
            System.err.println("状态查询异常: " + e.getMessage());
            return false;
        }
    }

    /**
     * 统一更新启动阶段并记录时间，便于过期清理
     */
    private void setStartStage(Integer instanceId, String stage) {
        startProgress.put(instanceId, stage);
        startProgressUpdatedAt.put(instanceId, System.currentTimeMillis());
    }

    /**
     * 读取阶段时增加兜底：如果内存中没有阶段，但实例已运行且确认挂载，则返回 mounted，
     * 同时对终态阶段设置简单的过期清理，避免下次查询继续轮询。
     */
    private String resolveStageWithFallback(Integer instanceId) {
        String stage = startProgress.get(instanceId);
        Long updatedAt = startProgressUpdatedAt.get(instanceId);

        boolean needRefreshFromActualState = stage == null;

        // 如果是终态且超时，清理缓存；如果是非终态但长时间未更新，也尝试通过实际状态刷新，避免卡在中间态导致前端一直轮询
        if (stage != null) {
            long now = System.currentTimeMillis();
            boolean isTerminal = isTerminalStage(stage);
            boolean expired = updatedAt != null && now - updatedAt > START_STAGE_TTL_MS;
            if (isTerminal && expired) {
                startProgress.remove(instanceId);
                startProgressUpdatedAt.remove(instanceId);
                stage = null;
                needRefreshFromActualState = true;
            } else if (!isTerminal && (updatedAt == null || expired)) {
                needRefreshFromActualState = true;
            }
        }

        if (needRefreshFromActualState) {
            try {
                Instance inst = instanceMapper.selectById(instanceId);
                if (inst != null && "running".equalsIgnoreCase(inst.getStatus())) {
                    DpuNodes node = inst.getNodeId() != null ? dpuNodesMapper.selectById(inst.getNodeId()) : null;
                    String host = node != null ? node.getStorageNetwork() : null;
                    if (host != null && !host.isBlank() && checkInitiatorMounted(host)) {
                        setStartStage(instanceId, "mounted");
                        return "mounted";
                    }
                }
            } catch (Exception ignore) {
            }
        }

        return stage;
    }

    private boolean isTerminalStage(String stage) {
        if (stage == null) return false;
        String s = stage.toLowerCase();
        return "mounted".equals(s) || "timeout".equals(s) || "error".equals(s);
    }

}
