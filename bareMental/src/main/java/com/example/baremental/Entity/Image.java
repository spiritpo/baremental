// Entity/Image.java
package com.example.baremental.Entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 镜像实体类
 */
@Data
@TableName("images")
public class Image {

    @TableId(value = "image_id", type = IdType.AUTO)
    private Integer imageId;

    private String name;                    // 镜像名称
    private String description;             // 描述
    private String filePath;                // 存储路径
    private String fileName;                // 文件名
    private Long fileSize;                  // 文件大小
    private String fileType;                // 文件类型（img, qcow2等）
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer userId;                 // 创建用户ID
    private String fileMd5;                 // 文件MD5值，用于重复校验
    private String volumeName;              // 卷名
    
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String storageClusterName;      // 存储集群名称（非数据库字段）
}
