// Entity/Instance.java
package com.example.baremental.Entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 实例实体类
 */
@Data
@TableName("instance_management")
 public class Instance {

    @TableId(value = "instance_id", type = IdType.AUTO)
    private Integer instanceId;

    private String name;                    // 实例名称
    private String description;             // 实例描述
    private String status;                 // 实例状态 (如 creating, running, stopped, error, deleted)
    private String instanceType;           // 实例类型
    private String sourceImage;            // 源镜像文件名
    private LocalDateTime createTime;      // 创建时间
    private LocalDateTime updateTime;      // 更新时间
    private Integer userId;                // 创建用户ID
    private Integer nodeId;                // 绑定的DPU节点ID（外键 dpu_nodes.node_id）
}

