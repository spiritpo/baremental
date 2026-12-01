package com.example.baremental.Controller;

import com.example.baremental.Entity.dto.LoginRequest;
import com.example.baremental.Entity.dto.LoginResponse;
import com.example.baremental.Entity.dto.RegisterRequest;
import com.example.baremental.Service.UserService;
import com.example.baremental.Utils.ResponseUtil;
import com.example.baremental.annotation.OperationLog;
import com.example.baremental.common.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 用户认证控制器
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    @OperationLog(operationType = "LOGIN", operationModule = "用户认证", operationDesc = "用户登录", recordParams = false, recordResult = false)
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Validated @RequestBody LoginRequest loginRequest) {
        try {
            LoginResponse loginResponse = userService.login(loginRequest);
            return ResponseUtil.success("登录成功", loginResponse);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.badRequest(e.getMessage()));
        }
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    @OperationLog(operationType = "CREATE", operationModule = "用户管理", operationDesc = "用户注册", recordParams = false, recordResult = false)
    public ResponseEntity<ApiResponse<Void>> register(@Validated @RequestBody RegisterRequest registerRequest) {
        try {
            userService.register(registerRequest);
            return ResponseUtil.success("注册成功", null);
        } catch (Exception e) {
            return ResponseUtil.badRequest(e.getMessage());
        }
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    @OperationLog(operationType = "LOGOUT", operationModule = "用户认证", operationDesc = "用户登出")
    public ResponseEntity<ApiResponse<Void>> logout() {
        return ResponseUtil.success("登出成功", null);
    }
}
