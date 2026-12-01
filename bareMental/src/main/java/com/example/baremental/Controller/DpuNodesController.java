package com.example.baremental.Controller;

import com.example.baremental.Entity.NodeResponse;
import com.example.baremental.Entity.dto.DpuNodesAddDto;
import com.example.baremental.Entity.dto.DpuNodesEditDto;
import com.example.baremental.Service.DpuNodesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/dpu_nodes")
public class DpuNodesController {

    @Autowired
    private DpuNodesService dpuNodesService;

    /**
     * 获取全部节点
     */
    @GetMapping("/list")
    public NodeResponse getAllNodes() {
        return dpuNodesService.getAllNodes();
    }

    /**
     * 添加节点
     */
    @PostMapping("/add")
    public NodeResponse addNode(@RequestBody DpuNodesAddDto addDto) {
        return dpuNodesService.addNode(addDto);
    }

    /**
     * 更新节点
     */
    @PutMapping("/edit")
    public NodeResponse updateNode(@RequestBody DpuNodesEditDto editDto) {
        return dpuNodesService.updateNode(editDto);
    }

    /**
     * 删除节点
     */
    @DeleteMapping("/del/{id}")
    public NodeResponse deleteNode(@PathVariable Integer id) {
        return dpuNodesService.deleteNode(id);
    }

    /**
     * 根据存储网地址记录卷挂载信息到 dpu_host_IP 字段
     */
    @PostMapping("/update_host_mount")
    public NodeResponse updateHostMount(@RequestParam("storage_network") String storageNetwork,
                                        @RequestParam("volume_name") String volumeName) {
        return dpuNodesService.updateHostMountByStorageNetwork(storageNetwork, volumeName);
    }

    /**
     * 根据节点ID记录实例挂载信息到 dpu_os_IP 字段
     */
    @PostMapping("/update_os_mount")
    public NodeResponse updateOsMount(@RequestParam("node_id") Integer nodeId,
                                      @RequestParam("instance_name") String instanceName) {
        return dpuNodesService.updateOsMountByNodeId(nodeId, instanceName);
    }
}