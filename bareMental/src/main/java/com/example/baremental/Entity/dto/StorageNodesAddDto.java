package com.example.baremental.Entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;


public class StorageNodesAddDto {

    @JsonProperty("name")
    private String name;

    @JsonProperty("management_ip")
    private String managementIp;

    @JsonProperty("mapping_ip")
    private String mappingIp;


    public StorageNodesAddDto() {
    }

    public StorageNodesAddDto(String name, String managementIp, String mappingIp) {
        this.name = name;
        this.managementIp = managementIp;
        this.mappingIp = mappingIp;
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