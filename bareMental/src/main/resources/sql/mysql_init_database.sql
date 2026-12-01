-- ScaleFlash DPU 系统 MySQL 数据库初始化脚本
-- 创建时间：2024-12-19
-- 说明：包含所有必要的表结构和初始数据

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS `scaleflash_dpu` 
DEFAULT CHARACTER SET utf8mb4 
DEFAULT COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE `scaleflash_dpu`;

-- ========================================
-- 1. 用户管理相关表
-- ========================================

-- 角色表
CREATE TABLE IF NOT EXISTS `roles` (
  `role_id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '角色ID',
  `role_name` VARCHAR(50) NOT NULL UNIQUE COMMENT '角色名称',
  `description` VARCHAR(200) COMMENT '角色描述',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 权限表
CREATE TABLE IF NOT EXISTS `permissions` (
  `permission_id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '权限ID',
  `permission_name` VARCHAR(100) NOT NULL COMMENT '权限名称',
  `permission_key` VARCHAR(100) NOT NULL UNIQUE COMMENT '权限标识符',
  `description` VARCHAR(200) COMMENT '权限描述'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS `role_permissions` (
  `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  `role_id` INT NOT NULL COMMENT '角色ID',
  `permission_id` INT NOT NULL COMMENT '权限ID',
  FOREIGN KEY (`role_id`) REFERENCES `roles`(`role_id`) ON DELETE CASCADE,
  FOREIGN KEY (`permission_id`) REFERENCES `permissions`(`permission_id`) ON DELETE CASCADE,
  UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 用户表
CREATE TABLE IF NOT EXISTS `users` (
  `user_id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码（加密存储）',
  `email` VARCHAR(100) COMMENT '邮箱',
  `phone` VARCHAR(20) COMMENT '手机号',
  `role_id` INT COMMENT '角色ID',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  FOREIGN KEY (`role_id`) REFERENCES `roles`(`role_id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ========================================
-- 2. 节点管理相关表
-- ========================================

-- 管理节点表
CREATE TABLE IF NOT EXISTS `manage_nodes` (
  `node_id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '节点ID',
  `name` VARCHAR(100) NOT NULL COMMENT '节点名称',
  `management_ip` VARCHAR(50) NOT NULL COMMENT '管理IP地址',
  `mapping_ip` VARCHAR(50) NOT NULL COMMENT '映射IP地址',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理节点表';

-- 存储节点表
CREATE TABLE IF NOT EXISTS `storage_nodes` (
  `node_id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '节点ID',
  `name` VARCHAR(100) NOT NULL COMMENT '节点名称',
  `management_ip` VARCHAR(50) NOT NULL COMMENT '管理IP地址',
  `mapping_ip` VARCHAR(50) NOT NULL COMMENT '映射IP地址',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='存储节点表';

-- DPU节点表
CREATE TABLE IF NOT EXISTS `dpu_nodes` (
  `node_id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '节点ID',
  `name` VARCHAR(100) NOT NULL COMMENT '节点名称',
  `management_ip` VARCHAR(50) NOT NULL COMMENT '管理IP地址',
  `mapping_ip` VARCHAR(50) NOT NULL COMMENT '映射IP地址',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='DPU节点表';

-- ========================================
-- 3. 操作日志表
-- ========================================

-- 操作日志表
CREATE TABLE IF NOT EXISTS `operation_logs` (
  `log_id` VARCHAR(32) PRIMARY KEY COMMENT '日志ID（UUID）',
  `user_id` INT COMMENT '用户ID',
  `username` VARCHAR(50) COMMENT '用户名',
  `operation_type` VARCHAR(50) NOT NULL COMMENT '操作类型',
  `operation_module` VARCHAR(50) NOT NULL COMMENT '操作模块',
  `operation_desc` VARCHAR(500) NOT NULL COMMENT '操作描述',
  `operation_params` TEXT COMMENT '操作参数（JSON格式）',
  `operation_result` TEXT COMMENT '操作结果或错误信息',
  `ip_address` VARCHAR(50) COMMENT '操作IP地址',
  `operation_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  `status` TINYINT NOT NULL COMMENT '操作状态：1-成功，0-失败',
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_username` (`username`),
  INDEX `idx_operation_time` (`operation_time`),
  INDEX `idx_operation_type` (`operation_type`),
  INDEX `idx_operation_module` (`operation_module`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ========================================
-- 4. 插入初始数据
-- ========================================

-- 插入默认角色
INSERT INTO `roles` (`role_name`, `description`) VALUES
('ADMIN', '系统管理员，拥有所有权限'),
('USER', '普通用户，拥有基本操作权限'),
('VIEWER', '只读用户，仅能查看数据')
ON DUPLICATE KEY UPDATE `description` = VALUES(`description`);

-- 插入默认权限
INSERT INTO `permissions` (`permission_name`, `permission_key`, `description`) VALUES
('系统管理', 'SYSTEM_MANAGE', '系统配置和管理权限'),
('用户管理', 'USER_MANAGE', '用户增删改查权限'),
('节点管理', 'NODE_MANAGE', '节点增删改查权限'),
('DPU管理', 'DPU_MANAGE', 'DPU设备管理权限'),
('LUN管理', 'LUN_MANAGE', 'LUN映射管理权限'),
('日志查看', 'LOG_VIEW', '操作日志查看权限'),
('日志管理', 'LOG_MANAGE', '操作日志管理权限'),
('数据查看', 'DATA_VIEW', '数据查看权限')
ON DUPLICATE KEY UPDATE `description` = VALUES(`description`);

-- 为管理员角色分配所有权限
INSERT INTO `role_permissions` (`role_id`, `permission_id`)
SELECT r.role_id, p.permission_id
FROM `roles` r, `permissions` p
WHERE r.role_name = 'ADMIN'
ON DUPLICATE KEY UPDATE `role_id` = VALUES(`role_id`);

-- 为普通用户分配基本权限
INSERT INTO `role_permissions` (`role_id`, `permission_id`)
SELECT r.role_id, p.permission_id
FROM `roles` r, `permissions` p
WHERE r.role_name = 'USER' AND p.permission_key IN ('NODE_MANAGE', 'DPU_MANAGE', 'LUN_MANAGE', 'DATA_VIEW', 'LOG_VIEW')
ON DUPLICATE KEY UPDATE `role_id` = VALUES(`role_id`);

-- 为只读用户分配查看权限
INSERT INTO `role_permissions` (`role_id`, `permission_id`)
SELECT r.role_id, p.permission_id
FROM `roles` r, `permissions` p
WHERE r.role_name = 'VIEWER' AND p.permission_key IN ('DATA_VIEW', 'LOG_VIEW')
ON DUPLICATE KEY UPDATE `role_id` = VALUES(`role_id`);

-- 创建默认管理员用户（密码：admin123，已使用BCrypt加密）
INSERT INTO `users` (`username`, `password`, `email`, `role_id`, `status`)
SELECT 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'admin@scaleflash.com', r.role_id, 1
FROM `roles` r
WHERE r.role_name = 'ADMIN'
ON DUPLICATE KEY UPDATE `email` = VALUES(`email`);

-- ========================================
-- 5. 创建索引优化查询性能
-- ========================================

-- 用户表索引
CREATE INDEX IF NOT EXISTS `idx_users_username` ON `users`(`username`);
CREATE INDEX IF NOT EXISTS `idx_users_email` ON `users`(`email`);
CREATE INDEX IF NOT EXISTS `idx_users_status` ON `users`(`status`);

-- 节点表索引
CREATE INDEX IF NOT EXISTS `idx_manage_nodes_name` ON `manage_nodes`(`name`);
CREATE INDEX IF NOT EXISTS `idx_storage_nodes_name` ON `storage_nodes`(`name`);
CREATE INDEX IF NOT EXISTS `idx_dpu_nodes_name` ON `dpu_nodes`(`name`);

-- ========================================
-- 初始化完成
-- ========================================

-- 显示创建的表
SHOW TABLES;

-- 显示用户统计
SELECT 
    '用户统计' as '统计类型',
    COUNT(*) as '数量'
FROM `users`
UNION ALL
SELECT 
    '角色统计' as '统计类型',
    COUNT(*) as '数量'
FROM `roles`
UNION ALL
SELECT 
    '权限统计' as '统计类型',
    COUNT(*) as '数量'
FROM `permissions`;

SELECT '数据库初始化完成！' as '状态';