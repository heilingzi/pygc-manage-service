将下面 ` ```markdown ``` ` 块内的完整内容复制到 `~/.cursor/skills/spring-api-doc/SKILL.md`，重启 Cursor 生效。

触发方式：说"帮我生成接口文档"、"写一下 API 文档"、"这个 Controller 的接口说明" 等均可自动触发。
```

	```markdown
	---
	name: spring-api-doc
	description: >-
	  扫描 Spring Boot Controller 代码，生成完整规范的 Markdown 格式 API 接口文档，
	  包含请求参数、响应结构、错误码、权限说明、示例。
	  Use when documenting REST API, generating API docs, writing interface docs,
	  接口文档, API 文档, 接口说明, 接口设计文档, Controller 文档, 写文档.
	---

	# Spring Boot 接口文档生成

	## 信息提取规则

	扫描代码时，按以下优先级提取接口信息：

	1. **接口路径**：`@RequestMapping` + `@GetMapping/@PostMapping/@PutMapping/@DeleteMapping/@PatchMapping`
	2. **功能描述**：优先从 Javadoc 注释 / `@Operation(summary=)` 提取；无注释则根据方法名语义推断，**明确标注"推断"**
	3. **请求参数**：`@RequestParam`、`@PathVariable`、`@RequestHeader`、`@RequestBody`
	4. **权限要求**：`@PreAuthorize`、`@Secured`、Spring Security 配置；若不确定是否需要登录，**主动询问**
	5. **返回类型**：从方法签名推断；如果是泛型（`Result<T>`），展开 T 的字段
	6. **业务错误码**：从方法体内抛出的业务异常或注释里提取

	---

	## 文档模板（严格按此格式输出）

	### 模块文档头部

	```markdown
	# [模块名] 接口文档

	**服务**：[服务名，如 user-service]
	**Base URL**：`/api/v1/[模块路径]`
	**认证方式**：Bearer Token（在 Header 中携带 `Authorization: Bearer <token>`）
	**数据格式**：请求和响应均使用 JSON，Content-Type: application/json
	**文档版本**：v1.0 | 最后更新：[日期]

	---
	```

	### 单个接口文档

	```markdown
	## [HTTP方法] [完整路径]

	> **功能**：[一句话描述，动词开头，如"创建用户账号并发送激活邮件"]

	**认证**：需要登录 | 无需登录 | 需要角色：ADMIN
	**限流**：[如有，说明次数/时间窗口]

	### 路径参数

	| 参数名 | 类型 | 必填 | 说明 |
	|--------|------|------|------|
	| `id` | Long | 是 | 用户 ID |

	### Query 参数

	| 参数名 | 类型 | 必填 | 默认值 | 说明 |
	|--------|------|------|--------|------|
	| `page` | Integer | 否 | 1 | 页码，从 1 开始 |
	| `size` | Integer | 否 | 20 | 每页条数，最大 100 |
	| `keyword` | String | 否 | - | 模糊搜索关键词 |

	### 请求体

	```json
	{
	  "username": "string, 必填, 3-20 字符, 只允许字母数字下划线",
	  "email": "string, 必填, 有效的邮箱格式",
	  "password": "string, 必填, 8-32 字符, 至少包含大写字母、小写字母、数字",
	  "phone": "string, 可选, 中国大陆手机号格式",
	  "roleIds": ["array<Long>, 可选, 分配的角色 ID 列表"]
	}
	```

	### 响应

	**成功（200 OK）**

	```json
	{
	  "code": 0,
	  "message": "success",
	  "data": {
		"id": 10086,
		"username": "zhangsan",
		"email": "zhangsan@example.com",
		"phone": "138****8888",
		"createdAt": "2024-01-15T10:30:00+08:00",
		"roles": [
		  { "id": 1, "name": "普通用户" }
		]
	  }
	}
	```

	**分页响应（列表接口）**

	```json
	{
	  "code": 0,
	  "message": "success",
	  "data": {
		"total": 1024,
		"page": 1,
		"size": 20,
		"pages": 52,
		"list": [
		  { "...": "单条数据结构" }
		]
	  }
	}
	```

	### 业务错误码

	| 错误码 | HTTP 状态码 | 说明 | 处理建议 |
	|--------|------------|------|---------|
	| 40001 | 400 | 用户名已被占用 | 提示用户更换用户名 |
	| 40002 | 400 | 邮箱格式不正确 | 前端校验 |
	| 40003 | 400 | 手机号格式不正确 | 前端校验 |
	| 40101 | 401 | 未登录或 token 已过期 | 跳转登录页 |
	| 40301 | 403 | 无权限执行此操作 | 提示无权限 |
	| 40401 | 404 | 用户不存在 | 提示用户不存在 |
	| 50001 | 500 | 系统内部错误 | 提示稍后重试 |

	### curl 示例

	```bash
	curl -X POST "https://api.example.com/api/v1/users" \
	  -H "Content-Type: application/json" \
	  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..." \
	  -d '{
		"username": "zhangsan",
		"email": "zhangsan@example.com",
		"password": "Pass@word123"
	  }'
	```
	```

	---

	## 特殊场景处理规则

	### 文件上传接口

	```markdown
	**Content-Type**：multipart/form-data

	| 字段名 | 类型 | 必填 | 限制 | 说明 |
	|--------|------|------|------|------|
	| `file` | File | 是 | 最大 10MB，仅限 jpg/png/pdf | 上传的文件 |
	| `type` | String | 是 | AVATAR / DOCUMENT | 文件用途 |
	```

	### SSE / WebSocket 接口

	```markdown
	**协议**：Server-Sent Events
	**连接地址**：`GET /api/v1/tasks/{taskId}/progress`

	**事件流格式**：
	```
	data: {"progress": 30, "message": "正在处理中..."}

	data: {"progress": 100, "status": "completed", "result": {...}}

	data: [DONE]
	```
	```

	### 接口废弃说明

	```markdown
	> **[已废弃]** 此接口将在 2025-06-01 下线，请迁移至 `POST /api/v2/users`。
	> 变更说明：v2 版本新增了手机号验证步骤。
	```

	---

	## 工作步骤

	1. 读取提供的 Controller 代码（或用户描述的接口）
	2. 逐个提取接口信息，填入上方模板
	3. 对于无法从代码中确定的信息（如业务错误码、限流规则），**列出需要补充的问题**后再生成文档
	4. 生成完毕后，在文档末尾附上"待确认事项"，列出所有推断的内容，请用户核实

	## 输出质量要求

	- 示例数据要**真实合理**（不用 `xxx`、`test123`，用业务场景下真实可能的值）
	- 枚举字段必须**列出所有可能值**及每个值的含义
	- 时间字段统一使用 ISO 8601 格式（`2024-01-15T10:30:00+08:00`）
	- Long 类型的 ID 字段，JSON 里以 **字符串** 形式返回（避免前端 JS 精度丢失），并在说明里注明
	- 敏感字段（手机号、邮箱）在示例里脱敏展示
	```
```