package com.example.baremental.Controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.baremental.Entity.User;
import com.example.baremental.Entity.dto.*;
import com.example.baremental.Service.UserService;
import com.example.baremental.annotation.OperationLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户管理控制器（管理员专用）
 */
@RestController
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserManagementController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 分页查询用户列表
     */
    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> getUserList(UserQueryRequest queryRequest) {
        Map<String, Object> response = new HashMap<>();
        try {
            IPage<User> userPage = userService.getUserPage(queryRequest);
            
            Map<String, Object> data = new HashMap<>();
            data.put("records", userPage.getRecords());
            data.put("total", userPage.getTotal());
            data.put("current", userPage.getCurrent());
            data.put("size", userPage.getSize());
            data.put("pages", userPage.getPages());
            
            response.put("code", 200);
            response.put("msg", "查询成功");
            response.put("data", data);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("msg", "查询失败: " + e.getMessage());
            response.put("data", null);
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 查询用户详情
     */
    @GetMapping("/{userId}")
    public ResponseEntity<Map<String, Object>> getUserDetail(@PathVariable Integer userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = userService.getUserById(userId);
            if (user == null) {
                response.put("code", 404);
                response.put("msg", "用户不存在");
                response.put("data", null);
                return ResponseEntity.notFound().build();
            }
            
            response.put("code", 200);
            response.put("msg", "查询成功");
            response.put("data", user);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("msg", "查询失败: " + e.getMessage());
            response.put("data", null);
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 更新用户信息
     */
    @PutMapping("/update")
    @OperationLog(operationType = "UPDATE", operationModule = "用户管理", operationDesc = "更新用户信息")
    public ResponseEntity<Map<String, Object>> updateUser(@Validated @RequestBody UserUpdateRequest updateRequest) {
        Map<String, Object> response = new HashMap<>();
        try {
            userService.adminUpdateUser(updateRequest);
            response.put("code", 200);
            response.put("msg", "更新成功");
            response.put("data", null);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 400);
            response.put("msg", "更新失败: " + e.getMessage());
            response.put("data", null);
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 删除用户
     */
    @DeleteMapping("/{userId}")
    @OperationLog(operationType = "DELETE", operationModule = "用户管理", operationDesc = "删除用户")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable Integer userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            userService.deleteUser(userId);
            response.put("code", 200);
            response.put("msg", "删除成功");
            response.put("data", null);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 400);
            response.put("msg", "删除失败: " + e.getMessage());
            response.put("data", null);
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 批量删除用户
     */
    @DeleteMapping("/batch")
    @OperationLog(operationType = "DELETE", operationModule = "用户管理", operationDesc = "批量删除用户")
    public ResponseEntity<Map<String, Object>> batchDeleteUsers(@RequestBody List<Integer> userIds) {
        Map<String, Object> response = new HashMap<>();
        try {
            userService.batchDeleteUsers(userIds);
            response.put("code", 200);
            response.put("msg", "批量删除成功");
            response.put("data", null);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 400);
            response.put("msg", "批量删除失败: " + e.getMessage());
            response.put("data", null);
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 启用/禁用用户
     */
    @PutMapping("/{userId}/status")
    @OperationLog(operationType = "UPDATE", operationModule = "用户管理", operationDesc = "更新用户状态")
    public ResponseEntity<Map<String, Object>> updateUserStatus(
            @PathVariable Integer userId, 
            @RequestParam Integer status) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (status != 0 && status != 1) {
                response.put("code", 400);
                response.put("msg", "状态值无效，只能是0（禁用）或1（启用）");
                response.put("data", null);
                return ResponseEntity.badRequest().body(response);
            }
            
            userService.updateUserStatus(userId, status);
            String statusText = status == 1 ? "启用" : "禁用";
            response.put("code", 200);
            response.put("msg", statusText + "成功");
            response.put("data", null);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 400);
            response.put("msg", "状态更新失败: " + e.getMessage());
            response.put("data", null);
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 重置用户密码
     */
    @PutMapping("/reset-password")
    @OperationLog(operationType = "UPDATE", operationModule = "用户管理", operationDesc = "重置用户密码", recordParams = false)
    public ResponseEntity<Map<String, Object>> resetPassword(@Validated @RequestBody ResetPasswordRequest resetPasswordRequest) {
        Map<String, Object> response = new HashMap<>();
        try {
            userService.resetPassword(resetPasswordRequest);
            response.put("code", 200);
            response.put("msg", "密码重置成功");
            response.put("data", null);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("code", 400);
            response.put("msg", "密码重置失败: " + e.getMessage());
            response.put("data", null);
            return ResponseEntity.badRequest().body(response);
        }
    }
}