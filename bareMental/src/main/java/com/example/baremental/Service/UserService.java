package com.example.baremental.Service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.baremental.Entity.User;
import com.example.baremental.Entity.dto.*;

import java.util.List;

/**
 * 用户服务接口
 */
public interface UserService {
    
    /**
     * 用户登录
     */
    LoginResponse login(LoginRequest loginRequest);
    
    /**
     * 用户注册
     */
    void register(RegisterRequest registerRequest);
    
    /**
     * 根据用户名查询用户
     */
    User getUserByUsername(String username);
    
    /**
     * 根据用户ID查询用户
     */
    User getUserById(Integer userId);
    
    /**
     * 获取用户权限列表
     */
    List<String> getUserPermissions(Integer userId);
    
    /**
     * 更新用户信息
     */
    void updateUser(User user);
    
    /**
     * 删除用户
     */
    void deleteUser(Integer userId);
    
    /**
     * 获取所有用户
     */
    List<User> getAllUsers();
    
    /**
     * 分页查询用户
     */
    IPage<User> getUserPage(UserQueryRequest queryRequest);
    
    /**
     * 更新用户状态（启用/禁用）
     */
    void updateUserStatus(Integer userId, Integer status);
    
    /**
     * 重置用户密码
     */
    void resetPassword(ResetPasswordRequest resetPasswordRequest);
    
    /**
     * 管理员更新用户信息
     */
    void adminUpdateUser(UserUpdateRequest updateRequest);
    
    /**
     * 批量删除用户
     */
    void batchDeleteUsers(List<Integer> userIds);
}