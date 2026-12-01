package com.example.baremental.Controller;

import com.example.baremental.Entity.NodeResponse;
import com.example.baremental.Entity.dto.StorageNodesAddDto;
import com.example.baremental.Entity.dto.StorageNodesEditDto;
import com.example.baremental.Service.StorageNodesService;
import com.example.baremental.annotation.OperationLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/storage_nodes")
public class StorageNodesController {

    @Autowired
    private StorageNodesService storageNodesService;

    /**
     * 获取全部节点
     */
    @GetMapping("/list")
    public NodeResponse getAllNodes() {
        return storageNodesService.getAllNodes();
    }

    /**
     * 添加节点
     */
    @PostMapping("/add")
    public NodeResponse addNode(@RequestBody StorageNodesAddDto addDto) {
        return storageNodesService.addNode(addDto);
    }

    /**
     * 更新节点
     */
    @PutMapping("/edit")
    public NodeResponse updateNode(@RequestBody StorageNodesEditDto editDto) {
        return storageNodesService.updateNode(editDto);
    }

    /**
     * 删除节点
     */
    @DeleteMapping("/del/{id}")
    public NodeResponse deleteNode(@PathVariable Integer id) {
        return storageNodesService.deleteNode(id);
    }

    /**
     * Ping 指定节点
     */
    @GetMapping("/ping/{id}")
    @OperationLog(operationType = "QUERY", operationModule = "存储节点管理", operationDesc = "Ping 存储节点")
    public NodeResponse pingNode(@PathVariable Integer id) {
        return storageNodesService.pingNode(id);
    }
}