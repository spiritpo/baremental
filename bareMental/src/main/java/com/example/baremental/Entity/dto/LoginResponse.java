package com.example.baremental.Entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 登录响应DTO
 */
@Data
public class LoginResponse {
    
    @JsonProperty("token")
    private String token;
    
    @JsonProperty("user_info")
    private UserInfo userInfo;
    
    @Data
    public static class UserInfo {
        @JsonProperty("user_id")
        private Integer userId;
        
        @JsonProperty("username")
        private String username;
        
        @JsonProperty("email")
        private String email;
        
        @JsonProperty("role_name")
        private String roleName;
        
        @JsonProperty("permissions")
        private java.util.List<String> permissions;
    }
}