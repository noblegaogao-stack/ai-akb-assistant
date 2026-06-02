# Web（Bootstrap 5 静态站点）

## 启动方式（开发）

启动后端（另开一个终端）：

```bash
cd backend
mvn -ntp -pl kb-bootstrap -am spring-boot:run
```

启动静态站点（任选一种）：

### 方式 A：Python（推荐）

```bash
cd web/public
python -m http.server 8081
```

访问：

- http://localhost:8081/

说明：

- 前端默认请求后端 `http://localhost:8080`
- 后端已放开 CORS（仅开发用途）以便跨端口调用

