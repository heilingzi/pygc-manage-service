将下面 ﻿ ```markdown ``` ﻿ 块内的完整内容复制到 ﻿~/.cursor/skills/sql-optimizer/SKILL.md﻿，重启 Cursor 生效。
触发方式：说"帮我优化这条 SQL"、"这个查询很慢"、"慢查询怎么处理" 等均可自动触发。
```


	```markdown
	---
	name: sql-optimizer
	description: >-
	  分析 SQL 语句的性能问题，识别全表扫描、索引缺失、N+1、深分页、不当 JOIN 等慢查询根因，
	  给出索引建议、查询重写方案和 EXPLAIN 解读，适用于 MySQL 8.0+。
	  Use when optimizing SQL queries, slow queries, 慢 SQL, 慢查询分析,
	  索引优化, database performance, N+1 problem, 数据库性能, EXPLAIN 分析.
	---

	# SQL 性能优化顾问

	## 分析流程

	收到 SQL 后，按以下顺序分析，逐项输出结论：

	1. 读懂 SQL 的业务语义（查什么、怎么过滤、怎么排序）
	2. 识别性能风险点（见下方各类问题）
	3. 如有 EXPLAIN 结果，结合执行计划分析
	4. 给出优化建议（索引 + 查询重写）
	5. 预估优化效果

	---

	## 一、EXPLAIN 执行计划解读

	如果用户提供了 EXPLAIN 结果，重点关注以下字段：

	### type 列（从差到好）

	| type | 含义 | 是否需要优化 |
	|------|------|------------|
	| `ALL` | 全表扫描 | 必须优化 |
	| `index` | 全索引扫描 | 通常需要优化 |
	| `range` | 索引范围扫描 | 可接受，大范围时需关注 |
	| `ref` | 非唯一索引等值查询 | 良好 |
	| `eq_ref` | 唯一索引等值查询 | 良好（JOIN 最优） |
	| `const/system` | 常量查询（主键/唯一索引） | 最优 |

	### Extra 列的关键信息

	| Extra 值 | 含义 | 处理建议 |
	|----------|------|---------|
	| `Using filesort` | 内存/文件排序（未用索引排序） | ORDER BY 字段加索引 |
	| `Using temporary` | 使用临时表 | GROUP BY / DISTINCT 需要优化 |
	| `Using index` | 覆盖索引（无需回表） | 理想状态 |
	| `Using where` | 在存储引擎层做了过滤 | 正常 |
	| `Using join buffer` | JOIN 无索引，用了 join buffer | JOIN 字段加索引 |

	### rows 列
	- rows 很大（接近表总行数）→ 索引没生效
	- rows 远大于实际返回行数 → 索引选择性差，或存在回表过滤

	---

	## 二、全表扫描与索引优化

	### 单列索引

	```sql
	-- 慢：WHERE 条件字段无索引
	SELECT * FROM orders WHERE status = 'PENDING';

	-- 建索引
	ALTER TABLE orders ADD INDEX idx_status (status);

	-- 注意：status 枚举值少（选择性低），单独建索引效果有限
	-- 更好的做法：复合索引（高选择性字段在前）
	ALTER TABLE orders ADD INDEX idx_user_status (user_id, status);
	```

	### 复合索引设计原则

	**最左前缀原则**：复合索引 (a, b, c) 对以下查询有效：
	- `WHERE a = ?`
	- `WHERE a = ? AND b = ?`
	- `WHERE a = ? AND b = ? AND c = ?`
	- `WHERE a = ? AND b > ?`（范围查询后的列不走索引）

	**列顺序选择**：
	1. 等值查询的列放前面，范围查询的列放后面
	2. 等值列中，选择性高的（唯一值多的）放前面
	3. ORDER BY 的列跟在 WHERE 列后面，可消除 filesort

	```sql
	-- 查询：WHERE user_id = ? AND status = ? ORDER BY created_at DESC
	-- 理想索引：
	ALTER TABLE orders ADD INDEX idx_user_status_time (user_id, status, created_at);
	-- 这样 WHERE + ORDER BY 都走索引，消除 filesort
	```

	### 覆盖索引（消除回表）

	```sql
	-- 原查询（需要回表查 amount 和 created_at）
	SELECT amount, created_at FROM orders WHERE user_id = 1001 AND status = 'COMPLETED';

	-- 建覆盖索引（索引包含所有查询字段，无需回表）
	ALTER TABLE orders ADD INDEX idx_cover (user_id, status, amount, created_at);
	```

	---

	## 三、N+1 查询问题

	### 识别特征

	代码里有循环，每次循环都查一次数据库：

	```java
	// 典型 N+1
	List<Order> orders = orderRepository.findByUserId(userId);  // 1 次查询
	for (Order order : orders) {
		User user = userRepository.findById(order.getUserId());  // N 次查询
		// ...
	}
	```

	### 修复方案

	**方案一：IN 查询批量获取**

	```sql
	-- 原来：N 次
	SELECT * FROM users WHERE id = 1;
	SELECT * FROM users WHERE id = 2;
	-- ...

	-- 优化：1 次
	SELECT * FROM users WHERE id IN (1, 2, 3, ...);
	```

	**方案二：JOIN 查询**

	```sql
	-- 直接关联查询
	SELECT o.id, o.amount, u.username, u.email
	FROM orders o
	INNER JOIN users u ON o.user_id = u.id
	WHERE o.status = 'COMPLETED'
	  AND o.created_at >= '2024-01-01';
	```

	**方案三：MyBatis 使用 `<collection>` 关联查询**

	```xml
	<resultMap id="orderWithUser" type="OrderDTO">
	  <id column="order_id" property="id"/>
	  <result column="amount" property="amount"/>
	  <association property="user" javaType="UserDTO">
		<id column="user_id" property="id"/>
		<result column="username" property="username"/>
	  </association>
	</resultMap>

	<select id="findOrdersWithUser" resultMap="orderWithUser">
	  SELECT o.id AS order_id, o.amount, u.id AS user_id, u.username
	  FROM orders o
	  INNER JOIN users u ON o.user_id = u.id
	  WHERE o.status = #{status}
	</select>
	```

	---

	## 四、深分页优化

	### 问题：LIMIT 大 OFFSET 极慢

	```sql
	-- 慢：MySQL 需要扫描前 1000020 行，再取 20 行
	SELECT * FROM orders ORDER BY id DESC LIMIT 20 OFFSET 1000000;
	```

	### 修复方案

	**方案一：游标分页（推荐，适合"加载更多"）**

	```sql
	-- 第一页
	SELECT * FROM orders WHERE id < 9999999 ORDER BY id DESC LIMIT 20;
	-- 返回最后一条的 id（假设为 998765）

	-- 下一页
	SELECT * FROM orders WHERE id < 998765 ORDER BY id DESC LIMIT 20;
	```

	**方案二：子查询定位（适合带过滤条件的分页）**

	```sql
	-- 优化：先用覆盖索引定位到第 1000000 条的 id，再回表取数据
	SELECT o.*
	FROM orders o
	INNER JOIN (
		SELECT id FROM orders
		WHERE status = 'COMPLETED'
		ORDER BY id DESC
		LIMIT 20 OFFSET 1000000
	) AS page ON o.id = page.id;
	```

	---

	## 五、其他常见问题

	### 隐式类型转换导致索引失效

	```sql
	-- phone 是 VARCHAR 类型，传入数字导致全表扫描
	SELECT * FROM users WHERE phone = 13800138000;

	-- 修复：保持类型一致
	SELECT * FROM users WHERE phone = '13800138000';
	```

	### 函数操作导致索引失效

	```sql
	-- 慢：对索引列使用了函数，索引失效
	SELECT * FROM orders WHERE DATE(created_at) = '2024-01-15';
	SELECT * FROM users WHERE LEFT(username, 3) = 'zha';

	-- 优化：改写为范围查询
	SELECT * FROM orders
	WHERE created_at >= '2024-01-15 00:00:00'
	  AND created_at < '2024-01-16 00:00:00';
	```

	### SELECT * 问题

	```sql
	-- 问题：返回不必要字段，增加网络传输；大字段（TEXT/BLOB）不必要时浪费 IO
	SELECT * FROM articles WHERE category_id = 1;

	-- 优化：只选需要的字段
	SELECT id, title, summary, author_id, published_at
	FROM articles
	WHERE category_id = 1;
	```

	### OR 条件导致索引失效

	```sql
	-- 问题：OR 两侧字段不同，可能不走索引
	SELECT * FROM users WHERE username = 'zhangsan' OR email = 'z@example.com';

	-- 优化：改为 UNION ALL（各自走索引）
	SELECT * FROM users WHERE username = 'zhangsan'
	UNION ALL
	SELECT * FROM users WHERE email = 'z@example.com' AND username != 'zhangsan';
	```

	---

	## 输出格式（严格遵守）

	```
	## SQL 性能分析报告

	### 原始 SQL

	```sql
	[原始 SQL，原样输出]
	```

	### 性能问题

	| 编号 | 问题类型 | 严重程度 | 说明 |
	|------|---------|---------|------|
	| 1 | 全表扫描 | 高 | WHERE status 字段无索引，全表扫描 |
	| 2 | 深分页 | 中 | OFFSET 100000，扫描大量无效行 |

	### EXPLAIN 分析（如提供）

	| key | rows | Extra | 说明 |
	|-----|------|-------|------|
	| NULL | 500000 | Using filesort | 未命中索引，全表扫描后排序 |

	### 优化方案

	#### 方案一：添加复合索引（推荐）

	```sql
	ALTER TABLE orders ADD INDEX idx_user_status_time (user_id, status, created_at);
	```

	**理由**：覆盖 WHERE (user_id, status) 和 ORDER BY (created_at)，消除 filesort。

	#### 方案二：改写查询

	```sql
	[优化后的 SQL]
	```

	**理由**：[为什么这样写更好]

	### 预期效果

	优化前：全表扫描 50 万行，耗时约 800ms
	优化后：索引扫描约 200 行，预计耗时 < 5ms

	### 注意事项

	- 索引变更需在业务低峰期执行（或使用 `gh-ost` / `pt-online-schema-change`）
	- 新增索引前确认表数据量和写入频率，避免过多索引拖慢写性能
	```

	## 工作约定

	1. 如果只有 SQL 没有表结构，根据 SQL 推断表结构；如需确认，主动询问
	2. 如果有多个优化方案，按"改动成本低到高"排序，明确注明各方案的适用场景
	3. 涉及 DDL 变更（ALTER TABLE），必须提醒执行前备份和低峰期操作
	4. 对于数据量未知的情况，标注"效果取决于数据量，建议先 EXPLAIN 验证"
	```
```