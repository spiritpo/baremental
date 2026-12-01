package com.example.baremental.Entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 权限实体类
 */
@Data
@TableName("permissions")
public class Permission {
    
    @TableId(value = "permission_id", type = IdType.AUTO)
    private Integer permissionId;
    
    private String permissionName;
    
    private String permissionKey;
    
    private String description;
}