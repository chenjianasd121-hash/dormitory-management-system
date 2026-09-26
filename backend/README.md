# 高校宿舍管理系统后端

Java 17 / Spring Boot 3 的模块化单体后端，根 API 为 `/api/v1`，默认端口为 `8080`。系统使用 MySQL 8、Flyway、MyBatis-Plus、Spring Security 和本地受控文件存储；不会自动建表，也不使用 H2、Redis 或微服务组件。

## 已实现范围

- `auth`：密码登录、15 分钟 JWT、只存 SHA-256 摘要的刷新令牌、轮换/令牌族/重放检测、退出撤销、首次登录改密、登录失败限流与可信 Origin 校验。
- `user`：学生、宿管员、角色、权限、宿管员楼栋授权，以及学生本人/宿管员授权楼栋/管理员三类数据范围。
- `dorm`、`accommodation`：楼栋、房间、床位、入住/调宿/退宿申请、床位行锁和有效住宿唯一约束。
- `repair`、`visitor`、`announcement`、`fee`：领域状态机和专用动作 DTO；费用还包含水电抄表、用量与告警。
- `dashboard`、`audit`、`file`：数据库聚合看板、关键操作审计和经过文件头/MIME/大小/权限/路径逃逸检查的本地附件存储。

所有接口返回统一的 `ApiResponse` / `PageResponse`，提供 traceId。VO 中 ID 为字符串、金额为两位小数字符串、时间为带 `+08:00` 的 ISO 8601，分页页码从 1 起且大小仅限 `10/20/50/100`。

## 配置

复制 [`.env.example`](.env.example) 的键名到本地环境变量或受保护的运行配置，绝不提交真实密码、JWT 密钥或令牌。

| 变量 | 必需 | 说明 |
| --- | --- | --- |
| `DMS_DB_URL` | 是 | 本地 MySQL 8 JDBC URL；数据库本身需预先创建为空库 |
| `DMS_DB_USERNAME` / `DMS_DB_PASSWORD` | 是 | MySQL 账号 |
| `DMS_JWT_SECRET` | 是 | 至少 32 字符的高熵随机密钥；缺失会快速失败 |
| `DMS_FILE_STORAGE_PATH` | 是 | 可写且不被 Web 服务器直接暴露的本地目录 |
| `DMS_TEST_DB_URL` / `DMS_TEST_DB_USERNAME` / `DMS_TEST_DB_PASSWORD` | MySQL 集成测试 | 独立的空测试库 |
| `DMS_DEMO_DATA_ENABLED` | 可选 | 设为 `true` 时仅在 `dev` Profile 初始化答辩数据 |
| `DMS_DEMO_ADMIN_PASSWORD` / `DMS_DEMO_MANAGER_PASSWORD` / `DMS_DEMO_STUDENT_PASSWORD` | 演示数据时必需 | 运行时读取；不写入源码、SQL 或本文档 |

生产基础迁移不会创建演示账号。启用开发演示数据时，初始化器会创建账号 `admin`、`manager001`、`2023010826`，其密码分别来自上述环境变量。

## 启动

当前 Windows 演示环境请优先在项目根目录执行 `.\scripts\dev.ps1 start`，脚本会检查后端和前端是否已经运行，避免重复占用 8080、5173、5174。以下命令适用于单独手动启动后端的环境。

在已配置环境变量、已创建 MySQL 数据库后运行：

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Flyway 会依次执行：

- `V1__init_schema.sql`：核心表、外键、索引、唯一约束与表/列注释，含 `utility_reading`、`utility_alert`。
- `V2__init_roles_permissions.sql`：基础角色、权限和必要字典。

访问地址：

- API：`http://localhost:8080/api/v1`
- Swagger UI：`http://localhost:8080/swagger-ui/index.html`
- OpenAPI：`http://localhost:8080/v3/api-docs`

前端从 [`.env.example`](../frontend/.env.example) 复制开发配置后，在仓库根目录分别运行：

```powershell
pnpm --dir frontend dev:student
pnpm --dir frontend dev:admin
```

学生端为 `http://localhost:5173`，管理端为 `http://localhost:5174`。默认 Mock 关闭；只有显式设置 `VITE_ENABLE_MOCK=true` 才会启用 fixture。

## 契约生成与检查

后端 OpenAPI 是唯一 DTO 契约来源。后端启动后执行：

```powershell
pnpm --dir frontend generate:api
```

它会更新 `frontend/packages/shared/src/api/generated/schema.d.ts`，不应手写该文件。完整检查命令为：

```powershell
Push-Location backend
.\mvnw.cmd clean verify
Pop-Location
pnpm --dir frontend lint
pnpm --dir frontend typecheck
pnpm --dir frontend test
pnpm --dir frontend build
```

`MySqlMigrationIT` 仅在三个 `DMS_TEST_DB_*` 变量齐全时执行；否则会以 JUnit assumption 跳过，绝不会使用 H2 代替 MySQL。若 Windows 将项目放在含中文字符的绝对路径且 Maven 测试编译无法识别主类路径，可使用临时映射驱动器运行同一命令：`subst X: "<工作区绝对路径>"`，在 `X:\backend` 运行检查，随后执行 `subst X: /D`。

## 依赖说明

登录限流使用 Caffeine 的有界本地缓存，避免无限增长；Caffeine 采用 Apache License 2.0。其余认证、事务、CORS 和文件保护均使用 Spring 框架能力实现。
