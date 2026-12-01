# ScaleFlash DPU 系统 MySQL 数据库配置说明

## 数据库配置步骤

### 1. 安装 MySQL 数据库

确保您的系统已安装 MySQL 8.0 或更高版本。

### 2. 创建数据库和用户

```sql
-- 登录 MySQL 管理员账户
mysql -u root -p

-- 创建数据库
CREATE DATABASE scaleflash_dpu CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 创建专用用户（推荐）
CREATE USER 'scaleflash_user'@'localhost' IDENTIFIED BY 'your_secure_password';

-- 授权
GRANT ALL PRIVILEGES ON scaleflash_dpu.* TO 'scaleflash_user'@'localhost';
FLUSH PRIVILEGES;
```

### 3. 执行数据库初始化脚本

```bash
# 方法1：使用 MySQL 命令行
mysql -u scaleflash_user -p scaleflash_dpu < src/main/resources/sql/mysql_init_database.sql

# 方法2：在 MySQL 客户端中执行
mysql -u scaleflash_user -p
USE scaleflash_dpu;
source /path/to/your/project/src/main/resources/sql/mysql_init_database.sql;
```

### 4. 配置应用程序连接

修改 `src/main/resources/application.properties` 文件中的数据库连接配置：

```properties
# MySQL数据库配置
spring.datasource.url=jdbc:mysql://localhost:3306/scaleflash_dpu?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
spring.datasource.username=scaleflash_user
spring.datasource.password=your_secure_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

**重要提示：**
- 请将 `your_secure_password` 替换为您设置的实际密码
- 如果 MySQL 服务器不在本地，请修改 `localhost` 为实际的服务器地址
- 如果使用不同的端口，请修改 `3306` 为实际端口号

### 5. 验证配置

启动应用程序后，检查以下内容：

1. **应用程序启动日志**：确认数据库连接成功
2. **默认管理员账户**：
   - 用户名：`admin`
   - 密码：`admin123`
3. **数据库表**：确认所有表都已创建成功

## 数据库表结构说明

### 用户管理相关表
- `users` - 用户表
- `roles` - 角色表
- `permissions` - 权限表
- `role_permissions` - 角色权限关联表

### 节点管理相关表
- `manage_nodes` - 管理节点表
- `storage_nodes` - 存储节点表
- `dpu_nodes` - DPU节点表

### 系统功能表
- `operation_logs` - 操作日志表

## 默认数据说明

### 默认角色
- `ADMIN` - 系统管理员（拥有所有权限）
- `USER` - 普通用户（拥有基本操作权限）
- `VIEWER` - 只读用户（仅能查看数据）

### 默认权限
- 系统管理、用户管理、节点管理
- DPU管理、LUN管理
- 日志查看、日志管理、数据查看

### 默认管理员用户
- 用户名：`admin`
- 密码：`admin123`（首次登录后请及时修改）
- 角色：系统管理员
- 邮箱：`admin@scaleflash.com`

## 安全建议

1. **修改默认密码**：首次登录后立即修改管理员密码
2. **数据库用户权限**：为应用程序创建专用的数据库用户，避免使用 root 账户
3. **网络安全**：如果数据库服务器在远程，请确保网络连接安全
4. **定期备份**：建立定期数据库备份机制
5. **监控日志**：定期检查操作日志，监控系统使用情况

## 故障排除

### 常见问题

1. **连接被拒绝**
   - 检查 MySQL 服务是否启动
   - 确认端口号和主机地址正确
   - 检查防火墙设置

2. **认证失败**
   - 确认用户名和密码正确
   - 检查用户权限设置

3. **字符编码问题**
   - 确保数据库和表使用 utf8mb4 字符集
   - 检查连接字符串中的编码设置

4. **时区问题**
   - 确认 `serverTimezone` 参数设置正确
   - 检查系统时区设置

### 日志查看

应用程序启动时会显示详细的数据库连接日志，如遇问题请查看控制台输出。

---

**注意**：本文档基于 MySQL 8.0+ 版本编写，如使用其他版本可能需要调整部分配置。