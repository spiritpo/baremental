// Entity/dto/InstanceCreateDto.java
package com.example.baremental.Entity.dto;

import lombok.Data;

/**
 * 创建实例DTO
 */
@Data
public class InstanceCreateDto {
    private String name;                    // 实例名称
    private String sourceImage;             // 源镜像文件名
    private String description;             // 描述
    private String instanceType;            // 实例类型（可选）
    private Integer nodeId;                 // 绑定的DPU节点ID（必选）
}

