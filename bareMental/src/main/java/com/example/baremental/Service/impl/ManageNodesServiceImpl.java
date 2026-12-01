package com.example.baremental.Service.impl;

import com.example.baremental.Entity.ManageNodes;
import com.example.baremental.Entity.dto.ManageNodesAddDto;
import com.example.baremental.Entity.dto.ManageNodesEditDto;
import com.example.baremental.Entity.NodeResponse;
import com.example.baremental.Service.ManageNodesService;
import com.example.baremental.Service.ServerManageNodesService;
import com.example.baremental.mapper.ManageNodesMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ManageNodesServiceImpl implements ManageNodesService {

    @Autowired
    private ManageNodesMapper manageNodesMapper;
    @Autowired
    private ServerManageNodesService serverManageNodesService;


    @Override
    public NodeResponse getAllNodes() {
        try {
            List<ManageNodes> nodes = serverManageNodesService.fetchNodesFromServer();

            // 转换为NodeResponse格式
            List<NodeResponse.DataDTO.NodesDTO> nodesDTOList = nodes.stream()
                    .map(node -> {
                        NodeResponse.DataDTO.NodesDTO.AddrsDTO addrsDTO = new NodeResponse.DataDTO.NodesDTO.AddrsDTO();
                        addrsDTO.setManage(List.of(node.getManagementIp()));
                        addrsDTO.setMap(List.of(node.getMappingIp()));

                        NodeResponse.DataDTO.NodesDTO nodesDTO = new NodeResponse.DataDTO.NodesDTO();
                        nodesDTO.setName(node.getName());
                        nodesDTO.setAddrs(addrsDTO);

                        nodesDTO.setIpmiHost(node.getIpmiHost());
                        nodesDTO.setIpmiUsername(node.getIpmiUsername());
                        nodesDTO.setIpmiPassword(node.getIpmiPassword());
                        nodesDTO.setNodeId(node.getNodeId());

                        return nodesDTO;
                    })
                    .collect(Collectors.toList());

            NodeResponse.DataDTO dataDto = new NodeResponse.DataDTO();
            dataDto.setNodes(nodesDTOList);

            return new NodeResponse(200, "获取成功", dataDto);
        } catch (Exception e) {
            return new NodeResponse(500, "获取失败: " + e.getMessage(), null);
        }
    }


//    @Override
//    public NodeResponse addNode(ManageNodesAddDto addDto) {
//        try {
//            ManageNodes storageNode = new ManageNodes();
//            storageNode.setName(addDto.getName());
//            storageNode.setManagementIp(addDto.getManagementIp());
//            storageNode.setMappingIp(addDto.getMappingIp());
//
//            int result = manageNodesMapper.insert(storageNode);
//            if (result > 0) {
//                return new NodeResponse(200, "添加成功", null);
//            } else {
//                return new NodeResponse(500, "添加失败", null);
//            }
//        } catch (Exception e) {
//            return new NodeResponse(500, "添加失败: " + e.getMessage(), null);
//        }
//    }
//
//    @Override
//    public NodeResponse updateNode(ManageNodesEditDto editDto) {
//        try {
//            ManageNodes storageNode = new ManageNodes();
//            storageNode.setNodeId(editDto.getNodeId());
//            storageNode.setName(editDto.getName());
//            storageNode.setManagementIp(editDto.getManagementIp());
//            storageNode.setMappingIp(editDto.getMappingIp());
//
//            int result = manageNodesMapper.updateById(storageNode);
//            if (result > 0) {
//                return new NodeResponse(200, "更新成功", null);
//            } else {
//                return new NodeResponse(500, "更新失败", null);
//            }
//        } catch (Exception e) {
//            return new NodeResponse(500, "更新失败: " + e.getMessage(), null);
//        }
//    }
//
//    @Override
//    public NodeResponse deleteNode(Integer id) {
//        try {
//            int result = manageNodesMapper.deleteById(id);
//            if (result > 0) {
//                return new NodeResponse(200, "删除成功", null);
//            } else {
//                return new NodeResponse(500, "删除失败", null);
//            }
//        } catch (Exception e) {
//            return new NodeResponse(500, "删除失败: " + e.getMessage(), null);
//        }
//    }
}