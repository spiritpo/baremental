package com.example.baremental.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.baremental.Entity.Role;
import com.example.baremental.Entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    /**
     * 根据用户名查询用户及其角色权限信息
     */
    @Select("SELECT u.*, r.role_name, r.description as role_description " +
            "FROM users u " +
            "LEFT JOIN roles r ON u.role_id = r.role_id " +
            "WHERE u.username = #{username}")
    User selectUserWithRoleByUsername(String username);
    
    /**
     * 查询用户的权限列表
     */
    @Select("SELECT p.permission_key " +
            "FROM users u " +
            "JOIN roles r ON u.role_id = r.role_id " +
            "JOIN role_permissions rp ON r.role_id = rp.role_id " +
            "JOIN permissions p ON rp.permission_id = p.permission_id " +
            "WHERE u.user_id = #{userId}")
    List<String> selectUserPermissions(Integer userId);

    /**
     * 根据用户ID查询用户的角色信息
     */
    @Select("SELECT * from roles where role_id = (SELECT role_id from users where user_id = #{ userId})")
    Role selectRole(Integer userId);
}