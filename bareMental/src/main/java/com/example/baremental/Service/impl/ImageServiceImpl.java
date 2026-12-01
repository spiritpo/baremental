// Service/impl/ImageServiceImpl.java
package com.example.baremental.Service.impl;

import com.example.baremental.Entity.DiskTemplate;
import com.example.baremental.Entity.Image;
import com.example.baremental.Entity.LunCreateRequest;
import com.example.baremental.Entity.LunCreateResponse;
import com.example.baremental.Entity.LunQueryRequest;
import com.example.baremental.Entity.LunRemoveResponse;
import com.example.baremental.Entity.LunResponse;
import com.example.baremental.Entity.dto.VolumeToMasterDto;
import com.example.baremental.Entity.dto.ImageUploadDto;
import com.example.baremental.Service.ImageService;
import com.example.baremental.Service.LinuxCommandService;
import com.example.baremental.mapper.DiskTemplateMapper;
import com.example.baremental.mapper.ImageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Service
public class ImageServiceImpl implements ImageService {

    @Autowired
    private ImageMapper imageMapper;

    @Autowired
    private DiskTemplateMapper diskTemplateMapper;

    @Autowired
    private com.example.baremental.mapper.StorageClusterMapper storageClusterMapper;

    @Autowired
    private LinuxCommandService linuxCommandService;

    @Value("${image.upload.path:/data/images/upload}")
    private String uploadPath;

    @Value("${image.export.path:/data/images/export}")
    private String exportPath;

    @Value("${storagemgr.path:storadm}")
    private String storageManagerPath;

    @Override
    public DiskTemplate promoteVolumeToMaster(VolumeToMasterDto dto) {
        // 1. 验证参数
        if (dto.getVolumeName() == null || dto.getVolumeName().isEmpty()) {
            throw new IllegalArgumentException("卷名不能为空");
        }

        // 2. 检查母盘是否已存在
        DiskTemplate existing = diskTemplateMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<DiskTemplate>()
                        .eq("volume_name", dto.getVolumeName())
        );
        if (existing != null) {
            throw new IllegalArgumentException("该卷已经是母盘");
        }

