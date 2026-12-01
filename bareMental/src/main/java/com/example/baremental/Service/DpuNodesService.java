package com.example.baremental.Service;

import com.example.baremental.Entity.dto.DpuNodesAddDto;
import com.example.baremental.Entity.dto.DpuNodesEditDto;
import com.example.baremental.Entity.NodeResponse;

public interface DpuNodesService {

    /**
     * 获取所有节点
     */
    NodeResponse getAllNodes();

    /**
     * 添加节点
     */
    NodeResponse addNode(DpuNodesAddDto addDto);

    /**
     * 更新节点
     */
    NodeResponse updateNode(DpuNodesEditDto editDto);

    /**
     * 删除节点
     */
    NodeResponse deleteNode(Integer id);

    /**
     * 根据存储网地址记录卷挂载信息到 dpu_host_IP 字段
     */
    NodeResponse updateHostMountByStorageNetwork(String storageNetwork, String volumeName);

    /**
     * 根据节点 ID 记录实例挂载信息到 dpu_os_IP 字段
     */
    NodeResponse updateOsMountByNodeId(Integer nodeId, String instanceName);
}