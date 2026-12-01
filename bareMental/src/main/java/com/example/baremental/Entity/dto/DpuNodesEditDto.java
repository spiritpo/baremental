package com.example.baremental.Entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;


public class DpuNodesEditDto {

    @JsonProperty("node_id")
    private Integer nodeId;

    @JsonProperty("name")
    private String name;

    @JsonProperty("management_ip")
    private String managementIp;

    @JsonProperty("storage_network")
    private String storageNetwork;

    @JsonProperty("bmc_ip")
    private String bmcIp;

    @JsonProperty("ipmi_username")
    private String ipmiUsername;

    @JsonProperty("ipmi_password")
    private String ipmiPassword;
    
    @JsonProperty("model")
    private String model;
    
    @JsonProperty("sn_number")
    private String snNumber;

    public DpuNodesEditDto() {
        this.nodeId = nodeId;
        this.name = name;
        this.managementIp = managementIp;
        this.storageNetwork = storageNetwork;
        this.bmcIp = bmcIp;
        this.ipmiUsername = ipmiUsername;
        this.ipmiPassword = ipmiPassword;
        this.model = model;
        this.snNumber = snNumber;
    }
    public DpuNodesEditDto(Integer nodeId, String name, String managementIp, String storageNetwork, String bmcIp, String ipmiUsername, String ipmiPassword, String model, String snNumber) {
        this.nodeId = nodeId;
        this.name = name;
        this.managementIp = managementIp;
        this.storageNetwork = storageNetwork;
        this.bmcIp = bmcIp;
        this.ipmiUsername = ipmiUsername;
        this.ipmiPassword = ipmiPassword;
        this.model = model;
        this.snNumber = snNumber;
    }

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


    public String getStorageNetwork() {
        return storageNetwork;
    }

    public void setStorageNetwork(String storageNetwork) {
        this.storageNetwork = storageNetwork;
    }

    public String getBmcIp() {
        return bmcIp;
    }

    public void setBmcIp(String bmcIp) {
        this.bmcIp = bmcIp;
    }

    public String getIpmiUsername() {
        return ipmiUsername;
    }

    public void setIpmiUsername(String ipmiUsername) {
        this.ipmiUsername = ipmiUsername;
    }

    public String getIpmiPassword() {
        return ipmiPassword;
    }

    public void setIpmiPassword(String ipmiPassword) {
        this.ipmiPassword = ipmiPassword;
    }
    
    public String getModel() {
        return model;
    }
    
    public void setModel(String model) {
        this.model = model;
    }
    
    public String getSnNumber() {
        return snNumber;
    }
    
    public void setSnNumber(String snNumber) {
        this.snNumber = snNumber;
    }
}