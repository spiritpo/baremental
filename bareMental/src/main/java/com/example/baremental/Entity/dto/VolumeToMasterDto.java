package com.example.baremental.Entity.dto;

import lombok.Data;

@Data
public class VolumeToMasterDto {
    private String volumeName;
    private String name;
    private String description;
    private Integer capacity;
    private String storageClusterName;
}
