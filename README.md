# 体检中心运动健康检测系统基础框架

本项目是“基于SpringBoot的体检中心运动健康检测系统设计与实现”的基础代码框架，覆盖任务书中的用户端、管理端、运动打卡、身体指标、趋势分析、异常提醒、运动计划和后台统计等核心模块。

## 技术栈

- 后端：Spring Boot 3、Spring Web、Spring Data JPA、MySQL、Validation
- 前端：Vue3、TypeScript、Vite、Vue Router、Pinia、Axios、ECharts
- 数据库：MySQL 8.x

## 目录结构

```text
health-detection-system/
  database/backend/ Spring Boot 后端服务
  frontend/      Vue3 前端应用
  database/      MySQL建表脚本与初始化数据
  docker-compose.yml
```

## 后端启动

本机需要先安装 JDK 17+ 和 Maven 3.9+。本项目当前环境未检测到 JDK/Maven 时，后端无法启动，前端会显示“后端服务未连接”且禁止提交登录。

```powershell
cd database/backend
mvn spring-boot:run
```

默认接口地址：`http://localhost:8081/api`

后端状态检查地址：`http://localhost:8081/api/system/status`

默认管理员账号：`admin / admin123456`

## 前端启动

```powershell
cd frontend
pnpm install
pnpm dev
```

如需修改开发机后端地址，可复制 `frontend/.env.example` 为 `frontend/.env.local` 后调整 `VITE_BACKEND_TARGET`。浏览器请求将由 Vite 代理到该地址；生产环境可设置 `VITE_API_BASE_URL` 为完整的 `/api` 地址。

默认前端地址：`http://localhost:5173`

## 登录与启动排查

登录页需要前端、后端和数据库同时运行。请按以下顺序启动：

```powershell
# 在项目根目录启动 MySQL
docker compose up -d mysql

# 新开终端启动后端
cd database/backend
mvn spring-boot:run

# 再新开终端启动前端
cd frontend
pnpm dev
```

后端首次连接数据库时会自动创建管理员账号：`admin / admin123456`。生产部署前请设置 `APP_ADMIN_PASSWORD` 环境变量修改初始密码（仅首次创建时生效）。后端重启后，旧令牌会失效，前端会自动回到登录页；请重新登录即可。若登录页显示"无法连接后端服务"，请先确认 `http://localhost:8081/api` 已可访问，以及 MySQL 已在 `3306` 端口运行。默认端口可通过后端的 `SERVER_PORT` 和前端的 `VITE_BACKEND_TARGET` 环境变量统一改写。

## 数据库启动

```powershell
docker compose up -d mysql
```

默认连接信息：

- 数据库：`health_detection`
- 用户名：`health_user`
- 密码：`health_pass`
- 端口：`3306`

前端登录页会访问 `/api/system/status` 同时验证后端和 MySQL 连接：显示“后端服务已连接”后才允许登录；若显示数据库不可用，请检查以下连接参数。

若使用已安装的 MySQL 服务和 MySQL Workbench，请先在 Workbench 中执行 `database/setup-mysql.sql`，再执行 `database/schema.sql` 与 `database/seed.sql`。后端数据库连接可通过下列环境变量覆盖，避免把本机账户写入代码：

```powershell
$env:DB_URL = 'jdbc:mysql://localhost:3306/health_detection?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false'
$env:DB_USERNAME = 'health_user'
$env:DB_PASSWORD = 'health_pass'
```

对应示例配置见 `database/backend/.env.example`。修改后重启后端，再打开 `http://localhost:8081/api/system/status`；返回 `status: UP` 与 `database: UP` 即表示连接已打通。

## 已完成的基础能力

- 用户注册、登录和内存Token鉴权
- 用户健康档案维护
- 每日运动数据打卡增删改查
- 身体指标录入和异常提醒生成
- 用户登录后可上传 CSV 体检数据，自动校验、计算 BMI 并生成异常提醒记录（告警按指标去重，支持标记已读）
- 运动计划创建、查看和执行反馈
- 管理端用户列表和统计汇总接口
- 前端基础布局、路由、登录页、仪表盘和模块页面
- MySQL建表脚本和基础种子数据

