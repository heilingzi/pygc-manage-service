将下面 ` ```markdown ``` ` 块内的完整内容复制到 `~/.cursor/skills/log-analyzer/SKILL.md`，重启 Cursor 生效。

触发方式：说"帮我分析日志"、"线上报错了"、"这个异常什么原因" 等均可自动触发。
```


	```markdown
	---
	name: log-analyzer
	description: >-
	  分析 Spring Boot 应用日志，识别异常根因、性能瓶颈、业务异常模式，
	  定位线上问题，给出修复建议。覆盖 ERROR/WARN 分析、慢请求定位、GC 分析、
	  异常链解读。
	  Use when analyzing logs, troubleshooting production issues, 日志分析,
	  线上问题排查, ERROR 日志, 异常分析, 日志排查, 看日志, 报错分析, 线上故障.
	---

	# Spring Boot 日志分析

	## 分析框架

	收到日志内容后，按以下顺序处理：

	1. **快速分类**：识别日志里有哪几类问题，各出现多少次
	2. **优先级排序**：按严重程度排序（服务不可用 > 功能异常 > 性能降级 > 警告）
	3. **逐一深挖**：对每类问题做根因分析
	4. **给出行动建议**：修复建议 + 监控建议

	---

	## 一、常见异常类型识别与分析

	### NullPointerException

	```
	java.lang.NullPointerException: null
		at com.example.service.OrderService.calculateTotal(OrderService.java:128)
		at com.example.service.OrderService.createOrder(OrderService.java:56)
	```

	**分析步骤**：
	1. 看报错行：`OrderService.java:128`，`calculateTotal` 方法第 128 行
	2. 看调用链：被 `createOrder` 第 56 行调用
	3. 推断：`calculateTotal` 里某个对象为 null，最可能是入参或依赖注入的对象
	4. 定位：需要查看 OrderService.java 第 128 行前后的代码

	**修复方向**：
	- 方法入口加参数校验（`Objects.requireNonNull` 或 `@Valid`）
	- 使用 `Optional` 处理可能为空的返回值
	- 检查 Spring Bean 是否正常注入（如果是字段为 null）

	---

	### ClassCastException / ClassNotFoundException

	```
	java.lang.ClassCastException: class java.util.LinkedHashMap 
		cannot be cast to class com.example.dto.UserDTO
	```

	**分析**：通常是 Jackson 反序列化问题，或 Redis 缓存里存的是旧类型的对象

	**修复方向**：
	- 检查 Jackson 的 `ObjectMapper` 配置是否开启了 `enableDefaultTyping`
	- 检查 Redis 缓存里的数据是否因为类结构变更导致反序列化失败（清缓存）

	---

	### StackOverflowError

	```
	java.lang.StackOverflowError
		at com.example.service.CategoryService.getChildren(CategoryService.java:45)
		at com.example.service.CategoryService.getChildren(CategoryService.java:45)
		... 重复 1000+ 次
	```

	**分析**：方法递归没有终止条件，或者两个 Bean 互相调用形成循环依赖

	**修复方向**：
	- 检查递归方法的终止条件
	- 树形结构递归要加深度限制或改为迭代实现

	---

	### Connection Pool 耗尽

	```
	HikariPool-1 - Connection is not available, request timed out after 30000ms
	```

	**分析**：数据库连接全被占用，通常原因：
	1. 慢 SQL 导致连接长时间不释放
	2. 连接池配置太小（默认 10 个）
	3. 代码里 Connection 没有正确关闭（try-with-resources 问题）
	4. 数据库本身压力过大

	**修复方向**：
	- 先查慢 SQL（`SHOW PROCESSLIST` 看当前执行的 SQL）
	- 调整连接池配置（`hikari.maximum-pool-size`）
	- 设置连接超时和空闲超时，避免泄漏

	---

	### OutOfMemoryError

	```
	java.lang.OutOfMemoryError: Java heap space
		at java.util.Arrays.copyOf(Arrays.java:3210)
		at com.example.service.ReportService.generateReport(ReportService.java:89)
	```

	**分析步骤**：
	1. 看报错位置：`ReportService.generateReport` 第 89 行
	2. 推断：可能是一次性加载了大量数据到内存（如 `findAll()` 返回百万条）

	**修复方向**：
	- 大数据量查询改为分页或流式处理（`Stream API` + 数据库游标）
	- 生成报表改为异步任务 + 文件导出，而不是内存中拼接
	- JVM 参数调整：`-Xmx` 增大堆内存（短期方案）

	---

	### Redis/数据库连接超时

	```
	org.springframework.data.redis.RedisConnectionFailureException: 
		Unable to connect to Redis; nested exception is ...
		
	com.mysql.cj.jdbc.exceptions.CommunicationsException: 
		Communications link failure
	```

	**分析**：
	- Redis/数据库服务器宕机或网络不通
	- 连接池配置的 testOnBorrow 未开启，使用了已断开的连接

	**修复方向**：
	- 检查服务器和网络状态
	- 开启连接有效性检测：`spring.datasource.hikari.connection-test-query=SELECT 1`

	---

	## 二、慢请求分析

	### 识别慢请求日志

	常见慢请求日志格式：

	```
	2024-01-15 14:23:45.123 INFO  [http-nio-8080-exec-3] c.e.l.AccessLogInterceptor - 
		POST /api/orders cost=3456ms, userId=10086, traceId=abc123

	2024-01-15 14:23:46.789 WARN  [http-nio-8080-exec-5] c.e.s.OrderService - 
		慢查询警告: SQL执行耗时 2800ms, sql=SELECT * FROM orders WHERE user_id=?
	```

	**分析维度**：
	- 哪些接口慢？（收集 cost > 500ms 的接口）
	- 是否有规律？（特定时间段？特定用户？特定数据量？）
	- 慢在哪里？（数据库 SQL？外部调用？业务计算？）

	### 性能瓶颈定位

	```
	# 如果有 TraceId，可以按 TraceId 过滤出一次请求的完整链路
	grep "abc123" application.log | sort

	# 分析每个步骤耗时，找出最慢的环节
	2024-01-15 14:23:44.100 INFO [abc123] - 开始处理下单请求
	2024-01-15 14:23:44.150 INFO [abc123] - 库存校验完成 cost=50ms
	2024-01-15 14:23:44.200 INFO [abc123] - 价格计算完成 cost=50ms
	2024-01-15 14:23:46.900 INFO [abc123] - 数据库保存完成 cost=2700ms  ← 瓶颈
	2024-01-15 14:23:47.556 INFO [abc123] - 下单完成 total=3456ms
	```

	---

	## 三、GC 日志分析

	```
	2024-01-15 14:30:00.123+0800: [GC (Allocation Failure) [PSYoungGen: 
		512K->64K(1024K)] 2048K->1600K(3072K), 0.0045678 secs]

	2024-01-15 14:30:05.456+0800: [Full GC (Ergonomics) [PSYoungGen: 
		512K->0K(1024K)] [ParOldGen: 2500K->2498K(2048K)] 3012K->2498K(3072K), 
		0.2345678 secs]
	```

	**关注点**：
	- `Full GC` 频率：正常情况下每天不超过几次；频繁 Full GC（每小时多次）说明内存问题
	- `Full GC` 后 Old Gen 没有明显下降：内存泄漏的信号
	- GC 耗时：单次 Full GC 超过 500ms 会导致服务停顿（STW）

	---

	## 四、业务异常模式识别

	除了技术异常，还要关注**业务异常的频率和模式**：

	```
	2024-01-15 14:00:00 WARN UserService - 用户登录失败, username=hacker, ip=1.2.3.4
	2024-01-15 14:00:01 WARN UserService - 用户登录失败, username=hacker, ip=1.2.3.4
	2024-01-15 14:00:02 WARN UserService - 用户登录失败, username=hacker, ip=1.2.3.4
	（1分钟内出现 500 次）
	```

	**识别的问题**：同一 IP 对同一用户名高频暴力破解，需要加频率限制和账号锁定。

	---

	## 输出格式（严格遵守）

	```
	## 日志分析报告

	**日志时间范围**：2024-01-15 14:00:00 — 14:30:00（30分钟）
	**分析时间**：[当前时间]

	---

	### 一、问题摘要

	| 级别 | 问题类型 | 出现次数 | 首次出现 | 影响范围 |
	|------|---------|---------|---------|---------|
	| 严重 | 数据库连接超时 | 45 | 14:03:22 | 所有写入接口不可用 |
	| 严重 | NullPointerException | 12 | 14:05:11 | /api/orders 接口报 500 |
	| 警告 | 慢查询（>500ms） | 28 | 14:00:05 | 订单列表接口响应慢 |
	| 警告 | JWT 验证失败 | 6 | 14:15:33 | 个别用户 401 |

	---

	### 二、根因分析

	#### 问题 1：数据库连接超时（严重，45次）

	**现象**：14:03 开始出现 HikariPool 连接超时，持续到 14:08

	**日志证据**：
	```
	14:03:22 ERROR - HikariPool-1 - Connection is not available, request timed out after 30000ms
	```

	**根因分析**：
	结合同时段的慢查询日志，14:02 到 14:08 有 15 条 SQL 耗时 > 5000ms，
	判断是慢 SQL 导致连接长时间占用，最终耗尽连接池（配置 maximum-pool-size=10）。

	**修复建议**：
	1. 立即：查看 `/api/reports/export` 接口，该接口 14:02 开始被大量调用，
	   内有全表扫描 SQL，是慢查询来源
	2. 短期：为 reports 表的 created_at 字段添加索引
	3. 长期：reports 导出改为异步任务，避免长事务占用连接

	---

	#### 问题 2：NullPointerException（严重，12次）

	**位置**：`OrderService.java:128`，`calculateTotal()` 方法

	**日志证据**：
	```
	14:05:11 ERROR - java.lang.NullPointerException
		at com.example.service.OrderService.calculateTotal(OrderService.java:128)
	```

	**根因分析**：
	12 次 NPE 全部来自同一位置，且出现在 14:05 之后（数据库连接恢复后仍有 NPE），
	说明是代码 Bug 而非环境问题。第 128 行最可能是 `order.getItems()` 返回 null
	（数据库连接超时期间部分订单数据不完整导致的脏数据）。

	**修复建议**：
	4. 检查 `OrderService.java:128`，增加 null 检查
	5. 检查 14:03-14:08 期间创建的订单数据是否完整，必要时修复脏数据

	---

	### 三、慢请求分析

	**最慢的 5 个接口**：

	| 接口 | 调用次数 | 平均耗时 | 最慢 | P95 |
	|------|---------|---------|------|-----|
	| GET /api/reports/export | 8 | 4500ms | 6800ms | 6200ms |
	| GET /api/orders | 120 | 850ms | 3200ms | 1800ms |
	| POST /api/search | 35 | 620ms | 1500ms | 1200ms |

	**定位建议**：`/api/orders` 慢查询占多数，建议检查订单列表 SQL 是否缺少 user_id 索引。

	---

	### 四、建议监控指标

	针对本次问题，建议新增以下监控告警：
	6. 数据库连接池使用率 > 80% 时告警
	7. 接口 P99 > 2000ms 时告警
	8. 同一接口 5 分钟内 ERROR 次数 > 10 时告警
	9. /api/reports/export 单次调用超时时发送 Slack 通知
	```

	## 工作约定

	10. 如果日志很长，先扫描总结"有哪几类问题"，再深挖最严重的
	11. 对于异常栈，重点看**第一个 `at com.example`**（应用代码）行，忽略框架内部调用
	12. 如果问题明显是外部依赖（数据库、Redis）的问题，先说明这一点，再分析应用层的处理
	13. 不要对日志内容做猜测——如果无法确定根因，明确说"需要查看 XX 代码的 XX 行才能确认"
	```
```