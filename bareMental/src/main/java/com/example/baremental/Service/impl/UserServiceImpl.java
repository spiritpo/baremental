package com.example.baremental.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.baremental.Entity.User;
import com.example.baremental.Entity.dto.*;
import com.example.baremental.Service.UserService;
import com.example.baremental.Utils.JwtUtil;
import com.example.baremental.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.util.StringUtils;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        // 查询用户
        User user = userMapper.selectUserWithRoleByUsername(loginRequest.getUsername());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 验证密码
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        
        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new RuntimeException("用户已被禁用");
        }

        user.setRole(userMapper.selectRole(user.getUserId()));

        // 生成JWT令牌
        String roleName = user.getRole() != null ? user.getRole().getRoleName() : "USER";
        String token = jwtUtil.generateToken(user.getUsername(), user.getUserId(), roleName);
        
        // 获取用户权限
        List<String> permissions = userMapper.selectUserPermissions(user.getUserId());
        
        // 构建响应
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        
        LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo();
        userInfo.setUserId(user.getUserId());
        userInfo.setUsername(user.getUsername());
        userInfo.setEmail(user.getEmail());
        userInfo.setRoleName(roleName);
        userInfo.setPermissions(permissions);
        
        response.setUserInfo(userInfo);
        
        return response;
    }
    
    @Override
    public void register(RegisterRequest registerRequest) {
        // 检查用户名是否已存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", registerRequest.getUsername());
        User existingUser = userMapper.selectOne(queryWrapper);
        if (existingUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 创建新用户
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setEmail(registerRequest.getEmail());
        user.setPhone(registerRequest.getPhone());
        user.setRoleId(2); // 默认为普通用户角色
        user.setStatus(1); // 默认启用
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        
        userMapper.insert(user);
    }
    
    @Override
    public User getUserByUsername(String username) {
        return userMapper.selectUserWithRoleByUsername(username);
    }
    
    @Override
    public User getUserById(Integer userId) {
        return userMapper.selectById(userId);
    }
    
    @Override
    public List<String> getUserPermissions(Integer userId) {
        return userMapper.selectUserPermissions(userId);
    }
    
    @Override
    public void updateUser(User user) {
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }
    
    @Override
    public void deleteUser(Integer userId) {
        userMapper.deleteById(userId);
    }
    
    @Override
    public List<User> getAllUsers() {
        return userMapper.selectList(null);
    }
    
    @Override
    public IPage<User> getUserPage(UserQueryRequest queryRequest) {
        Page<User> page = new Page<>(queryRequest.getPageNum(), queryRequest.getPageSize());
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        
        // 用户名模糊查询
        if (StringUtils.hasText(queryRequest.getUsername())) {
            queryWrapper.like("username", queryRequest.getUsername());
        }
        
        // 邮箱模糊查询
        if (StringUtils.hasText(queryRequest.getEmail())) {
            queryWrapper.like("email", queryRequest.getEmail());
        }
        
        // 手机号模糊查询
        if (StringUtils.hasText(queryRequest.getPhone())) {
            queryWrapper.like("phone", queryRequest.getPhone());
        }
        
        // 角色ID精确查询
        if (queryRequest.getRoleId() != null) {
            queryWrapper.eq("role_id", queryRequest.getRoleId());
        }
        
        // 状态精确查询
        if (queryRequest.getStatus() != null) {
            queryWrapper.eq("status", queryRequest.getStatus());
        }
        
        // 创建时间范围查询
        if (StringUtils.hasText(queryRequest.getCreateTimeStart())) {
            queryWrapper.ge("create_time", queryRequest.getCreateTimeStart());
        }
        if (StringUtils.hasText(queryRequest.getCreateTimeEnd())) {
            queryWrapper.le("create_time", queryRequest.getCreateTimeEnd());
        }
        
        // 按创建时间倒序排列
        queryWrapper.orderByDesc("create_time");
        
        return userMapper.selectPage(page, queryWrapper);
    }
    
    @Override
    public void updateUserStatus(Integer userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        user.setStatus(status);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }
    
    @Override
    public void resetPassword(ResetPasswordRequest resetPasswordRequest) {
        User user = userMapper.selectById(resetPasswordRequest.getUserId());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        user.setPassword(passwordEncoder.encode(resetPasswordRequest.getNewPassword()));
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }
    
    @Override
    public void adminUpdateUser(UserUpdateRequest updateRequest) {
        User user = userMapper.selectById(updateRequest.getUserId());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 检查用户名是否已被其他用户使用
        if (StringUtils.hasText(updateRequest.getUsername()) && 
            !updateRequest.getUsername().equals(user.getUsername())) {
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("username", updateRequest.getUsername())
                       .ne("user_id", updateRequest.getUserId());
            User existingUser = userMapper.selectOne(queryWrapper);
            if (existingUser != null) {
                throw new RuntimeException("用户名已存在");
            }
            user.setUsername(updateRequest.getUsername());
        }
        
        // 更新其他字段
        if (StringUtils.hasText(updateRequest.getEmail())) {
            user.setEmail(updateRequest.getEmail());
        }
        if (StringUtils.hasText(updateRequest.getPhone())) {
            user.setPhone(updateRequest.getPhone());
        }
        if (updateRequest.getRoleId() != null) {
            user.setRoleId(updateRequest.getRoleId());
        }
        if (updateRequest.getStatus() != null) {
            user.setStatus(updateRequest.getStatus());
        }
        
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }
    
    @Override
    public void batchDeleteUsers(List<Integer> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            throw new RuntimeException("用户ID列表不能为空");
        }
        
        // 检查是否包含管理员用户（假设roleId=1为管理员）
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("user_id", userIds).eq("role_id", 1);
        List<User> adminUsers = userMapper.selectList(queryWrapper);
        if (!adminUsers.isEmpty()) {
            throw new RuntimeException("不能删除管理员用户");
        }
        
        userMapper.deleteBatchIds(userIds);
    }
}