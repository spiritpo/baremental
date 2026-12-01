// Entity/dto/ImageUploadDto.java
package com.example.baremental.Entity.dto;

import lombok.Data;

/**
 * 镜像上传DTO
 */
@Data
public class ImageUploadDto {
    private String name;
    private String description;
    private String volumeName;
    private Integer capacity;
    private Integer storageClusterId;
    private String storageClusterName;
    private Integer createNodeCount;
}
