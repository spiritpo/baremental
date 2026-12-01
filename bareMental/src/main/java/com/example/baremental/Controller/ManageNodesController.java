package com.example.baremental.Controller;

import com.example.baremental.Entity.NodeResponse;
import com.example.baremental.Entity.dto.ManageNodesAddDto;
import com.example.baremental.Entity.dto.ManageNodesEditDto;
import com.example.baremental.Service.ManageNodesService;
import com.example.baremental.annotation.OperationLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/manage_nodes")
public class ManageNodesController {

    @Autowired
    private ManageNodesService manageNodesService;

    /**
     * 获取全部节点
     */
    @GetMapping("/list")
    public NodeResponse getAllNodes() {
        return manageNodesService.getAllNodes();
    }

//    /**
//     * 添加节点
//     */
//    @PostMapping("/add")
//    @OperationLog(operationType = "CREATE", operationModule = "管理节点", operationDesc = "添加管理节点")
//    public NodeResponse addNode(@RequestBody ManageNodesAddDto addDto) {
//        return manageNodesService.addNode(addDto);
//    }
//
//    /**
//     * 更新节点
//     */
//    @PutMapping("/edit")
//    @OperationLog(operationType = "UPDATE", operationModule = "管理节点", operationDesc = "更新管理节点")
//    public NodeResponse updateNode(@RequestBody ManageNodesEditDto editDto) {
//        return manageNodesService.updateNode(editDto);
//    }
//
//    /**
//     * 删除节点
//     */
//    @DeleteMapping("/del/{id}")
//    @OperationLog(operationType = "DELETE", operationModule = "管理节点", operationDesc = "删除管理节点")
//    public NodeResponse deleteNode(@PathVariable Integer id) {
//        return manageNodesService.deleteNode(id);
//    }
}