        // 3. 获取存储集群ID
        Integer storageClusterId = null;
        if (dto.getStorageClusterName() != null) {
            com.example.baremental.Entity.StorageCluster cluster = storageClusterMapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.example.baremental.Entity.StorageCluster>()
                            .eq("name", dto.getStorageClusterName())
            );
            if (cluster != null) {
                storageClusterId = cluster.getId();
            }
        }

        // 4. 创建母盘记录（不在镜像管理中创建虚拟镜像文件）
        DiskTemplate diskTemplate = new DiskTemplate();
        diskTemplate.setName(dto.getName() != null ? dto.getName() : dto.getVolumeName());
        diskTemplate.setDescription(dto.getDescription());
        diskTemplate.setVolumeName(dto.getVolumeName());
        diskTemplate.setStorageClusterId(storageClusterId);
        diskTemplate.setMasterDiskSize(dto.getCapacity());
        diskTemplate.setCreateTime(LocalDateTime.now());
        diskTemplate.setUpdateTime(LocalDateTime.now());
        // 标记类型为 volume（来源为卷）
        diskTemplate.setFileType("volume");

        diskTemplateMapper.insert(diskTemplate);
        
        return diskTemplate;
    }

    @Override
    public boolean demoteVolumeFromMaster(String volumeName) {
        if (volumeName == null || volumeName.isEmpty()) {
            return false;
        }

        // 1. 查找母盘记录
        DiskTemplate diskTemplate = diskTemplateMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<DiskTemplate>()
                        .eq("volume_name", volumeName)
        );

        if (diskTemplate == null) {
            return false;
        }

        // 2. 查找关联的镜像记录
        Image image = null;
        if (diskTemplate.getImageId() != null) {
            image = imageMapper.selectById(diskTemplate.getImageId());
        }

        // 3. 删除母盘记录
        diskTemplateMapper.deleteById(diskTemplate.getTemplateId());

        // 4. 如果是volume类型的虚拟镜像，也一并删除
        if (image != null && "volume".equals(image.getFileType())) {
            imageMapper.deleteById(image.getImageId());
        }

        return true;
    }

    /**
     * 上传镜像文件并自动导入卷后为母盘
     */
    @Override
    public Image uploadImage(MultipartFile file, ImageUploadDto uploadDto) throws IOException {
        // 验证文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.endsWith(".img")) {
            throw new IllegalArgumentException("只支持.img格式的镜像文件");
        }
        
        // 验证必要参数
        if (uploadDto.getVolumeName() == null || uploadDto.getVolumeName().trim().isEmpty()) {
            throw new IllegalArgumentException("卷名不能为空");
        }
        if (uploadDto.getCapacity() == null || uploadDto.getCapacity() <= 0) {
            throw new IllegalArgumentException("卷容量必须大于0");
        }
        if (uploadDto.getCreateNodeCount() == null || uploadDto.getCreateNodeCount() <= 0) {
            throw new IllegalArgumentException("创建节点数必须大于0");
        }
        if (uploadDto.getStorageClusterName() == null || uploadDto.getStorageClusterName().trim().isEmpty()) {
            throw new IllegalArgumentException("存储集群不能为空");
        }

        // 创建上传目录
        Path uploadDir = Paths.get(uploadPath);
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }

        // 计算文件MD5值用于重复校验
        String fileMD5 = calculateMD5(file);

        // 检查是否已存在相同MD5的文件
        Image existingImage = imageMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Image>()
                .eq("file_md5", fileMD5));
        if (existingImage != null) {
            throw new IllegalArgumentException("该镜像文件已存在，请勿重复上传");
        }

        // 先创建卷映射(LUN)
        try {
            System.out.println("=== 开始创建LUN ===");
            LunCreateRequest request = new LunCreateRequest();
            LunCreateRequest.Lun lun = new LunCreateRequest.Lun();
            lun.setName(uploadDto.getVolumeName());
            lun.setCapacity(uploadDto.getCapacity());
            // 确保设备路径格式正确
            String devicePath = uploadDto.getStorageClusterName();
            if (!devicePath.startsWith("/dev/")) {
                devicePath = "/dev/" + devicePath;
            }
            lun.setclstDev(devicePath);
            request.setLun(lun);
            request.setNumber(uploadDto.getCreateNodeCount());
            request.setType("nvmeof");

            List<LunCreateRequest> requestList = new ArrayList<>();
            requestList.add(request);

            LunCreateResponse response = linuxCommandService.createLun(requestList);
            
            // 检查创建结果
            if (response != null && response.getData() != null && !response.getData().isEmpty()) {
                LunCreateResponse.DataDTO data = response.getData().get(0);
                if (data != null && data.getResult() != null) {
                    LunCreateResponse.DataDTO.ResultDTO result = data.getResult();
                    if (result.getCode() != 1) {
                        String msg = result.getMsg() != null ? result.getMsg() : "未知错误";
                        throw new RuntimeException("创建卷失败: " + msg);
                    }
                } else {
                     throw new RuntimeException("创建卷失败: 返回结果格式错误");
                }
            } else {
                 throw new RuntimeException("创建卷失败: 无响应数据");
            }
            System.out.println("LUN创建成功: " + uploadDto.getVolumeName());
        } catch (Exception e) {
            throw new RuntimeException("创建卷失败: " + e.getMessage(), e);
        }

        // 生成唯一文件名
        String fileName = file.getOriginalFilename();
        Path filePath = uploadDir.resolve(fileName);

        // 添加文件名冲突处理
        if (Files.exists(uploadDir.resolve(fileName))) {
            if (fileName == null) {
                throw new IllegalArgumentException("文件名不能为空");
            }
            String nameWithoutExt = fileName.substring(0, fileName.lastIndexOf('.'));
            String ext = fileName.substring(fileName.lastIndexOf('.'));
            fileName = nameWithoutExt + "_" + System.currentTimeMillis() + ext;
            filePath = uploadDir.resolve(fileName);
        }

        // 使用流式传输保存文件，避免将整个文件加载到内存
        try (InputStream inputStream = file.getInputStream();
             FileOutputStream outputStream = new FileOutputStream(filePath.toFile())) {
            byte[] buffer = new byte[8192]; // 8KB缓冲区
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
        } catch (IOException e) {
             // 如果保存失败，尝试删除可能已创建的文件
             try {
                 Files.deleteIfExists(filePath);
             } catch (IOException ignore) {}
             throw e;
        }

        // 创建镜像记录
        Image image = new Image();
        String saveName = uploadDto.getName() != null ? uploadDto.getName().trim() : "";
        if (!saveName.isEmpty() && !saveName.endsWith(".img")) {
            saveName = saveName + ".img";
        }
        if (saveName.isEmpty()) {
            String baseName = fileName;
            if (baseName != null && !baseName.endsWith(".img")) {
                baseName = baseName + ".img";
            }
            saveName = baseName;
        }
        image.setName(saveName);
        image.setDescription(uploadDto.getDescription() != null ? uploadDto.getDescription() : "");
        image.setFilePath(filePath.toString());
        image.setFileName(fileName);
        image.setFileSize(file.getSize());
        image.setFileType("img");
        image.setCreateTime(LocalDateTime.now());
        image.setUpdateTime(LocalDateTime.now());
        image.setFileMd5(fileMD5);
        image.setVolumeName(uploadDto.getVolumeName()); // 设置卷名

        imageMapper.insert(image);

        // 自动执行 storadm import 命令将镜像导入LUN成为母盘
        boolean importSuccess = executeImportCommand(filePath.toString(), uploadDto.getVolumeName());

        if (importSuccess) {
            // 等待LUN信息同步（导入完成后可能需要一点时间）
            try {
                Thread.sleep(2000); // 等待2秒让LUN信息同步
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            // 创建母盘记录（会查询LUN信息获取卷大小）
            createDiskTemplateRecord(image, uploadDto);
        } else {
            System.err.println("母盘导入失败");
            // 导入失败是否应该删除数据库记录和文件？
            // 目前保持原逻辑，只记录错误
        }

        return image;
    }

    // 计算文件MD5值
    private String calculateMD5(MultipartFile file) throws IOException {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            try (InputStream inputStream = file.getInputStream();
                 BufferedInputStream bis = new BufferedInputStream(inputStream)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = bis.read(buffer)) != -1) {
                    md.update(buffer, 0, bytesRead);
                }
            }
            byte[] digest = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IOException("无法计算文件MD5值", e);
        }
    }

    // 计算磁盘文件MD5值
    private String calculateFileMD5(Path path) throws IOException {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            try (InputStream inputStream = Files.newInputStream(path);
                 BufferedInputStream bis = new BufferedInputStream(inputStream)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = bis.read(buffer)) != -1) {
                    md.update(buffer, 0, bytesRead);
                }
            }
            byte[] digest = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IOException("无法计算文件MD5值", e);
        }
    }

    @Override
    public boolean deleteMasterRecord(Integer templateId) {
        DiskTemplate template = diskTemplateMapper.selectById(templateId);
        if (template == null) {
            return false;
        }
        try {
            diskTemplateMapper.deleteById(templateId);
            System.out.println("仅删除母盘数据库记录成功, templateId=" + templateId);
            return true;
        } catch (Exception e) {
            System.err.println("仅删除母盘数据库记录失败: " + e.getMessage());
            return false;
        }
    }
    /**
     * 执行 storadm cluster lun backup import 命令
     * 将镜像导入到指定的LUN中成为母盘
     */
    private boolean executeImportCommand(String imagePath, String volumeName) {
        try {
            Path path = Paths.get(imagePath);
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
     * 创建母盘记录
     * 在导入成功后，查询LUN信息获取卷的大小并保存
     */
    private void createDiskTemplateRecord(Image image, ImageUploadDto uploadDto) {
        try {
            DiskTemplate diskTemplate = new DiskTemplate();
            diskTemplate.setImageId(image.getImageId());
            // 母盘名称使用卷名，便于根据卷检查是否为母盘
            diskTemplate.setName(uploadDto.getVolumeName());
            diskTemplate.setDescription(uploadDto.getDescription() != null ? uploadDto.getDescription() : "");
            diskTemplate.setVolumeName(uploadDto.getVolumeName()); // 设置卷名(LUN名)
            diskTemplate.setFilePath(image.getFilePath()); // 指向原始镜像文件路径
            diskTemplate.setFileName(image.getFileName());
            diskTemplate.setFileSize(image.getFileSize());
            diskTemplate.setFileType(image.getFileType());
            diskTemplate.setCreateTime(LocalDateTime.now());
            diskTemplate.setUpdateTime(LocalDateTime.now());
            diskTemplate.setUserId(image.getUserId());
            diskTemplate.setFileMd5(image.getFileMd5());
            // 由于 Image 实体没有 getStorageClusterId() 方法，此处改为从 uploadDto 中获取
            diskTemplate.setStorageClusterId(uploadDto.getStorageClusterId());

            // 查询LUN信息获取导入到的卷的大小
            Integer masterDiskSize = getLunCapacity(uploadDto.getVolumeName());
            if (masterDiskSize != null) {
                diskTemplate.setMasterDiskSize(masterDiskSize);
                System.out.println("获取到母盘大小: " + masterDiskSize + " GB");
            } else {
                System.out.println("警告: 无法获取母盘大小，将不保存该字段");
            }

            diskTemplateMapper.insert(diskTemplate);

            System.out.println("母盘记录创建成功: " + diskTemplate.getTemplateId() + ", 母盘大小: " + masterDiskSize + " GB");
        } catch (Exception e) {
            System.err.println("创建母盘记录失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 根据卷名查询LUN容量
     * @param volumeName 卷名（LUN名）
     * @return LUN容量（GB），如果查询失败返回null
     */
    private Integer getLunCapacity(String volumeName) {
        if (volumeName == null || volumeName.trim().isEmpty()) {
            return null;
        }

        // 重试机制：最多重试3次，每次间隔1秒
        int maxRetries = 3;
        for (int i = 0; i < maxRetries; i++) {
            try {
                // 查询所有LUN，找到对应的卷
                com.example.baremental.Entity.LunResponse allLuns = linuxCommandService.getLun();
                if (allLuns != null && allLuns.getData() != null) {
                    for (com.example.baremental.Entity.LunResponse.NvmeofResponseItem item : allLuns.getData()) {
                        if (item != null && item.getLun() != null 
                                && volumeName.equals(item.getLun().getName())) {
                            int capacity = item.getLun().getCapacity();
                            System.out.println("从LUN查询到卷大小: " + volumeName + " = " + capacity + " GB");
                            return capacity;
                        }
                    }
                }
                
                // 如果第一次查询失败，等待后重试
                if (i < maxRetries - 1) {
                    System.out.println("第 " + (i + 1) + " 次查询LUN容量失败，1秒后重试...");
                    Thread.sleep(1000);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("查询LUN容量时被中断");
                break;
            } catch (Exception e) {
                System.err.println("查询LUN容量失败 (尝试 " + (i + 1) + "/" + maxRetries + "): " + e.getMessage());
                if (i < maxRetries - 1) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                } else {
                    e.printStackTrace();
                }
            }
        }

        System.out.println("警告: 经过 " + maxRetries + " 次尝试，仍无法查询到卷 " + volumeName + " 的容量信息");
        return null;
    }

    /**
     * 更新镜像信息
     */
    @Override
    public Image updateImageInfo(Integer imageId, String name, String description) {
        Image image = imageMapper.selectById(imageId);
        if (image == null) {
            return null;
        }

        String normalized = name != null ? name.trim() : "";
        if (!normalized.isEmpty() && !normalized.endsWith(".img")) {
            normalized = normalized + ".img";
        }
        image.setName(normalized);
        image.setDescription(description);
        image.setUpdateTime(LocalDateTime.now());

        imageMapper.updateById(image);
        return image;
    }

    /**
     * 删除镜像（不影响母盘）
     */
    @Override
    public boolean deleteImage(Integer imageId) {
        Image image = imageMapper.selectById(imageId);
        if (image == null) {
            return false;
        }

        try {
            // 只删除上传目录中的镜像文件，不影响已导入为母盘的数据
            File file = new File(image.getFilePath());
            if (file.exists()) {
                file.delete();
            }

            // 删除镜像记录
            imageMapper.deleteById(imageId);
            return true;
        } catch (Exception e) {
            System.err.println("删除镜像失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 获取母盘列表
     */
    @Override
    public DiskTemplate[] getImportedImageList() {
        return diskTemplateMapper.selectList(null).toArray(new DiskTemplate[0]);
    }

    /**
     * 从母盘导出镜像
     */
    @Override
    public boolean exportImage(Integer templateId, String fileName) {
        DiskTemplate template = diskTemplateMapper.selectById(templateId);
        if (template == null) {
            return false;
        }

        // 确保导出目录存在
        Path exportDir = Paths.get(exportPath);
        try {
            if (!Files.exists(exportDir)) {
                Files.createDirectories(exportDir);
            }
        } catch (IOException e) {
            System.err.println("错误：无法创建导出目录：" + exportPath);
            return false;
        }

        // 选择输出文件名：必须使用前端传入的 fileName，并进行安全校验与规范化
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("镜像文件名不能为空");
        }
        String targetFileName = fileName.trim();
        if (!targetFileName.endsWith(".img")) {
            targetFileName = targetFileName + ".img";
        }
        // 仅允许安全字符，避免路径注入或非法字符
        if (!targetFileName.matches("^[a-zA-Z0-9._-]+\\.img$")) {
            throw new IllegalArgumentException("镜像文件名不合法，仅允许字母、数字、点、下划线和中划线，且以.img结尾");
        }

        // 构造输出文件路径
        String outputFilePath = exportDir.resolve(targetFileName).toString();
        File outputFile = new File(outputFilePath);

        // 检查是否已存在同名文件
        if (outputFile.exists()) {
            System.err.println("警告：导出文件已存在，跳过导出：" + outputFilePath);
            return false; // 可选：改为覆盖
        }

        // 获取卷名（volumeName）用于构建命令
        String volumeName = template.getVolumeName();
        if (volumeName == null || volumeName.trim().isEmpty()) {
            System.err.println("错误：缺少卷名（volumeName），无法执行导出");
            return false;
        }

        // 构建 storadm export 命令
        String command = String.format("%s cluster lun backup export -d /dev/%s -f %s",
                storageManagerPath, volumeName, targetFileName);

        System.out.println("=== 执行母盘导出命令 ===");
        System.out.println("命令: " + command);
        System.out.println("源文件: " + template.getFilePath());
        System.out.println("目标路径: " + outputFilePath);
        System.out.println("工作目录: " + exportPath);

        try {
            ProcessBuilder processBuilder = new ProcessBuilder();
            processBuilder.command("bash", "-c", command);
            processBuilder.directory(new File(exportPath));
            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();

            // 读取输出日志
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream())
            );
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }

            // 设置超时等待
            boolean finished = process.waitFor(60, java.util.concurrent.TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                System.err.println("导出命令超时");
                return false;
            }

            int exitCode = process.exitValue();
            System.out.println("命令退出码: " + exitCode);
            System.out.println("命令输出: " + output.toString());

            // 判断是否成功
            if (exitCode == 0) {
                System.out.println("镜像导出成功: " + outputFilePath);
                // 如果镜像管理中不存在该文件记录，则复制到镜像管理目录并入库
                try {
                    // 检查数据库是否存在同名镜像
                    Image existing = imageMapper.selectOne(
                            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Image>()
                                    .eq("file_name", targetFileName)
                                    .last("LIMIT 1")
                    );
                    if (existing == null) {
                        // 确保上传目录存在
                        Path uploadDir = Paths.get(uploadPath);
                        if (!Files.exists(uploadDir)) {
                            Files.createDirectories(uploadDir);
                        }
                        // 复制导出文件到镜像管理目录
                        Path src = Paths.get(outputFilePath);
                        Path dst = uploadDir.resolve(targetFileName);
                        if (!Files.exists(dst)) {
                            Files.copy(src, dst);
                        }
                        // 计算MD5
                        String md5 = calculateFileMD5(dst);
                        // 创建镜像记录
                        Image image = new Image();
                        image.setName(targetFileName);
                        image.setDescription("");
                        image.setFilePath(dst.toString());
                        image.setFileName(targetFileName);
                        image.setFileSize(Files.size(dst));
                        image.setFileType("img");
                        image.setCreateTime(LocalDateTime.now());
                        image.setUpdateTime(LocalDateTime.now());
                        image.setFileMd5(md5);
                        image.setVolumeName(template.getVolumeName());
                        imageMapper.insert(image);
                        System.out.println("导出镜像入库成功: " + targetFileName + " -> " + dst);
                    }
                } catch (Exception ex) {
                    System.err.println("导出镜像入库/复制失败: " + ex.getMessage());
                    // 不影响导出成功结果，仅记录错误
                }
                return true;
            } else {
                System.err.println("导出失败，退出码: " + exitCode);
                return false;
            }

        } catch (Exception e) {
            System.err.println("执行导出命令异常: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 删除母盘（使用 storadm 命令彻底删除）
     * 如果LUN映射已经被删除，允许直接删除数据库记录
     */
    @Override
    public boolean deleteMasterImage(Integer templateId) {
        DiskTemplate template = diskTemplateMapper.selectById(templateId);
        if (template == null) {
            return false;
        }

        try {
            String lunName = template.getVolumeName();
            String device = null;
            if (template.getStorageClusterId() != null) {
                com.example.baremental.Entity.StorageCluster cluster = storageClusterMapper.selectById(template.getStorageClusterId());
                if (cluster != null && cluster.getName() != null && !cluster.getName().trim().isEmpty()) {
                    String name = cluster.getName().trim();
                    device = name.startsWith("/dev/") ? name : "/dev/" + name;
                }
            }
            if ((device == null || device.trim().isEmpty()) && lunName != null && !lunName.trim().isEmpty()) {
                try {
                    LunResponse allLuns = linuxCommandService.getLun();
                    if (allLuns != null && allLuns.getData() != null) {
                        for (LunResponse.NvmeofResponseItem item : allLuns.getData()) {
                            if (item != null && item.getLun() != null && lunName.equals(item.getLun().getName())) {
                                String clstDev = item.getLun().getclstDev();
                                if (clstDev != null && !clstDev.isEmpty()) {
                                    device = clstDev.startsWith("/dev/") ? clstDev : "/dev/" + clstDev;
                                    break;
                                }
                            }
                        }
                    }
                } catch (Exception ignored) {}
            }
            if (device == null || device.trim().isEmpty()) {
                device = "/dev/stor_001";
            }

            if (lunName == null || lunName.trim().isEmpty()) {
                System.out.println("警告: 母盘没有卷名，直接删除数据库记录");
                diskTemplateMapper.deleteById(templateId);
                return true;
            }

            boolean lunMappingExists = checkLunMappingExists(lunName, device);
            
            if (lunMappingExists) {
                boolean lunMappingDeleted = deleteLunMapping(lunName, device);
                if (!lunMappingDeleted) {
                    System.out.println("警告: LUN映射删除失败，但继续执行后续操作");
                }
            } else {
                System.out.println("提示: LUN映射不存在（可能已在卷映射界面删除），跳过LUN映射删除步骤");
            }

            closeLunVolume(lunName, device);
            boolean volumeDeleted = deleteLunVolume(lunName, device);
            
            diskTemplateMapper.deleteById(templateId);
            System.out.println("母盘数据库记录删除成功");
            
            if (volumeDeleted) {
                System.out.println("母盘删除完成：LUN映射和卷都已删除");
            } else {
                System.out.println("母盘删除完成：数据库记录已删除（LUN映射或卷可能已不存在）");
            }
            
            return true;
        } catch (Exception e) {
            System.err.println("执行删除命令异常: " + e.getMessage());
            e.printStackTrace();
            try {
                String lunName = template.getVolumeName();
                if (lunName != null && !lunName.trim().isEmpty()) {
                    boolean lunMappingExists = checkLunMappingExists(lunName, "/dev/stor_001");
                    if (!lunMappingExists) {
                        System.out.println("LUN映射已不存在，删除数据库记录");
                        diskTemplateMapper.deleteById(templateId);
                        return true;
                    }
                }
            } catch (Exception ex) {
                System.err.println("检查LUN映射状态失败: " + ex.getMessage());
            }
            return false;
        }
    }

    private boolean closeLunVolume(String lunName, String device) {
        try {
            if (device == null || !device.matches("^/?[a-zA-Z0-9/_-]+$")) {
                throw new IllegalArgumentException("无效的设备名称");
            }
            if (lunName == null || !lunName.matches("^[a-zA-Z0-9._-]+$")) {
                throw new IllegalArgumentException("无效的LUN名称");
            }
            String command = String.format("%s cluster lun close -d %s -l %s", storageManagerPath, device, lunName);
            System.out.println(command);
            ProcessBuilder processBuilder = new ProcessBuilder();
            processBuilder.command("bash", "-c", command);
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
            boolean finished = process.waitFor(30, java.util.concurrent.TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                System.err.println("关闭命令超时");
                return false;
            }
            int exitCode = process.exitValue();
            System.out.println("关闭命令退出码: " + exitCode);
            System.out.println("关闭命令输出: " + output.toString());
            return exitCode == 0;
        } catch (Exception e) {
            System.err.println("执行卷关闭命令异常: " + e.getMessage());
            return false;
        }
    }

    /**
     * 检查LUN映射是否存在
     */
    private boolean checkLunMappingExists(String lunName, String device) {
        try {
            LunQueryRequest.LunIdentifier lun = new LunQueryRequest.LunIdentifier();
            lun.setName(lunName);
            String dev = device;
            if (dev != null && !dev.startsWith("/dev/")) {
                dev = "/dev/" + dev.replaceFirst("^/+", "");
            }
            lun.setClstDev(dev);

            LunQueryRequest queryRequest = new LunQueryRequest();
            queryRequest.setLun(lun);

            List<LunQueryRequest> requestList = new ArrayList<>();
            requestList.add(queryRequest);

            LunResponse response = linuxCommandService.queryLun(requestList);
            if (response != null && (response.getCode() == 0 || response.getCode() == 200)
                    && response.getData() != null && !response.getData().isEmpty()) {
                // 检查返回的LUN是否匹配
                for (LunResponse.NvmeofResponseItem item : response.getData()) {
                    if (item != null && item.getLun() != null && lunName.equals(item.getLun().getName())) {
                        return true;
                    }
                }
            }
            return false;
        } catch (Exception e) {
            System.err.println("检查LUN映射是否存在时发生错误: " + e.getMessage());
            // 如果查询失败，假设LUN映射不存在
            return false;
        }
    }

    /**
     * 删除LUN映射
     */
    private boolean deleteLunMapping(String lunName, String device) {
        try {
            LunQueryRequest.LunIdentifier lun = new LunQueryRequest.LunIdentifier();
            lun.setName(lunName);
            String dev2 = device;
            if (dev2 != null && !dev2.startsWith("/dev/")) {
                dev2 = "/dev/" + dev2.replaceFirst("^/+", "");
            }
            lun.setClstDev(dev2);

            LunQueryRequest queryRequest = new LunQueryRequest();
            queryRequest.setLun(lun);

            List<LunQueryRequest> requestList = new ArrayList<>();
            requestList.add(queryRequest);

            LunRemoveResponse response = linuxCommandService.deleteLun(requestList);
            if (response != null) {
                int code = response.getCode();
                if (code == 200 || code == 0) {
                    System.out.println("LUN映射删除成功");
                    return true;
                } else {
                    String errorMsg = response.getMsg() != null ? response.getMsg() : "未知错误";
                    System.err.println("LUN映射删除失败: " + errorMsg);
                    return false;
                }
            }
            System.err.println("LUN映射删除失败: 响应为空");
            return false;
        } catch (Exception e) {
            System.err.println("删除LUN映射时发生异常: " + e.getMessage());
            return false;
        }
    }

    /**
     * 删除LUN卷
     */
    private boolean deleteLunVolume(String lunName, String device) {
        try {
            if (device == null || !device.matches("^/?[a-zA-Z0-9/_-]+$")) {
                throw new IllegalArgumentException("无效的设备名称");
            }
            if (lunName == null || !lunName.matches("^[a-zA-Z0-9._-]+$")) {
                throw new IllegalArgumentException("无效的LUN名称");
            }
            String removeCommand = String.format("%s cluster lun remove -d %s -l %s",
                    storageManagerPath, device, lunName);

            System.out.println("删除命令: " + removeCommand);

            ProcessBuilder processBuilder = new ProcessBuilder();
            processBuilder.command("bash", "-c", removeCommand);
            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()));
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }

            boolean finished = process.waitFor(30, java.util.concurrent.TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                System.err.println("删除命令超时");
                return false;
            }

            int exitCode = process.exitValue();
            System.out.println("删除命令退出码: " + exitCode);
            System.out.println("删除命令输出: " + output.toString());

            if (exitCode == 0) {
                System.out.println("卷删除成功");
                return true;
            } else {
                System.err.println("卷删除失败，退出码: " + exitCode + "（卷可能已不存在）");
                return false;
            }
        } catch (Exception e) {
            System.err.println("执行卷删除命令异常: " + e.getMessage());
            return false;
        }
    }


    /**
     * 获取所有镜像列表
     */
    @Override
    public Image[] getAllImages() {
        List<Image> images = imageMapper.selectList(null);
        
        // 填充存储集群名称（通过关联母盘查询）
        for (Image image : images) {
            try {
                // 查找对应的母盘记录
                DiskTemplate diskTemplate = diskTemplateMapper.selectOne(
                        new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<DiskTemplate>()
                                .eq("image_id", image.getImageId())
                                .last("LIMIT 1")
                );
                
                if (diskTemplate != null && diskTemplate.getStorageClusterId() != null) {
                    // 查询存储集群
                    com.example.baremental.Entity.StorageCluster cluster = 
                            storageClusterMapper.selectById(diskTemplate.getStorageClusterId());
                    if (cluster != null) {
                        image.setStorageClusterName(cluster.getName());
                    }
                }
            } catch (Exception e) {
                System.err.println("获取镜像存储集群信息失败: " + e.getMessage());
            }
        }
        
        return images.toArray(new Image[0]);
    }

    /**
     * 获取单个镜像信息
     */
    @Override
    public Image getImageById(Integer imageId) {
        return imageMapper.selectById(imageId);
    }

    /**
     * 获取单个母盘信息
     */
    @Override
    public DiskTemplate getDiskTemplateById(Integer templateId) {
        return diskTemplateMapper.selectById(templateId);
    }
}
