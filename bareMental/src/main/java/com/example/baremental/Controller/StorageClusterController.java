package com.example.baremental.Controller;

import com.example.baremental.Entity.StorageCluster;
import com.example.baremental.Entity.NodeResponse;
import com.example.baremental.Service.StorageClusterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/storage_clusters")
public class StorageClusterController {

    @Autowired
    private StorageClusterService storageClusterService;

    /**
     * 获取所有集群
     */
    @GetMapping("/list")
    public NodeResponse getAllClusters() {
        return storageClusterService.getAllClusters();
    }

    /**
     * 根据ID获取集群
     */
    @GetMapping("/{id}")
    public NodeResponse getClusterById(@PathVariable Integer id) {
        return storageClusterService.getClusterById(id);
    }

    /**
     * 创建集群
     */
    @PostMapping("/create")
    public NodeResponse createCluster(@RequestBody StorageCluster cluster) {
        return storageClusterService.createCluster(cluster);
    }

    /**
     * 更新集群
     */
    @PutMapping("/update")
    public NodeResponse updateCluster(@RequestBody StorageCluster cluster) {
        return storageClusterService.updateCluster(cluster);
    }

    /**
     * 删除集群
     */
    @DeleteMapping("/delete/{id}")
    public NodeResponse deleteCluster(@PathVariable Integer id) {
        return storageClusterService.deleteCluster(id);
    }
}
