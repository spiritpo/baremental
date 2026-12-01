// Entity/DiskTemplate.java
package com.example.baremental.Entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("disk_template_management")
public class DiskTemplate {

    @TableId(value = "template_id", type = IdType.AUTO)
    private Integer templateId;

    private Integer imageId;                // 关联的镜像ID
    private String name;                    // 母盘名称
    private String description;             // 描述
    private String volumeName;              // 卷名(LUN名)
    private String filePath;                // 镜像文件路径(原始上传路径)
    private String fileName;                // 文件名
    private Long fileSize;                  // 文件大小
    private String fileType;                // 文件类型
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer userId;                 // 创建用户ID
    private String fileMd5;                 // 文件MD5值
    private Integer masterDiskSize;         // 母盘大小（GB），导入到的卷的大小
    private Integer storageClusterId;       // 存储集群ID
}
