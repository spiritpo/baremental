/*
 Navicat Premium Data Transfer

 Source Server         : 127.0.0.1
 Source Server Type    : MySQL
 Source Server Version : 80034 (8.0.34)
 Source Host           : localhost:3306
 Source Schema         : scaleflash_dpu

 Target Server Type    : MySQL
 Target Server Version : 80034 (8.0.34)
 File Encoding         : 65001

 Date: 12/10/2025 13:55:36
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- Sanitized export: user accounts and operation logs were removed (they contained personal
-- emails/phones and plaintext passwords). Table structures and role/permission seed rows are kept.

-- ----------------------------
-- Table structure for dpu_nodes
-- ----------------------------
DROP TABLE IF EXISTS `dpu_nodes`;
CREATE TABLE `dpu_nodes`  (
  `node_id` int NOT NULL AUTO_INCREMENT COMMENT '节点ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '节点名称',
  `management_ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '管理IP地址',
  `mapping_ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '映射IP地址',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`node_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'DPU节点表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of dpu_nodes
-- ----------------------------

-- ----------------------------
-- Table structure for manage_nodes
-- ----------------------------
DROP TABLE IF EXISTS `manage_nodes`;
CREATE TABLE `manage_nodes`  (
  `node_id` int NOT NULL AUTO_INCREMENT COMMENT '节点ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '节点名称',
  `management_ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '管理IP地址',
  `mapping_ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '映射IP地址',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`node_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '管理节点表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of manage_nodes
-- ----------------------------

-- ----------------------------
-- Table structure for operation_logs
-- ----------------------------
DROP TABLE IF EXISTS `operation_logs`;
CREATE TABLE `operation_logs`  (
  `log_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '日志ID（UUID）',
  `user_id` int NULL DEFAULT NULL COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户名',
  `operation_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '操作类型',
  `operation_module` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '操作模块',
  `operation_desc` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '操作描述',
  `operation_params` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '操作参数（JSON格式）',
  `operation_result` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `ip_address` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作IP地址',
  `operation_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  `status` tinyint NOT NULL COMMENT '操作状态：1-成功，0-失败',
  PRIMARY KEY (`log_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_username`(`username` ASC) USING BTREE,
  INDEX `idx_operation_time`(`operation_time` ASC) USING BTREE,
  INDEX `idx_operation_type`(`operation_type` ASC) USING BTREE,
  INDEX `idx_operation_module`(`operation_module` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '操作日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of operation_logs
-- ----------------------------

-- ----------------------------
-- Table structure for permissions
-- ----------------------------
DROP TABLE IF EXISTS `permissions`;
CREATE TABLE `permissions`  (
  `permission_id` int NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `permission_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '权限名称',
  `permission_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '权限标识符',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '权限描述',
  PRIMARY KEY (`permission_id`) USING BTREE,
  UNIQUE INDEX `permission_key`(`permission_key` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '权限表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of permissions
-- ----------------------------
INSERT INTO `permissions` VALUES (1, '系统管理', 'SYSTEM_MANAGE', '系统配置和管理权限');
INSERT INTO `permissions` VALUES (2, '用户管理', 'USER_MANAGE', '用户增删改查权限');
INSERT INTO `permissions` VALUES (3, '节点管理', 'NODE_MANAGE', '节点增删改查权限');
INSERT INTO `permissions` VALUES (4, 'DPU管理', 'DPU_MANAGE', 'DPU设备管理权限');
INSERT INTO `permissions` VALUES (5, 'LUN管理', 'LUN_MANAGE', 'LUN映射管理权限');
INSERT INTO `permissions` VALUES (6, '日志查看', 'LOG_VIEW', '操作日志查看权限');
INSERT INTO `permissions` VALUES (7, '日志管理', 'LOG_MANAGE', '操作日志管理权限');
INSERT INTO `permissions` VALUES (8, '数据查看', 'DATA_VIEW', '数据查看权限');

-- ----------------------------
-- Table structure for role_permissions
-- ----------------------------
DROP TABLE IF EXISTS `role_permissions`;
CREATE TABLE `role_permissions`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` int NOT NULL COMMENT '角色ID',
  `permission_id` int NOT NULL COMMENT '权限ID',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_role_permission`(`role_id` ASC, `permission_id` ASC) USING BTREE,
  INDEX `permission_id`(`permission_id` ASC) USING BTREE,
  CONSTRAINT `role_permissions_ibfk_1` FOREIGN KEY (`role_id`) REFERENCES `roles` (`role_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `role_permissions_ibfk_2` FOREIGN KEY (`permission_id`) REFERENCES `permissions` (`permission_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 25 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色权限关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of role_permissions
-- ----------------------------
INSERT INTO `role_permissions` VALUES (7, 1, 1);
INSERT INTO `role_permissions` VALUES (8, 1, 2);
INSERT INTO `role_permissions` VALUES (6, 1, 3);
INSERT INTO `role_permissions` VALUES (2, 1, 4);
INSERT INTO `role_permissions` VALUES (5, 1, 5);
INSERT INTO `role_permissions` VALUES (4, 1, 6);
INSERT INTO `role_permissions` VALUES (3, 1, 7);
INSERT INTO `role_permissions` VALUES (1, 1, 8);
INSERT INTO `role_permissions` VALUES (20, 2, 3);
INSERT INTO `role_permissions` VALUES (17, 2, 4);
INSERT INTO `role_permissions` VALUES (19, 2, 5);
INSERT INTO `role_permissions` VALUES (18, 2, 6);
INSERT INTO `role_permissions` VALUES (16, 2, 8);
INSERT INTO `role_permissions` VALUES (24, 3, 6);
INSERT INTO `role_permissions` VALUES (23, 3, 8);

-- ----------------------------
-- Table structure for roles
-- ----------------------------
DROP TABLE IF EXISTS `roles`;
CREATE TABLE `roles`  (
  `role_id` int NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色名称',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '角色描述',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`role_id`) USING BTREE,
  UNIQUE INDEX `role_name`(`role_name` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of roles
-- ----------------------------
INSERT INTO `roles` VALUES (1, 'ADMIN', '系统管理员，拥有所有权限', '2025-08-17 22:14:38');
INSERT INTO `roles` VALUES (2, 'USER', '普通用户，拥有基本操作权限', '2025-08-17 22:14:38');
INSERT INTO `roles` VALUES (3, 'VIEWER', '只读用户，仅能查看数据', '2025-08-17 22:14:38');



-- ----------------------------
-- Table structure for storage_nodes
-- ----------------------------
DROP TABLE IF EXISTS `storage_nodes`;
CREATE TABLE `storage_nodes`  (
  `node_id` int NOT NULL AUTO_INCREMENT COMMENT '节点ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '节点名称',
  `management_ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '管理IP地址',
  `mapping_ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '映射IP地址',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`node_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '存储节点表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of storage_nodes
-- ----------------------------

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users`  (
  `user_id` int NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码（加密存储）',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号',
  `role_id` int NULL DEFAULT NULL COMMENT '角色ID',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  INDEX `role_id`(`role_id` ASC) USING BTREE,
  CONSTRAINT `users_ibfk_1` FOREIGN KEY (`role_id`) REFERENCES `roles` (`role_id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of users
-- ----------------------------

SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------
-- Table structure for storage_cluster
-- ----------------------------
DROP TABLE IF EXISTS `storage_cluster`;
CREATE TABLE `storage_cluster` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '存储集群ID，主键',
  `name` varchar(255) NOT NULL COMMENT '存储集群名称，唯一',
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='存储集群表';

-- ----------------------------
-- Table structure for images
-- ----------------------------
DROP TABLE IF EXISTS `images`;
CREATE TABLE `images` (
  `image_id` int NOT NULL AUTO_INCREMENT COMMENT '镜像ID，主键',
  `name` varchar(255) NOT NULL COMMENT '镜像名称',
  `description` text COMMENT '镜像描述',
  `file_path` varchar(512) NOT NULL COMMENT '镜像文件存储路径',
  `file_name` varchar(255) NOT NULL COMMENT '镜像文件名',
  `file_size` bigint DEFAULT NULL COMMENT '镜像文件大小（字节）',
  `file_type` varchar(50) DEFAULT NULL COMMENT '镜像文件类型（如 qcow2、raw 等）',
  `status` enum('uploading','imported','exported','deleted') DEFAULT 'uploading' COMMENT '镜像状态：上传中/已导入/已导出/已删除',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  `user_id` int DEFAULT NULL COMMENT '所属用户ID',
  `file_md5` varchar(32) DEFAULT NULL COMMENT '镜像文件MD5校验值',
  `volume_name` varchar(255) DEFAULT NULL COMMENT '关联的卷名称',
  KEY `idx_user_id` (`user_id`)
  -- 注意: 外键约束将在 users 表存在后手动添加
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='镜像表';

-- ----------------------------
-- Table structure for disk_template_management
-- ----------------------------
DROP TABLE IF EXISTS `disk_template_management`;
CREATE TABLE `disk_template_management` (
  `template_id` int NOT NULL AUTO_INCREMENT COMMENT '磁盘模板ID，主键',
  `image_id` int DEFAULT NULL COMMENT '关联的镜像ID',
  `name` varchar(255) NOT NULL COMMENT '模板名称',
  `description` text COMMENT '模板描述',
  `volume_name` varchar(255) DEFAULT NULL COMMENT '卷名称',
  `file_path` varchar(512) DEFAULT NULL COMMENT '模板文件路径',
  `file_name` varchar(255) DEFAULT NULL COMMENT '模板文件名',
  `file_size` bigint DEFAULT NULL COMMENT '模板文件大小（字节）',
  `file_type` varchar(50) DEFAULT NULL COMMENT '模板文件类型',
  `status` varchar(50) NOT NULL DEFAULT 'available' COMMENT '模板状态（如 available, in-use, deleted 等）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  `user_id` int DEFAULT NULL COMMENT '所属用户ID',
  `file_md5` varchar(32) DEFAULT NULL COMMENT '模板文件MD5校验值',
  `master_disk_size` bigint DEFAULT NULL COMMENT '主磁盘大小（字节）',
  `storage_cluster_id` int DEFAULT NULL COMMENT '所属存储集群ID',
  KEY `idx_storage_cluster_id` (`storage_cluster_id`),
  KEY `idx_user_id` (`user_id`)
  -- 注意: 外键约束将在相关表存在后手动添加
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='磁盘模板管理表';

-- ----------------------------
-- Table structure for dpu_nodes
-- ----------------------------
DROP TABLE IF EXISTS `dpu_nodes`;
CREATE TABLE `dpu_nodes` (
  `node_id` int NOT NULL AUTO_INCREMENT COMMENT 'DPU节点ID，主键',
  `name` varchar(100) NOT NULL COMMENT '节点名称',
  `management_ip` varchar(50) NOT NULL COMMENT '管理IP地址',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  `ipmi_username` varchar(255) DEFAULT NULL COMMENT 'IPMI用户名',
  `ipmi_password` varchar(255) DEFAULT NULL COMMENT 'IPMI密码（建议加密存储）',
  `model` varchar(100) DEFAULT NULL COMMENT '设备型号',
  `sn_number` varchar(100) DEFAULT NULL COMMENT '序列号（Serial Number）',
  `storage_network` varchar(50) DEFAULT NULL COMMENT '存储网络地址段或标识',
  `bmc_ip` varchar(50) DEFAULT NULL COMMENT 'BMC IP地址',
  `dpu_host_IP` varchar(39) DEFAULT NULL COMMENT 'DPU主机侧IP地址（支持IPv6）',
  `dpu_os_IP` varchar(39) DEFAULT NULL COMMENT 'DPU操作系统侧IP地址（支持IPv6）',
  PRIMARY KEY (`node_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='DPU节点表';

-- ----------------------------
-- Table structure for instance_management
-- ----------------------------
DROP TABLE IF EXISTS `instance_management`;
CREATE TABLE `instance_management` (
  `instance_id` int NOT NULL AUTO_INCREMENT COMMENT '实例ID，主键',
  `name` varchar(255) NOT NULL COMMENT '实例名称',
  `description` text COMMENT '实例描述',
  `status` varchar(50) NOT NULL COMMENT '实例状态（如 active, stopped, error 等）',
  `instance_type` varchar(100) DEFAULT NULL COMMENT '实例类型（规格）',
  `source_image` varchar(255) DEFAULT NULL COMMENT '源镜像名称或标识',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  `user_id` int NOT NULL COMMENT '所属用户ID',
  `node_id` int DEFAULT NULL COMMENT '部署的DPU节点ID',
  `storage_cluster_id` int DEFAULT NULL COMMENT '所属存储集群ID',
  KEY `idx_node_id` (`node_id`),
  KEY `idx_storage_cluster_id` (`storage_cluster_id`)
  -- 注意: 外键约束将在相关表存在后手动添加
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='实例管理表';

-- =============================================================================
-- 手动添加外键约束
-- 假设 `users` 表已存在，其主键为 `user_id`
-- =============================================================================

-- 为 `images` 表添加外键
ALTER TABLE `images`
ADD CONSTRAINT `fk_images_user_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE SET NULL ON UPDATE CASCADE;

-- 为 `disk_template_management` 表添加外键
ALTER TABLE `disk_template_management`
ADD CONSTRAINT `fk_disk_tmpl_user_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE SET NULL ON UPDATE CASCADE,
ADD CONSTRAINT `fk_disk_tmpl_storage_cluster_id` FOREIGN KEY (`storage_cluster_id`) REFERENCES `storage_cluster` (`id`) ON DELETE SET NULL ON UPDATE CASCADE;

-- 为 `instance_management` 表添加外键
ALTER TABLE `instance_management`
ADD CONSTRAINT `fk_instance_user_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
ADD CONSTRAINT `fk_instance_node_id` FOREIGN KEY (`node_id`) REFERENCES `dpu_nodes` (`node_id`) ON DELETE SET NULL ON UPDATE CASCADE,
ADD CONSTRAINT `fk_instance_storage_cluster_id` FOREIGN KEY (`storage_cluster_id`) REFERENCES `storage_cluster` (`id`) ON DELETE SET NULL ON UPDATE CASCADE;