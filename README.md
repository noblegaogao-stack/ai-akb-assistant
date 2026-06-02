# AI智能知识库与工作助手

## 项目简介

AI智能知识库与工作助手面向企业内部知识管理与办公场景，提供“知识入库 → RAG 检索问答 → 任务与写作辅助 → 统计与审计”的一体化能力。

技术栈选择以可私有化部署、可扩展、可审计为核心：

- 后端：Java 21、Spring Boot 3、Spring Security、JWT、MyBatis-Plus、MySQL、Redis
- AI服务：Python、FastAPI、LangChain、OpenAI API 兼容接口、Chroma（向量数据库）
- 基础设施：RabbitMQ（异步任务）、MinIO（对象存储）、Nginx（反向代理）
- 前端：Bootstrap 5、HTML5、CSS3、JavaScript（ES6）

## 目录结构

- backend：Java 21 / Spring Boot 3 单体后端（模块化拆分）
- ai-service：Python FastAPI + LangChain（RAG、流式输出、向量化）
- web：Bootstrap 5 静态站点
- deploy：Docker Compose + Nginx
- infra：MySQL/Redis/RabbitMQ/MinIO/Chroma 配置与初始化脚本

## 已实现功能（当前进度）

后端（可编译打包）：

- 统一响应与异常处理：标准化 `success/code/message/data`
- Swagger/OpenAPI：自动生成接口文档
- 用户系统：
  - 注册
  - 登录（JWT）
  - 获取当前登录用户信息
- 安全与权限（基础版）：
  - Spring Security + JWT 鉴权过滤器
  - RBAC 数据模型（用户/角色/权限/关联表）
  - 登录时将权限码写入 JWT 的 `auth` claim，支持后续基于权限码做接口级授权
- 数据库初始化：
  - Flyway 自动建表
  - 初始化默认租户、默认角色（USER/ADMIN）与演示权限码

说明：

- 知识库上传、解析切片、向量化入库、RAG 问答、任务中心、写作、统计与审计日志等模块将按里程碑逐步补齐。

## 后端模块拆分说明（backend）

- `kb-bootstrap`：应用启动入口、配置与聚合依赖
- `kb-common`：统一返回、异常体系、Web 通用能力
- `kb-security`：JWT、认证过滤器、SecurityFilterChain
- `kb-infra`：MyBatis-Plus、Redis、RabbitMQ、MinIO、HTTP 客户端等基础设施适配
- `kb-modules/*`：业务模块（user/kb/qa/task/writing/analytics/admin）
- `kb-tests`：集成测试工程（后续加入 Testcontainers）

## API（当前已开放）

- `POST /api/auth/register`：注册
- `POST /api/auth/login`：登录，返回 `accessToken`
- `GET /api/users/me`：查询当前登录用户信息（需 `Authorization: Bearer <token>`）
- Swagger UI：`/swagger-ui.html`
- OpenAPI JSON：`/v3/api-docs`

## 本地启动（开发）

### 1) 准备环境

- JDK：21
- Maven：3.9+
- MySQL：8.x
- Redis：6/7
- RabbitMQ：3.x
- MinIO：RELEASE.*
- Chroma：HTTP Server

### 2) 启动后端

进入后端目录编译：

```bash
cd backend
mvn -DskipTests package
```

启动 Spring Boot（IDE 启动 `AkbApplication` 或命令行）：

```bash
cd backend/kb-bootstrap
mvn spring-boot:run
```

### 3) 验证接口

1. 打开 Swagger：`http://localhost:8080/swagger-ui.html`
2. 调用注册：`POST /api/auth/register`
3. 调用登录：`POST /api/auth/login` 获取 token
4. 携带 `Authorization: Bearer <token>` 调用：`GET /api/users/me`

## Docker 部署（即将补齐）

`deploy/docker-compose` 将提供开发与生产两套 Compose：

- MySQL、Redis、RabbitMQ、MinIO、Chroma
- Nginx：静态站点 + API 反向代理 + SSE/流式输出支持

## 环境变量（开发/部署统一）

项目根目录提供 `.env.example`，复制为 `.env` 并按环境修改即可。

关键变量：

- MySQL：`MYSQL_HOST/MYSQL_PORT/MYSQL_DB/MYSQL_USER/MYSQL_PASSWORD`
- Redis：`REDIS_HOST/REDIS_PORT`
- RabbitMQ：`RABBITMQ_HOST/RABBITMQ_PORT/RABBITMQ_USER/RABBITMQ_PASSWORD`
- MinIO：`MINIO_ENDPOINT/MINIO_ACCESS_KEY/MINIO_SECRET_KEY/MINIO_BUCKET`
- Chroma：`CHROMA_HTTP_URL`
- JWT：`JWT_ISSUER/JWT_SECRET/JWT_ACCESS_TTL_SECONDS/JWT_REFRESH_TTL_SECONDS`
- AI：`AI_SERVICE_BASE_URL/OPENAI_BASE_URL/OPENAI_API_KEY`

安全要求：

- 不要在仓库提交任何真实密钥
- `JWT_SECRET` 需使用足够长的随机字符串
- 生产环境建议将密钥注入到容器运行时环境变量或密钥管理系统

## 路线图（下一步）

- Docker Compose：一键拉起 MySQL/Redis/RabbitMQ/MinIO/Chroma/Nginx
- AI 服务骨架：FastAPI + LangChain + Chroma + OpenAI 兼容客户端 + MQ 消费入库任务
- 知识库：上传 PDF/Word/Markdown → 解析 → 切片 → 向量化 → 检索
- AI 问答：RAG 检索增强、流式输出、上下文记忆、引用来源展示
- 任务中心：待办、日程、标签、优先级
- AI 写作：文章/周报/邮件生成与润色
- 数据分析：用户行为、知识库使用、AI 调用统计
- 系统管理：用户管理、日志管理、文件管理
