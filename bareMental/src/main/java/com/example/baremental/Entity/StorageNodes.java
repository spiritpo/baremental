package com.example.baremental.Entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

@TableName("storage_nodes")
public class StorageNodes {

    @TableId(value = "node_id",type = IdType.AUTO)
    private Integer nodeId;

    private String name;

    private String managementIp;



    private String mappingIp;

    public Integer getNodeId() {
        return nodeId;
    }

    public void setNodeId(Integer nodeId) {
        this.nodeId = nodeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getManagementIp() {
        return managementIp;
    }

    public void setManagementIp(String managementIp) {
        this.managementIp = managementIp;
    }

    public String getMappingIp() {
        return mappingIp;
    }

    public void setMappingIp(String mappingIp) {
        this.mappingIp = mappingIp;
    }
}
