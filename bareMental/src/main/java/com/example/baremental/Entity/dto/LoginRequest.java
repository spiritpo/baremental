package com.example.baremental.Entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * 登录请求DTO
 */
@Data
public class LoginRequest {
    
    @NotBlank(message = "用户名不能为空")
    @JsonProperty("username")
    private String username;
    
    @NotBlank(message = "密码不能为空")
    @JsonProperty("password")
    private String password;
}