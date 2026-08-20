# pygc-manage-service

平遥古城及多城市文旅项目后端服务，基于 Spring Boot + MySQL。

## 技术栈

- Java 11
- Spring Boot 2.7
- Spring Web
- Spring Data JPA
- MySQL 8
- Springdoc OpenAPI
- Docker / Docker Compose

## 项目分层

后端按职责横向分层：

- `controller`：REST 接口层
- `service`：业务逻辑层
- `entity`：JPA 数据库实体
- `domain`：请求、响应、业务 DTO
- `repository`：Spring Data JPA 数据访问
- `config`：配置与初始化
- `common`：通用响应、异常等基础能力

## 本地启动

1. 创建数据库：

```sql
CREATE DATABASE IF NOT EXISTS pygc_manage DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

2. 确认 `src/main/resources/application.yml` 中 MySQL 账号密码为：

```yaml
username: root
password: root
```

3. 启动服务：

```bash
mvn spring-boot:run
```

服务地址：

- API 根路径：`http://localhost:8080/api`
- Swagger：`http://localhost:8080/api/swagger-ui.html`
- 健康检查：`http://localhost:8080/api/actuator/health`

## 主要接口

- `GET /api/cities`
- `GET /api/cities/{code}/overview`
- `GET /api/scenic-spots?cityCode=pingyao`
- `GET /api/scenic-spots/{id}`
- `GET /api/routes?cityCode=pingyao`
- `GET /api/guides?cityCode=pingyao`
- `GET /api/favorites?userKey=guest`
- `POST /api/favorites/toggle`

收藏请求示例：

```json
{
  "userKey": "guest",
  "spotId": 1
}
```

## 部署

复制环境变量：

```bash
cp deploy/.env.example deploy/.env
```

构建并启动：

```bash
sh deploy/deploy.sh
```

也可以直接：

```bash
mvn -DskipTests package
docker compose --env-file deploy/.env up -d --build
```

## Nacos 预留

当前本地配置写在项目内，后续切换 Nacos 时：

1. 添加 Spring Cloud Alibaba Nacos Config 依赖。
2. 将配置迁移到 Nacos DataId：`pygc-manage-service.yaml`。
3. 启动参数改为：`--spring.profiles.active=nacos`。
4. 参考 `src/main/resources/application-nacos.yml` 中的预留配置。
