package com.example.baremental.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.baremental.Entity.StorageCluster;
import com.example.baremental.Entity.NodeResponse;
import com.example.baremental.Service.StorageClusterService;
import com.example.baremental.mapper.StorageClusterMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StorageClusterServiceImpl implements StorageClusterService {

    @Autowired
    private StorageClusterMapper storageClusterMapper;

    @Override
    public NodeResponse getAllClusters() {
        try {
            List<StorageCluster> clusters = storageClusterMapper.selectList(null);

            // 转换为NodeResponse格式
            List<NodeResponse.DataDTO.NodesDTO> clustersDTOList = clusters.stream()
                    .map(cluster -> {
                        NodeResponse.DataDTO.NodesDTO nodesDTO = new NodeResponse.DataDTO.NodesDTO();
                        nodesDTO.setName(cluster.getName());
                        nodesDTO.setId(cluster.getId());
                        return nodesDTO;
                    })
                    .collect(Collectors.toList());

            NodeResponse.DataDTO dataDTO = new NodeResponse.DataDTO();
            dataDTO.setNodes(clustersDTOList);

            return new NodeResponse(200, "获取成功", dataDTO);
        } catch (Exception e) {
            return new NodeResponse(500, "获取失败: " + e.getMessage(), null);
        }
    }

    @Override
    public NodeResponse getClusterById(Integer id) {
        try {
            StorageCluster cluster = storageClusterMapper.selectById(id);
            if (cluster != null) {
                NodeResponse.DataDTO.NodesDTO nodesDTO = new NodeResponse.DataDTO.NodesDTO();
                nodesDTO.setName(cluster.getName());
                nodesDTO.setId(cluster.getId());

                NodeResponse.DataDTO dataDTO = new NodeResponse.DataDTO();
                dataDTO.setNodes(List.of(nodesDTO));

                return new NodeResponse(200, "获取成功", dataDTO);
            } else {
                return new NodeResponse(404, "集群不存在", null);
            }
        } catch (Exception e) {
            return new NodeResponse(500, "获取失败: " + e.getMessage(), null);
        }
    }

    @Override
    public NodeResponse createCluster(StorageCluster cluster) {
        try {
            // 检查名称是否已存在
            if (storageClusterMapper.selectOne(new QueryWrapper<StorageCluster>().eq("name", cluster.getName())) != null) {
                return new NodeResponse(409, "集群名称已存在", null);
            }

            int result = storageClusterMapper.insert(cluster);
            if (result > 0) {
                return new NodeResponse(200, "创建成功", null);
            } else {
                return new NodeResponse(500, "创建失败", null);
            }
        } catch (Exception e) {
            return new NodeResponse(500, "创建失败: " + e.getMessage(), null);
        }
    }

    @Override
    public NodeResponse updateCluster(StorageCluster cluster) {
        try {
            StorageCluster existingCluster = storageClusterMapper.selectById(cluster.getId());
            if (existingCluster == null) {
                return new NodeResponse(404, "集群不存在", null);
            }

            // 检查名称是否已存在（排除自身）
            if (storageClusterMapper.selectOne(new QueryWrapper<StorageCluster>()
                    .eq("name", cluster.getName())
                    .ne("id", cluster.getId())) != null) {
                return new NodeResponse(409, "集群名称已存在", null);
            }

            int result = storageClusterMapper.updateById(cluster);
            if (result > 0) {
                return new NodeResponse(200, "更新成功", null);
            } else {
                return new NodeResponse(500, "更新失败", null);
            }
        } catch (Exception e) {
            return new NodeResponse(500, "更新失败: " + e.getMessage(), null);
        }
    }

    @Override
    public NodeResponse deleteCluster(Integer id) {
        try {
            StorageCluster cluster = storageClusterMapper.selectById(id);
            if (cluster == null) {
                return new NodeResponse(404, "集群不存在", null);
            }

            int result = storageClusterMapper.deleteById(id);
            if (result > 0) {
                return new NodeResponse(200, "删除成功", null);
            } else {
                return new NodeResponse(500, "删除失败", null);
            }
        } catch (Exception e) {
            return new NodeResponse(500, "删除失败: " + e.getMessage(), null);
        }
    }
}
