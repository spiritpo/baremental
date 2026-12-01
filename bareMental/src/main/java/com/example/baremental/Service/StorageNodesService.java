package com.example.baremental.Service;

import com.example.baremental.Entity.dto.StorageNodesAddDto;
import com.example.baremental.Entity.dto.StorageNodesEditDto;
import com.example.baremental.Entity.NodeResponse;

public interface StorageNodesService {

    /**
     * 获取所有节点
     */
    NodeResponse getAllNodes();

    /**
     * 添加节点
     */
    NodeResponse addNode(StorageNodesAddDto addDto);

    /**
     * 更新节点
     */
    NodeResponse updateNode(StorageNodesEditDto editDto);

    /**
     * 删除节点
     */
    NodeResponse deleteNode(Integer id);

    /**
     * Ping 指定的存储节点，检查网络连通性
     */
    NodeResponse pingNode(Integer id);
}