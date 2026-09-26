# 高校宿舍管理系统：本机启动

在项目根目录运行：

```powershell
.\scripts\dev.ps1 start
```

启动脚本会依次检查并启动项目数据库（3307）、Spring Boot 后端（8080）、学生端（5173）和管理端（5174）。重复执行 `start` 会复用已运行的本项目服务；如果端口属于其他程序，会显示占用进程，不会擅自结束它。VS Code 自动识别的 `npm run dev:student`、`npm run dev:admin` 以及两个应用目录中的 `npm run dev` 也会调用同一脚本。不要再同时手动运行 `mvnw spring-boot:run` 或 `dev:raw`。

在 VS Code 中也可按 `Ctrl+Shift+B` 运行默认任务“启动整个项目”；通过“终端 → 运行任务”还能选择查看状态、重启或停止。任务配置位于 `.vscode/tasks.json`。

```powershell
.\scripts\dev.ps1 status   # 查看端口与进程
.\scripts\dev.ps1 stop     # 停止确认属于本项目的服务
.\scripts\dev.ps1 restart  # 停止后重新启动
```

- 学生端：<http://localhost:5173/>
- 管理端：<http://localhost:5174/>
- 后端接口：<http://localhost:8080/v3/api-docs>

脚本使用本机已安装的 Java 17、Node.js 20、MySQL，以及项目已有的 `.runtime/local-secrets.json`、后端 jar 和前端依赖。若缺少这些文件，脚本会提示需要补齐的步骤。运行日志保存在 `.runtime`；其中的密钥文件和运行日志均不会提交到仓库。

当前演示库是 MySQL 9.4 的独立实例，位于 `.runtime/mysql-data-local`。脚本使用 `+08:00` 连接时区，避免本机 MySQL 未加载时区表时出现启动失败。对于脚本启动的数据库，`stop` 会尝试正常关闭；对于先前通过其他方式启动且没有管理接口的数据库，`stop` 会保留数据库进程，下一次 `start` 会识别并复用它。
