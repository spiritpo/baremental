package com.example.baremental.Controller;

import com.example.baremental.Entity.Instance;
import com.example.baremental.Entity.dto.InstanceCreateDto;
import com.example.baremental.Entity.dto.InstanceEditDto;
import com.example.baremental.Service.InstanceService;
import com.example.baremental.Utils.ResponseUtil;
import com.example.baremental.annotation.OperationLog;
import com.example.baremental.common.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/bms_instances")
public class InstanceController {

    @Autowired
    private InstanceService instanceService;

    /**
     * 创建裸金属实例
     * 路径: POST /bms_instances/add
     * 支持JSON请求体和表单参数两种方式
     */
    @PostMapping("/add")
    @OperationLog(operationType = "CREATE", operationModule = "实例管理", operationDesc = "创建裸金属实例")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createInstance(
            @RequestBody(required = false) InstanceCreateDto createDto,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "sourceImage", required = false) String sourceImage,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "instanceType", required = false) String instanceType,
            @RequestParam(value = "nodeId", required = false) Integer nodeId) {

        try {
            // 如果请求体为空，则从请求参数构建DTO
            if (createDto == null) {
                if (name == null || sourceImage == null) {
                    return ResponseUtil.badRequest("参数错误: name和sourceImage为必需参数");
                }
                createDto = new InstanceCreateDto();
                createDto.setName(name);
                createDto.setSourceImage(sourceImage);
                createDto.setDescription(description);
                createDto.setInstanceType(instanceType);
                createDto.setNodeId(nodeId);
            } else {
                // 如果请求体存在但某些字段为空，尝试从请求参数补充
                if (createDto.getName() == null && name != null) {
                    createDto.setName(name);
                }
                if (createDto.getSourceImage() == null && sourceImage != null) {
                    createDto.setSourceImage(sourceImage);
                }
                if (createDto.getDescription() == null && description != null) {
                    createDto.setDescription(description);
                }
                if (createDto.getInstanceType() == null && instanceType != null) {
                    createDto.setInstanceType(instanceType);
                }
                if (createDto.getNodeId() == null && nodeId != null) {
                    createDto.setNodeId(nodeId);
                }
            }

            // 验证必需参数
            if (createDto.getName() == null || createDto.getName().trim().isEmpty()) {
                return ResponseUtil.badRequest("参数错误: name为必需参数");
            }
            if (createDto.getSourceImage() == null || createDto.getSourceImage().trim().isEmpty()) {
                return ResponseUtil.badRequest("参数错误: sourceImage为必需参数");
            }
            if (createDto.getNodeId() == null) {
                return ResponseUtil.badRequest("参数错误: nodeId为必需参数");
            }

            // 创建实例
            Instance instance = instanceService.createInstance(createDto);

            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("instanceId", instance.getInstanceId());
            result.put("name", instance.getName());
            result.put("sourceImage", instance.getSourceImage());
            result.put("status", instance.getStatus());

            return ResponseUtil.success("实例创建成功", result);
        } catch (IllegalArgumentException e) {
            return ResponseUtil.badRequest("创建失败: " + e.getMessage());
        } catch (Exception e) {
            return ResponseUtil.error("创建失败: " + e.getMessage());
        }
    }

    /**
     * 获取实例列表
     * 路径: GET /bms_instances/list
     */
    @GetMapping("/list")
    public ResponseEntity<ApiResponse<List<Instance>>> getInstanceList() {
        try {
            List<Instance> instances = instanceService.getAllInstances();
            return ResponseUtil.success("获取成功", instances);
        } catch (Exception e) {
            return ResponseUtil.error("获取失败: " + e.getMessage());
        }
    }

    /**
     * 获取实例详情
     * 路径: GET /bms_instances/detail/{instanceId}
     */
    @GetMapping("/detail/{instanceId}")
    public ResponseEntity<ApiResponse<Instance>> getInstanceDetail(@PathVariable Integer instanceId) {
        try {
            Instance instance = instanceService.getInstanceById(instanceId);
            if (instance == null) {
                return ResponseUtil.error("实例不存在");
            }
            return ResponseUtil.success("获取成功", instance);
        } catch (Exception e) {
            return ResponseUtil.error("获取失败: " + e.getMessage());
        }
    }

    /**
     * 编辑实例
     * 路径: PUT /bms_instances/edit
     * 支持JSON请求体和表单参数两种方式
     */
    @PutMapping("/edit")
    @OperationLog(operationType = "UPDATE", operationModule = "实例管理", operationDesc = "编辑实例")
    public ResponseEntity<ApiResponse<Instance>> editInstance(
            @RequestBody(required = false) InstanceEditDto editDto,
            @RequestParam(value = "instanceId", required = false) Integer instanceId,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "instanceType", required = false) String instanceType,
            @RequestParam(value = "nodeId", required = false) Integer nodeId) {

        try {
            // 如果请求体为空，则从请求参数构建DTO
            if (editDto == null) {
                if (instanceId == null || name == null) {
                    return ResponseUtil.badRequest("参数错误: instanceId和name为必需参数");
                }
                editDto = new InstanceEditDto();
                editDto.setInstanceId(instanceId);
                editDto.setName(name);
                editDto.setDescription(description);
                editDto.setInstanceType(instanceType);
                editDto.setNodeId(nodeId);
            } else {
                // 如果请求体存在但某些字段为空，尝试从请求参数补充
                if (editDto.getInstanceId() == null && instanceId != null) {
                    editDto.setInstanceId(instanceId);
                }
                if (editDto.getName() == null && name != null) {
                    editDto.setName(name);
                }
                if (editDto.getDescription() == null && description != null) {
                    editDto.setDescription(description);
                }
                if (editDto.getInstanceType() == null && instanceType != null) {
                    editDto.setInstanceType(instanceType);
                }
                if (editDto.getNodeId() == null && nodeId != null) {
                    editDto.setNodeId(nodeId);
                }
            }

            // 验证必需参数
            if (editDto.getInstanceId() == null) {
                return ResponseUtil.badRequest("参数错误: instanceId为必需参数");
            }
            if (editDto.getName() == null || editDto.getName().trim().isEmpty()) {
                return ResponseUtil.badRequest("参数错误: name为必需参数");
            }

            Instance instance = instanceService.updateInstance(editDto);
            return ResponseUtil.success("编辑成功", instance);
        } catch (IllegalArgumentException e) {
            return ResponseUtil.badRequest("编辑失败: " + e.getMessage());
        } catch (Exception e) {
            return ResponseUtil.error("编辑失败: " + e.getMessage());
        }
    }

    /**
     * 挂载卷
     * 路径: POST /bms_instances/mount_volume
     */
    @PostMapping("/mount_volume")
    @OperationLog(operationType = "UPDATE", operationModule = "实例管理", operationDesc = "挂载卷")
    public ResponseEntity<ApiResponse<String>> mountVolume(
            @RequestParam("instanceId") Integer instanceId,
            @RequestParam("volumeId") String volumeId) {

        try {
            boolean success = instanceService.mountVolume(instanceId, volumeId);
            if (success) {
                return ResponseUtil.success("挂载成功");
            } else {
                return ResponseUtil.error("挂载失败");
            }
        } catch (IllegalArgumentException e) {
            return ResponseUtil.badRequest("挂载失败: " + e.getMessage());
        } catch (Exception e) {
            return ResponseUtil.error("挂载失败: " + e.getMessage());
        }
    }

    /**
     * 挂载实例到服务器
     * 路径: POST /bms_instances/mount
     * 将实例挂载到服务器上，挂载成功后实例状态会更新为running
     */
    @PostMapping("/mount")
    @OperationLog(operationType = "UPDATE", operationModule = "实例管理", operationDesc = "挂载实例到服务器")
    public ResponseEntity<ApiResponse<Instance>> mountInstance(
            @RequestParam("instanceId") Integer instanceId) {

        try {
            boolean success = instanceService.mountInstance(instanceId);
            if (success) {
                // 获取更新后的实例信息
                Instance instance = instanceService.getInstanceById(instanceId);
                return ResponseUtil.success("实例挂载成功", instance);
            } else {
                return ResponseUtil.error("实例挂载失败");
            }
        } catch (IllegalArgumentException e) {
            return ResponseUtil.badRequest("挂载失败: " + e.getMessage());
        } catch (Exception e) {
            return ResponseUtil.error("挂载失败: " + e.getMessage());
        }
    }

    /**
     * 启动实例
     * 路径: POST /bms_instances/start/{instanceId}
     * 逻辑：循环开机 -> 等待1分钟 -> Ping存储网IP直至可达 -> 等待10秒 -> 挂载（失败重试，最长15分钟）
     */
    @PostMapping("/start/{instanceId}")
    @OperationLog(operationType = "UPDATE", operationModule = "实例管理", operationDesc = "启动实例")
    public ResponseEntity<ApiResponse<String>> startInstance(@PathVariable Integer instanceId) {
        try {
            instanceService.startInstanceAsync(instanceId);
            return ResponseUtil.success("启动流程已受理，正在执行");
        } catch (IllegalArgumentException e) {
            return ResponseUtil.badRequest("启动失败: " + e.getMessage());
        } catch (Exception e) {
            return ResponseUtil.error("启动失败: " + e.getMessage());
        }
    }

    /**
     * 查询实例启动进度
     * 路径: GET /bms_instances/start/status/{instanceId}
     */
    @GetMapping("/start/status/{instanceId}")
    public ResponseEntity<ApiResponse<java.util.Map<String, Object>>> getStartStatus(@PathVariable Integer instanceId) {
        try {
            String stage = instanceService.getStartProgress(instanceId);
            String message;
            if (stage == null || stage.isBlank()) {
                stage = "idle";
                message = "尚未开始";
            } else {
                switch (stage) {
                    case "cycle":
                        message = "已触发BMC循环开机";
                        break;
                    case "wait_60s":
                        message = "等待1分钟后进行网络连通性检测";
                        break;
                    case "pinging":
                        message = "正在检测存储网IP连通性";
                        break;
                    case "ping_ok":
                        message = "网络已连通，准备挂载";
                        break;
                    case "mounting":
                        message = "正在挂载实例（失败将自动重试）";
                        break;
                    case "mounted":
                        message = "实例挂载成功";
                        break;
                    case "timeout":
                        message = "启动超时，已停止流程";
                        break;
                    case "error":
                        message = "启动流程出现错误";
                        break;
                    default:
                        message = "执行中";
                }
            }
            boolean mounted = "mounted".equalsIgnoreCase(stage);
            boolean terminal = mounted || "timeout".equalsIgnoreCase(stage) || "error".equalsIgnoreCase(stage);

            java.util.Map<String, Object> data = new java.util.HashMap<>();
            data.put("stage", stage);
            data.put("message", message);
            data.put("terminal", terminal);
            data.put("mounted", mounted);
            data.put("success", mounted);
            data.put("timestamp", System.currentTimeMillis());
            return ResponseUtil.success("查询成功", data);
        } catch (Exception e) {
            return ResponseUtil.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 同步实例运行状态（根据实际挂载情况更新数据库）
     * 路径: POST /bms_instances/status/sync
     */
    @PostMapping("/status/sync")
    @OperationLog(operationType = "UPDATE", operationModule = "实例管理", operationDesc = "同步实例运行状态")
    public ResponseEntity<ApiResponse<String>> syncStatuses() {
        try {
            instanceService.syncInstanceStatuses();
            return ResponseUtil.success("已同步实例状态");
        } catch (Exception e) {
            return ResponseUtil.error("同步失败: " + e.getMessage());
        }
    }

    /**
     * 删除实例
     * 路径: DELETE /bms_instances/del/{instanceId}
     */
    @DeleteMapping("/del/{instanceId}")
    @OperationLog(operationType = "DELETE", operationModule = "实例管理", operationDesc = "删除实例")
    public ResponseEntity<ApiResponse<String>> deleteInstance(@PathVariable Integer instanceId) {
        try {
            boolean success = instanceService.deleteInstance(instanceId);
            if (success) {
                return ResponseUtil.success("删除成功");
            } else {
                return ResponseUtil.error("实例不存在或删除失败");
            }
        } catch (Exception e) {
            return ResponseUtil.error("删除失败: " + e.getMessage());
        }
    }
}
