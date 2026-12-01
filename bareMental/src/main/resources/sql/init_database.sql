-- ScaleFlash DPU 系统数据库初始化脚本
-- H2数据库兼容版本

-- 1. 用户表
CREATE TABLE IF NOT EXISTS users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    role_id INT,
    status TINYINT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. 角色表
CREATE TABLE IF NOT EXISTS roles (
    role_id INT PRIMARY KEY AUTO_INCREMENT,
    role_name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(200),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. 权限表
CREATE TABLE IF NOT EXISTS permissions (
    permission_id INT PRIMARY KEY AUTO_INCREMENT,
    permission_name VARCHAR(100) NOT NULL,
    permission_key VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(200)
);

-- 4. 角色权限关联表
CREATE TABLE IF NOT EXISTS role_permissions (
    id INT PRIMARY KEY AUTO_INCREMENT,
    role_id INT NOT NULL,
    permission_id INT NOT NULL,
    UNIQUE (role_id, permission_id)
);

-- 5. 操作日志表
CREATE TABLE IF NOT EXISTS operation_logs (
    log_id VARCHAR(32) PRIMARY KEY,
    user_id INT,
    username VARCHAR(50),
    operation_type VARCHAR(50),
    operation_module VARCHAR(50),
    operation_desc VARCHAR(500),
    operation_params TEXT,
    operation_result TEXT,
    ip_address VARCHAR(50),
    operation_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status TINYINT
);

-- 外键约束在H2中自动处理

-- 插入初始数据
-- 插入默认角色
INSERT INTO roles (role_name, description) VALUES 
('ADMIN', '系统管理员'),
('USER', '普通用户'),
('OPERATOR', '操作员');

-- 插入默认权限
INSERT INTO permissions (permission_name, permission_key, description) VALUES 
('DPU管理', 'dpu:manage', 'DPU设备的增删改查权限'),
('LUN管理', 'lun:manage', 'LUN映射目标的增删改查权限'),
('节点管理', 'node:manage', '节点的增删改查权限'),
('用户管理', 'user:manage', '用户的增删改查权限'),
('日志查看', 'log:view', '查看操作日志权限'),
('日志删除', 'log:delete', '删除操作日志权限');

-- 为管理员角色分配所有权限
INSERT INTO role_permissions (role_id, permission_id) 
SELECT 1, permission_id FROM permissions;

-- 为普通用户分配基本权限
INSERT INTO role_permissions (role_id, permission_id) 
SELECT 2, permission_id FROM permissions WHERE permission_key IN ('dpu:manage', 'lun:manage', 'node:manage', 'log:view');

-- 为操作员分配操作权限
INSERT INTO role_permissions (role_id, permission_id) 
SELECT 3, permission_id FROM permissions WHERE permission_key IN ('dpu:manage', 'lun:manage', 'node:manage');

-- 插入默认管理员用户（密码：admin123，需要在应用中加密）
INSERT INTO users (username, password, email, role_id, status) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'admin@scaleflash.com', 1, 1);

-- 管理节点表
CREATE TABLE IF NOT EXISTS manage_nodes (
    node_id INT PRIMARY KEY AUTO_INCREMENT,
    node_name VARCHAR(100) NOT NULL,
    ip_address VARCHAR(50) NOT NULL,
    port INT DEFAULT 22,
    username VARCHAR(50),
    password VARCHAR(100),
    status TINYINT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (ip_address, port)
);

-- 存储节点表
CREATE TABLE IF NOT EXISTS storage_nodes (
    node_id INT PRIMARY KEY AUTO_INCREMENT,
    node_name VARCHAR(100) NOT NULL,
    ip_address VARCHAR(50) NOT NULL,
    port INT DEFAULT 22,
    username VARCHAR(50),
    password VARCHAR(100),
    storage_capacity BIGINT,
    used_capacity BIGINT DEFAULT 0,
    status TINYINT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (ip_address, port)
);

-- DPU节点表
CREATE TABLE IF NOT EXISTS dpu_nodes (
    node_id INT PRIMARY KEY AUTO_INCREMENT,
    node_name VARCHAR(100) NOT NULL,
    ip_address VARCHAR(50) NOT NULL,
    port INT DEFAULT 22,
    username VARCHAR(50),
    password VARCHAR(100),
    dpu_type VARCHAR(50),
    firmware_version VARCHAR(50),
    status TINYINT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (ip_address, port)
);