# 哈基咪大学宿舍管理系统前端

本目录是基于 pnpm 的 Vue 3 Monorepo，包含管理端、学生端和共享基础包。

## 环境

- Node.js 20 LTS（本项目验收使用 `v20.20.2`）
- pnpm `10.17.1`（由 Corepack 按 `packageManager` 字段固定）

## 启动

在当前 Windows 演示环境，优先从项目根目录执行 `.\scripts\dev.ps1 start`。`npm run dev:admin`、`npm run dev:student` 也会调用这个可重复执行的启动脚本；服务已运行时会复用端口，不再启动第二个 Vite 进程。

```bash
corepack enable
pnpm install
pnpm dev:admin
```

管理端访问地址：`http://localhost:5174/dashboard`

学生端通过 `pnpm dev:student` 启动，访问 `http://localhost:5173/home`。

## 已实现页面

- 管理端：水电运营、学生、宿管员、角色权限、楼栋、房间床位、住宿记录、申请审批、报修、访客、公告、费用、异常和审计日志。
- 学生端：服务首页、我的住宿、入住/调宿/退宿申请、报修、访客预约、公告、账单和个人资料。

## 数据说明

开发环境和生产环境默认连接后端 `/api/v1/*`。需要独立预览前端时，可显式设置 `VITE_ENABLE_MOCK=true` 启用集中式 fixture 数据。

## 质量门禁

```bash
pnpm lint
pnpm typecheck
pnpm test
pnpm build
```
