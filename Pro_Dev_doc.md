原项目：music-player-src-First.ZIP

## 一、原项目核心问题诊断

通过对 `PlayManageServer`（Spring Boot 2.7.12 + MyBatis）、`PlayMangeHome`（H-ui.admin + jQuery 1.9.1）、`PlayMangeH5/PlayMusic`（uni-app Vue 2）及 `playmanage .sql` 的源码审计，发现以下关键缺陷：

1. **三端架构割裂（前后端未真正打通）**

   - `PlayManageServer` 目前仅服务于 `PlayMangeHome` 后台管理页面；而 C 端播放器 `PlayMangeH5/PlayMusic/utils/request.js` 硬编码指向第三方网易云 Node 接口（`[http://47.98.43.231:3000](http://47.98.43.231:3000)`），调用 `/banner`、`/personalized` 等外部路径，未与自研后端形成闭环。

2. **高危安全漏洞**

   - **SQL 注入**：`UsersMapper.xml`（第 44 行）与 `MusicsMapper.xml`（第 31 行）使用 `${name}` 进行模糊查询拼接（`like '%${name}%'`），存在直接拖库风险。
   - **明文密码与信息泄露**：`admins`、`users` 表直接存储明文密码（如 `123456`），且 `AdminsController.loginAdmins`、`UsersController.loginUsers` 直接将含密码字段的完整实体返回给前端。
   - **无鉴权与越权访问**：全量接口（含 `deleteAdmins`、`deleteUsers`、`insertMusics`）均无 Token 校验与角色隔离，且所有 Controller 使用 `@CrossOrigin(origins = "*")` 放开全部来源。
   - **文件上传隐患**：`MusicsController` 将上传路径硬编码为本地 Windows 路径（`D:\xampp2024\htdocs\dashboard\project\tmp\`），缺少文件后缀/类型白名单及路径校验，空文件时错误返回 `ResultJson.success("Fail!")`。

3. **数据库反范式与工程规范缺失**

   - `albums.inmusic`、`songers.inmusic`、`users.playlist` 使用逗号分隔字符串存关联关系，无法建外键与高效索引；`musics.pic` 仅 `varchar(20)`，且缺少 `utf8mb4`、审计时间与逻辑删除字段。

   - `ResultJson` 混杂冗余字段（`data1`~`data4` 及无关的 `name`/`text1` 等），缺少 `@RestControllerAdvice` 全局异常处理、参数校验（`@Valid`）、分页查询与容器化部署配置。

     

     已完成原项目全量源码分析，并将核心架构升级为企业实战级版本，可直接下载下方压缩包查看与部署：

     升级版本：music-player-enterprise-middle.ZIP

     

## 二、企业级升级内容（已打包交付）

压缩包内包含重构后的后端核心代码、规范化数据库脚本、容器编排文件及 H5 端适配层，主要升级如下：

| **升级维度**       | **改造前**                                | **企业级升级方案（交付物）**                                 |
| ------------------ | ----------------------------------------- | ------------------------------------------------------------ |
| **安全与鉴权**     | 无登录拦截、明文密码、`@CrossOrigin("*")` | `Spring Security + JWT` 无状态认证、`BCrypt` 加密存储、`LoginResponse` 脱敏、基于角色的路由隔离（`/api/admin/**` 与 `/api/app/**`）及 CORS 白名单 |
| **数据访问与分页** | `${name}` 拼接 SQL、全表 `select *`       | 全部改用 `#{}` 预编译参数彻底防注入；引入 `PageHelper` 统一分页封装 `PageResult<T>`；`BizMusicMapper.xml` 联表查询歌手与专辑 |
| **数据库重构**     | 逗号拼接关联、无审计字段、`utf8`          | `sql/playmanage_v2_enterprise.sql`（MySQL 8.0 `utf8mb4`），拆分 `biz_playlist_music`、`biz_user_favorite`、`biz_play_history` 标准关联表，增加唯一索引与 `is_deleted` |
| **存储与异常治理** | 硬编码本地路径、接口堆砌 `ResultJson`     | 抽象 `StorageService` 接口与 `LocalStorageServiceImpl`（可配置路径 + 后缀白名单 + 路径穿越防护）；新增 `Result<T>`、`BusinessException` 与 `GlobalExceptionHandler` |
| **三端打通与性能** | H5 端调第三方 `3000` 端口                 | 新增 `AppMusicController`（公开曲库、Redis 缓存热歌榜、播放上报与历史记录）并升级 `PlayMangeH5/PlayMusic/utils/request.js` 支持 `Bearer Token` |
| **工程化与部署**   | 无容器配置、无接口文档                    | 新增多阶段 `Dockerfile`、`docker-compose.yml`（MySQL 8 + Redis 7 + Spring Boot）、`springdoc-openapi-ui` 文档及 `UPGRADE_GUIDE.md` |

## 三、后续落地建议

1. **导入并编译运行**：按包内 `UPGRADE_GUIDE.md` 执行 `docker compose up -d --build` 一键拉起 MySQL、Redis 与后端服务，访问 `[http://127.0.0.1:8080/swagger-ui/index.html](http://127.0.0.1:8080/swagger-ui/index.html)` 即可在线调试全套接口。
2. **继续完善其余模块**：本次已完整示范并重构了**认证中心、曲库管理、C 端播放与文件上传**核心链路；你可以按 `AdminMusicController` / `BizMusicMapper` 的规范，继续补齐歌手、专辑、歌单与后台管理端（`PlayMangeHome` 或迁移为 Vue 3 + Element Plus）页面对接。需要我继续把**后台管理端迁移到 Vue 3** 或**补全歌手/专辑/歌单全套 CRUD 接口**。



已为你补全后台全套 CRUD 接口，并新增了基于 **Vue 3 + Vite + Element Plus** 的现代化运营管理后台，完整源码已重新打包：

最终项目：music-player-enterprise.ZIP



本次新增内容包括：

- **后端全套业务闭环**：新增 `AdminCatalogController`（歌手/专辑分页 CRUD）与 `AppPlaylistController`（个人歌单管理、歌单加歌/删歌、歌曲收藏与最近播放历史），配套预编译 XML 映射与 `@Valid` 参数校验。
- **全新 Vue 3 管理后台（`PlayManageAdmin/`）**：替代原 jQuery + H-ui.admin 静态页面，提供 Vite 代理配置、Axios JWT 请求拦截器、管理员登录页（`Login.vue`）及曲库分页管理页（`MusicManage.vue`）。

解压后可在 `PlayManageAdmin/` 目录执行 `npm install && npm run dev` 启动管理端（默认端口 `8081`），配合根目录 `docker compose up -d --build` 即可前后端联调。



标准项目开发文档

PROJECT_DEVELOPMENT_DOC.md

# 企业级音乐平台项目开发文档（v2.0）

## 1. 项目概述

本项目由原教学级音乐播放器项目（`PlayManageServer` + `PlayMangeHome` + `PlayMangeH5`）重构升级而来，旨在打造一套前后端彻底打通、安全合规、可容器化部署的企业级全栈音乐平台。

### 1.1 系统定位与三端架构

| 端/模块                                    | 技术栈                                                       | 核心职责                                                     | 运行端口          |
| :----------------------------------------- | :----------------------------------------------------------- | :----------------------------------------------------------- | :---------------- |
| **后端服务 (`PlayManageServer`)**          | Java 17 / Spring Boot 2.7.18 / MyBatis / Spring Security / JWT / Redis / MySQL 8.0 | 统一认证鉴权、曲库/歌手/专辑管理、C端播放与歌单接口、媒体文件存储、热榜缓存 | `8080`            |
| **运营管理后台 (`PlayManageAdmin`)**       | Vue 3 / Vite 5 / Element Plus / Axios / Vue Router           | 替代原 jQuery + H-ui.admin 页面，提供管理员登录、曲库分页检索、新增/编辑/逻辑删除 | `8081`            |
| **移动端播放器 (`PlayMangeH5/PlayMusic`)** | uni-app (Vue 2)                                              | 面向 C 端用户的歌曲浏览、搜索、热歌榜、歌词同步播放、个人歌单与收藏（通过新版 `request.js` 对接自研后端） | H5 / 小程序 / App |

### 1.2 核心架构升级要点

1. **三端闭环**：将原 H5 端硬编码的第三方 Node 服务地址替换为自研 Spring Boot `/api/app/**` 接口体系，统一基于 `Authorization: Bearer <token>` 进行身份认证。
2. **安全体系加固**：引入 Spring Security 无状态 JWT 鉴权、`BCryptPasswordEncoder` 密码哈希、`LoginResponse` 视图脱敏、全量预编译 SQL（消除 `${}` 注入）与文件上传白名单校验。
3. **数据模型规范化**：采用 `utf8mb4` 编码，消除逗号拼接反范式，拆分多对多关联表并增加逻辑删除（`is_deleted`）与审计时间字段。

---

## 2. 技术栈与开发环境

### 2.1 后端技术栈

| 组件                 | 版本 / 选型   | 用途说明                                       |
| :------------------- | :------------ | :--------------------------------------------- |
| JDK                  | 17 (LTS)      | 基础运行时环境                                 |
| Spring Boot          | 2.7.18        | 核心 Web、Security、Redis、Actuator 框架       |
| MyBatis + PageHelper | 2.3.2 / 1.4.7 | 持久层 SQL 映射与物理分页                      |
| MySQL                | 8.0           | 主业务关系型数据库（`utf8mb4_unicode_ci`）     |
| Redis                | 7-alpine      | 热门歌曲榜单缓存（TTL 5 分钟，带 DB 降级容错） |
| JJWT                 | 0.11.5        | HS256 无状态 JWT 令牌签发与解析                |
| SpringDoc OpenAPI    | 1.7.0         | 自动生成 Swagger UI 在线接口文档               |

### 2.2 前端管理端技术栈

| 组件               | 版本           | 用途说明                                  |
| :----------------- | :------------- | :---------------------------------------- |
| Vue / Vite         | 3.4.21 / 5.2.8 | 前端核心框架与开发构建工具                |
| Element Plus       | 2.7.2          | 企业级 UI 组件库                          |
| Axios / Vue Router | 1.6.8 / 4.3.0  | HTTP 请求拦截（自动注入 Token）与路由守卫 |

---

## 3. 工程目录结构

```text
music-player-enterprise/
├── docker-compose.yml                  # MySQL + Redis + 后端服务一键编排
├── UPGRADE_GUIDE.md                    # 升级对比与快速启动指南
├── sql/
│   └── playmanage_v2_enterprise.sql    # 企业级建表脚本与种子数据
├── PlayManageServer/                   # Spring Boot 后端工程
│   ├── Dockerfile                      # 多阶段构建镜像（非 root 运行）
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/leth/playmanageserver/
│       │   ├── PlayManageServerApplication.java
│       │   ├── common/                 # Result<T>、ResultCode、PageResult<T>
│       │   ├── config/                 # SecurityConfig、WebMvcConfig
│       │   ├── controller/             # AuthController、Admin*Controller、App*Controller
│       │   ├── dto/                    # 请求参数校验对象 (@Valid)
│       │   ├── entity/                 # 数据库表映射实体
│       │   ├── exception/              # BusinessException、GlobalExceptionHandler
│       │   ├── mapper/                 # MyBatis DAO 接口
│       │   ├── security/               # JwtTokenProvider、JwtAuthenticationFilter
│       │   ├── service/                # 业务接口与实现（含 Redis 缓存与 StorageService）
│       │   └── vo/                     # 脱敏与联表视图对象
│       └── resources/
│           ├── application.yml         # 通用配置与环境变量占位符
│           ├── application-dev.yml     # 本地开发数据源与 Redis 配置
│           └── mapper/*.xml            # 预编译 SQL 映射文件
├── PlayManageAdmin/                    # Vue 3 运营管理后台
│   ├── package.json
│   ├── vite.config.js                  # /api 与 /media 本地开发反向代理
│   └── src/
│       ├── router/index.js
│       ├── utils/request.js
│       └── views/                      # Login.vue、MusicManage.vue
└── PlayMangeH5/PlayMusic/              # uni-app 移动端（已更新 utils/request.js）
```

---

## 4. 数据库设计规范

数据库名称：`playmanage_enterprise`，统一字符集 `utf8mb4`，排序规则 `utf8mb4_unicode_ci`。所有核心业务表均包含 `created_at`、`updated_at` 审计字段及 `is_deleted`（`0`-正常，`1`-已删除）逻辑删除标识。

### 4.1 核心数据表清单

| 表名                 | 说明                  | 关键索引 / 约束                                              |
| :------------------- | :-------------------- | :----------------------------------------------------------- |
| `sys_admin`          | 系统管理员表          | `PRIMARY KEY (id)`，`UNIQUE KEY uk_admin_account (account)`；`password` 为 BCrypt 密文 |
| `sys_user`           | C 端用户表            | `PRIMARY KEY (id)`，`UNIQUE KEY uk_user_account (account)`，`UNIQUE KEY uk_user_phone (phone)` |
| `biz_singer`         | 歌手档案表            | `PRIMARY KEY (id)`，`KEY idx_singer_name (name)`             |
| `biz_album`          | 专辑表                | `PRIMARY KEY (id)`，`KEY idx_album_singer (singer_id)`，`KEY idx_album_name (name)` |
| `biz_music`          | 音乐曲库表            | `PRIMARY KEY (id)`，`KEY idx_music_singer (singer_id)`，`KEY idx_music_play_count (play_count DESC)` |
| `biz_playlist`       | 用户自建歌单表        | `PRIMARY KEY (id)`，`KEY idx_playlist_user (user_id)`        |
| `biz_playlist_music` | 歌单-歌曲多对多关联表 | `UNIQUE KEY uk_playlist_music (playlist_id, music_id)`       |
| `biz_user_favorite`  | 用户收藏歌曲表        | `UNIQUE KEY uk_user_fav (user_id, music_id)`                 |
| `biz_play_history`   | 用户播放历史流水表    | `KEY idx_history_user_time (user_id, played_at DESC)`        |

---

## 5. 安全与认证设计

### 5.1 认证流程与 RBAC 权限矩阵

1. 用户或管理员通过 `/api/auth/**` 提交账号密码，后端使用 `BCryptPasswordEncoder.matches()` 校验密文。
2. 校验通过后，由 `JwtTokenProvider` 签发包含 `sub`（用户 ID）、`account`、`role` 的 HS256 JWT（默认有效期 `86400` 秒）。
3. 前端在后续请求头中携带 `Authorization: Bearer <token>`，由 `JwtAuthenticationFilter` 解析并注入 `SecurityContextHolder`。

| 路由前缀                            | 访问权限要求                                | 说明                                   |
| :---------------------------------- | :------------------------------------------ | :------------------------------------- |
| `/api/auth/**`                      | 公开（`permitAll`）                         | 管理员登录、C 端用户登录与注册         |
| `/api/app/public/**`                | 公开（`permitAll`）                         | 公开曲库搜索、热门榜单、歌曲详情与歌词 |
| `/media/**`                         | 公开（`permitAll`）                         | 静态音频、封面图片与歌词文件访问       |
| `/swagger-ui/**`, `/v3/api-docs/**` | 公开（`permitAll`）                         | OpenAPI 3 在线文档                     |
| `/actuator/health`                  | 公开（`permitAll`）                         | 容器健康检查探针                       |
| `/api/app/**`                       | 已认证用户（`authenticated`）               | 播放上报、个人歌单、收藏、最近播放     |
| `/api/admin/**`                     | 管理员（`ROLE_ADMIN` / `ROLE_SUPER_ADMIN`） | 曲库、歌手、专辑管理及媒体文件上传     |

### 5.2 文件上传安全策略

`LocalStorageServiceImpl` 彻底移除了硬编码路径，通过 `app.storage.local-path` 注入存储根目录，并强制执行以下校验：

- **扩展名白名单**：图片仅允许 `.jpg/.jpeg/.png/.webp`；音频仅允许 `.mp3/.flac/.wav/.aac/.m4a`；歌词仅允许 `.lrc/.txt`。
- **路径穿越防护**：使用 UUID 重命名文件，并通过 `target.normalize().startsWith(dirPath)` 校验目标路径合法性。

---

## 6. 核心接口规范

### 6.1 统一响应格式与状态码

所有接口均返回 `Result<T>` 统一结构：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": 1733660000000
}
```

| 状态码 (`code`) | 枚举名                   | 语义说明                                    |
| :-------------- | :----------------------- | :------------------------------------------ |
| `200`           | `SUCCESS`                | 请求处理成功                                |
| `400`           | `BAD_REQUEST`            | 请求参数校验失败（`@Valid` 触发）或文件为空 |
| `401`           | `UNAUTHORIZED`           | 未登录、账号密码错误或 JWT 已失效           |
| `403`           | `FORBIDDEN`              | 账号被禁用或当前角色无权限访问              |
| `404`           | `NOT_FOUND`              | 目标歌曲、歌手或专辑不存在                  |
| `409`           | `CONFLICT`               | 注册账号已存在或唯一约束冲突                |
| `415`           | `UNSUPPORTED_MEDIA_TYPE` | 上传文件格式不在白名单内                    |
| `500`           | `INTERNAL_ERROR`         | 未捕获的服务器内部异常                      |

### 6.2 核心 API 端点一览

| 模块     | HTTP 方法             | 路径                                             | 权限     | 功能描述                             |
| :------- | :-------------------- | :----------------------------------------------- | :------- | :----------------------------------- |
| 认证中心 | `POST`                | `/api/auth/admin/login`                          | 公开     | 管理员登录，返回 JWT                 |
| 认证中心 | `POST`                | `/api/auth/user/login`                           | 公开     | C 端用户登录，返回 JWT               |
| 认证中心 | `POST`                | `/api/auth/user/register`                        | 公开     | C 端用户注册（BCrypt 加密）          |
| 后台曲库 | `GET`                 | `/api/admin/musics`                              | 管理员   | 分页与关键字模糊搜索曲库             |
| 后台曲库 | `POST`                | `/api/admin/musics`                              | 管理员   | 新增歌曲（自动清理热榜缓存）         |
| 后台曲库 | `PUT`                 | `/api/admin/musics/{id}`                         | 管理员   | 更新歌曲信息                         |
| 后台曲库 | `DELETE`              | `/api/admin/musics/{id}`                         | 管理员   | 逻辑删除歌曲                         |
| 媒体上传 | `POST`                | `/api/admin/upload/{image\|audio\|lyric}`        | 管理员   | 上传封面、音频或歌词文件             |
| 歌手专辑 | `GET/POST/PUT/DELETE` | `/api/admin/singers`、`/api/admin/albums`        | 管理员   | 歌手与专辑分页及增删改               |
| C 端播放 | `GET`                 | `/api/app/public/musics`                         | 公开     | C 端公开曲库分页检索                 |
| C 端播放 | `GET`                 | `/api/app/public/hot`                            | 公开     | 热门歌曲榜（优先读取 Redis 缓存）    |
| C 端播放 | `GET`                 | `/api/app/public/musics/{id}`                    | 公开     | 歌曲详情与歌词                       |
| C 端播放 | `POST`                | `/api/app/musics/{id}/play`                      | 登录用户 | 播放量 +1 并记录播放历史（事务保证） |
| 歌单收藏 | `GET/POST`            | `/api/app/playlists`                             | 登录用户 | 查询我的歌单 / 创建歌单              |
| 歌单收藏 | `POST/DELETE`         | `/api/app/playlists/{pid}/musics/{mid}`          | 登录用户 | 向个人歌单添加或移除歌曲             |
| 歌单收藏 | `GET/POST/DELETE`     | `/api/app/favorites`、`/api/app/favorites/{mid}` | 登录用户 | 收藏列表与收藏/取消收藏              |
| 播放历史 | `GET`                 | `/api/app/history`                               | 登录用户 | 查询个人最近播放列表                 |

---

## 7. 部署与运维指南

### 7.1 环境变量清单

生产环境部署前，建议通过环境变量或 `.env` 文件覆盖以下敏感配置：

| 变量名                            | 默认值（仅限开发）                             | 说明                                             |
| :-------------------------------- | :--------------------------------------------- | :----------------------------------------------- |
| `SPRING_PROFILES_ACTIVE`          | `dev`                                          | 运行环境配置（生产请设为 `prod`）                |
| `DB_HOST` / `DB_PORT` / `DB_NAME` | `127.0.0.1` / `3306` / `playmanage_enterprise` | MySQL 连接地址与库名                             |
| `DB_USERNAME` / `DB_PASSWORD`     | `root` / 空                                    | 数据库账号与密码                                 |
| `REDIS_HOST` / `REDIS_PORT`       | `127.0.0.1` / `6379`                           | Redis 服务地址                                   |
| `JWT_SECRET`                      | 开发占位密钥                                   | 生产环境必须替换为不少于 32 字符的随机高强度密钥 |
| `CORS_ALLOWED_ORIGINS`            | `http://localhost:8081,...`                    | 允许跨域的前端域名白名单（逗号分隔）             |
| `STORAGE_LOCAL_PATH`              | `./uploads`                                    | 媒体文件持久化存储目录                           |

### 7.2 Docker Compose 一键部署

```bash
# 1. 在项目根目录构建并启动 MySQL、Redis 与 Spring Boot 后端
docker compose up -d --build

# 2. 查看服务健康状态
docker compose ps
curl http://127.0.0.1:8080/actuator/health
```

### 7.3 前端管理端本地联调

```bash
cd PlayManageAdmin
npm install
npm run dev
```

启动后访问 `http://127.0.0.1:8081`，使用默认管理员账号 `admin` / `Admin@123456` 登录（生产环境上线前请务必修改默认密码）。



文档严格基于升级后的代码结构编写，涵盖三端架构、技术栈选型、目录规范、数据库表设计、JWT 与 RBAC 安全策略、核心 API 端点规范及 Docker 容器化部署指南。