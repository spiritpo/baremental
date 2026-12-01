-- MySQL 数据库添加型号和SN号字段SQL语句
USE `scaleflash_dpu`;

-- 为dpu_nodes表添加型号字段 (非必填)
ALTER TABLE `dpu_nodes` 
ADD COLUMN `model` VARCHAR(100) NULL COMMENT 'DPU型号' AFTER `ipmi_password`;

-- 为dpu_nodes表添加SN号字段 (非必填)
ALTER TABLE `dpu_nodes` 
ADD COLUMN `sn_number` VARCHAR(100) NULL COMMENT 'DPU序列号' AFTER `model`;

-- H2数据库兼容版本添加型号和SN号字段SQL语句
-- ALTER TABLE dpu_nodes 
-- ADD COLUMN model VARCHAR(100) NULL;

-- ALTER TABLE dpu_nodes 
-- ADD COLUMN sn_number VARCHAR(100) NULL;

-- 注意：H2数据库的ALTER语句需要在使用时取消注释