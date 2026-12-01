package com.example.baremental.Service;

import com.example.baremental.Entity.StorageCluster;
import com.example.baremental.Entity.NodeResponse;

import java.util.List;

public interface StorageClusterService {

    /**
     * 获取所有集群
     */
    NodeResponse getAllClusters();

    /**
     * 根据ID获取集群
     */
    NodeResponse getClusterById(Integer id);

    /**
     * 创建集群
     */
    NodeResponse createCluster(StorageCluster cluster);

    /**
     * 更新集群
     */
    NodeResponse updateCluster(StorageCluster cluster);

    /**
     * 删除集群
     */
    NodeResponse deleteCluster(Integer id);
}
