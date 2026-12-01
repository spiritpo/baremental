-- 创建实例管理表
-- 用于存储裸金属实例信息

USE `rack`;

-- 实例管理表
CREATE TABLE IF NOT EXISTS `instance_management` (
  `instance_id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '实例ID',
  `name` VARCHAR(255) NOT NULL COMMENT '实例名称',
  `description` TEXT COMMENT '实例描述',
  `status` VARCHAR(50) DEFAULT 'creating' COMMENT '实例状态 (如 creating, running, stopped, error, deleted)',
  `instance_type` VARCHAR(100) COMMENT '实例类型',
  `dpu_node_id` VARCHAR(50) COMMENT 'DPU节点ID',
  `volume_id` VARCHAR(50) COMMENT '卷ID',
  `source_image` VARCHAR(255) COMMENT '源镜像文件名',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `user_id` INT COMMENT '创建用户ID',
  `ip_address` VARCHAR(50) COMMENT 'IP地址',
  INDEX `idx_name` (`name`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='裸金属实例管理表';

