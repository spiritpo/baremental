package com.example.baremental.Entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 角色实体类
 */
@Data
@TableName("roles")
public class Role {
    
    @TableId(value = "role_id", type = IdType.AUTO)
    private Integer roleId;
    
    private String roleName;
    
    private String description;
    
    private LocalDateTime createTime;
    
    // 非数据库字段，用于返回权限信息
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private List<Permission> permissions;
}