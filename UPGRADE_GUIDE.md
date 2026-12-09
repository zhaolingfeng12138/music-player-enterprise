# 音乐播放器系统 — 企业级升级指南 (v2.0)

## 1. 升级前后核心对比
- **三端打通**：原 `PlayMangeH5` 硬编码指向第三方网易云 Node 服务 (`47.98.43.231:3000`)，现已提供完整 `/api/app/**` C端接口与新版 `request.js`（携带 `Authorization: Bearer <token>`），实现 H5 端、管理端与 Spring Boot 后端统一闭环。
- **安全加固**：
  - 彻底修复 `UsersMapper.xml` / `MusicsMapper.xml` 中的 `${name}` SQL 注入，全部改为 `#{}` 预编译参数。
  - 引入 Spring Security + JWT 无状态鉴权 + `BCryptPasswordEncoder` 密文存储，响应 VO 严格脱敏。
  - 按角色隔离 `/api/admin/**`（`ADMIN`/`SUPER_ADMIN`）与 `/api/app/**`（`USER`）及 `/api/auth/**` 公开接口；CORS 改为配置化白名单。
  - 移除 `D:\xampp2024\...` 硬编码上传路径，抽象 `StorageService` 并增加格式白名单与路径穿越校验。
- **数据模型重构**：`sql/playmanage_v2_enterprise.sql` 采用 `utf8mb4`，消除逗号拼接字符串，引入 `biz_playlist_music`、`biz_user_favorite`、`biz_play_history` 等标准关联表与逻辑删除/审计字段。
- **工程化与运维**：新增 `@RestControllerAdvice` 全局异常处理、`PageHelper` 分页、Redis 热门榜缓存、OpenAPI 3 文档 (`/swagger-ui/index.html`)、`Dockerfile` 与 `docker-compose.yml`。

## 2. 快速启动

### 方式一：Docker Compose 一键启动（推荐）
```bash
docker compose up -d --build
```
- 后端服务：`http://127.0.0.1:8080`
- Swagger 接口文档：`http://127.0.0.1:8080/swagger-ui/index.html`
- 健康检查：`http://127.0.0.1:8080/actuator/health`

### 方式二：本地开发启动
1. 导入 `sql/playmanage_v2_enterprise.sql` 到本地 MySQL 8.0。
2. 启动本地 Redis（默认 `127.0.0.1:6379`）。
3. 配置环境变量或修改 `application-dev.yml` 中的数据库连接信息，运行 `PlayManageServerApplication`。
4. 默认管理员测试账号：`admin` / `Admin@123456`（请上线前务必修改）。
