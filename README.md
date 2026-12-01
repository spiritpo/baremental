# bareMental 裸金属服务器管理平台

前后端分离的裸金属（Bare Metal）服务器管理平台：后端负责资源编排、DPU/存储/实例管理等业务逻辑，前端提供管理控制台界面。

## 技术栈

| 层 | 技术 |
| --- | --- |
| 后端 | Spring Boot 3.5.3、Java 17、MyBatis-Plus、Spring Data JPA、Spring Security + JWT、MySQL 8 |
| 前端 | Vue 3、Vue Router 4、Vuex 4、Element Plus、Axios、Vue CLI 4.5 |
| 数据库 | MySQL 8（`rack` 库） |

## 目录结构

```
.
├── bareMental/                     # 后端（Spring Boot 工程）
│   ├── src/main/java/com/example/baremental/
│   │   ├── Controller/             # REST 接口：认证、用户、存储集群/节点、卷、DPU、实例、镜像、IPMI、操作日志等
│   │   ├── Service/、Service/impl/ # 业务逻辑
│   │   ├── Entity/、Entity/dto/    # 实体与传输对象
│   │   ├── mapper/                 # MyBatis Mapper
│   │   ├── config/、filter/        # 安全、JWT 过滤器、Web 配置
│   │   ├── aspect/、annotation/    # 操作日志切面
│   │   └── Utils/、Executor/、Exception/、Properties/
│   └── src/main/resources/
│       ├── application.properties          # 主配置（敏感项使用环境变量占位）
│       ├── application-secret.properties.example  # 本地敏感配置模板
│       ├── mapper/                          # MyBatis XML
│       └── sql/                             # 建表与初始化脚本
├── web/                            # 前端（Vue 3 工程）
│   └── src/{api,views,router,store,components,utils}
├── rack.sql                        # 数据库导出（scaleflash_dpu 库）
└── scaleflash_dpu_secure.sql       # 建库建表脚本
```

## 主要功能

- 用户 / 角色 / 权限管理与 JWT 登录鉴权
- 存储集群、存储节点、卷（LUN）管理
- DPU 节点与 DPU 管理（含 IPMI 带外管理、IPMI 日志）
- 服务器（Manage Nodes）管理与 BMS 实例生命周期管理
- 镜像管理、主盘管理、文件上传/下载
- 操作日志审计

## 快速开始

### 1. 准备数据库

```bash
mysql -uroot -p < scaleflash_dpu_secure.sql   # 或导入 rack.sql
```

### 2. 启动后端

```bash
cd bareMental
# 复制敏感配置模板并填写真实密码/Token
cp src/main/resources/application-secret.properties.example src/main/resources/application-secret.properties
./mvnw spring-boot:run            # Windows 用 mvnw.cmd
```

默认端口 `8081`。数据库地址、SSH、存储管理 API、DPU API 等配置见 `application.properties`。

### 3. 启动前端

```bash
cd web
npm install
npm run serve
```

## 配置说明

`application.properties` 中的密码与 Token 均通过环境变量或本地文件注入，仓库内不保存明文：

| 配置项 | 占位符 |
| --- | --- |
| `ssh.password` | `SSH_PASSWORD` |
| `spring.datasource.password` | `DB_PASSWORD` |
| `jwt.secret` | `JWT_SECRET` |
| `storadm.api.access_token` | `STORADM_API_TOKEN` |
| `dpu.api.access_token` | `DPU_API_TOKEN` |
| 前端 `ACCESS-TOKEN` 请求头 | `VUE_APP_ACCESS_TOKEN`（`web/.env.local`） |

也可以把值写进 `bareMental/src/main/resources/application-secret.properties`（已被 `.gitignore` 忽略，不会提交）；前端同理，复制 `web/.env.example` 为 `web/.env.local` 后填写。

## 说明

- `rack.sql` / `scaleflash_dpu_secure.sql` 为数据库结构与示例数据导出，导入前请确认目标库名。
- `rack.sql` 已脱敏：用户账号与操作日志的数据行已移除（原文件含个人邮箱/手机号及明文口令），保留全部表结构与角色/权限种子数据。导入后请用 `bareMental/src/main/resources/sql/init_database.sql` 初始化 `admin` 账号（默认密码 `admin123`，上线前务必修改）。
- 本项目依赖内网环境（SSH 节点、sfadmctl、DPU 接口），本地仅前端页面可独立运行。
