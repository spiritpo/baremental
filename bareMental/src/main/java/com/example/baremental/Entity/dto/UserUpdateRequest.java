package com.example.baremental.Entity.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


/**
 * 用户更新请求DTO
 */
@Data
public class UserUpdateRequest {
    
    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Integer userId;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 邮箱
     */
    @Email(message = "邮箱格式不正确")
    private String email;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 角色ID
     */
    private Integer roleId;
    
    /**
     * 用户状态（1-启用，0-禁用）
     */
    private Integer status;
}