package com.example.baremental.Entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体类
 */
@Data
@TableName("users")
public class User {
    
    @TableId(value = "user_id", type = IdType.AUTO)
    private Integer userId;
    
    private String username;
    
    @JsonIgnore  // 密码字段不返回给前端
    private String password;
    
    private String email;
    
    private String phone;
    
    private Integer roleId;
    
    private Integer status;  // 1-启用，0-禁用
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    // 非数据库字段，用于返回角色信息
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private Role role;
}