将下面 ` ```markdown ``` ` 块内的完整内容复制到 `~/.cursor/skills/architecture-diagram/SKILL.md`，重启 Cursor 生效。

触发方式：说"帮我画一个架构图"、"画时序图"、"生成 ER 图"、"画一下这个流程" 等均可自动触发。
```
	```markdown
	---
	name: architecture-diagram
	description: >-
	  根据代码、描述或需求，生成 Mermaid 格式的架构图、时序图、流程图、ER 图、状态图、类图，
	  并附上关键设计决策说明。
	  Use when creating architecture diagrams, sequence diagrams, flow charts, ER diagrams,
	  state diagrams, class diagrams, 架构图, 时序图, 流程图, ER 图, 状态图, 画图,
	  系统设计图, 类图, 数据流图.
	---

	# 架构图生成（Mermaid 格式）

	## 图类型选择规则

	根据用户描述的场景，自动判断最合适的图类型：

	| 用户描述场景 | 最适合的图 | Mermaid 声明 |
	|------------|----------|------------|
	| 系统架构、模块关系、服务依赖 | 流程图（从上到下） | `graph TD` |
	| 请求处理链路、API 调用流程 | 时序图 | `sequenceDiagram` |
	| 业务流程、决策分支 | 流程图（含判断框） | `graph TD` / `flowchart TD` |
	| 数据库表关系、ER 模型 | ER 图 | `erDiagram` |
	| 状态机、生命周期 | 状态图 | `stateDiagram-v2` |
	| 类继承、接口实现 | 类图 | `classDiagram` |
	| 项目排期、里程碑 | 甘特图 | `gantt` |

	如果用户没有明确指定图类型，先判断场景再选图；如果场景模糊，**询问用户**。

	---

	## 图一：系统架构图（graph TD）

	### 节点样式规范

	```mermaid
	graph TD
		subgraph 外部调用层
			Client[前端 / App]
			ThirdParty[第三方系统]
		end

		subgraph 网关层
			Gateway[API Gateway\nnginx + Spring Cloud Gateway]
		end

		subgraph 微服务层
			UserSvc[用户服务\nuser-service:8081]
			OrderSvc[订单服务\norder-service:8082]
			PaySvc[支付服务\npay-service:8083]
			NotifySvc[通知服务\nnotify-service:8084]
		end

		subgraph 数据层
			MySQL[(MySQL 主从\nmain:3306 / slave:3307)]
			Redis[(Redis Cluster\n:6379)]
			MQ[RocketMQ\n:9876]
			ES[(Elasticsearch\n:9200)]
		end

		Client -->|HTTPS| Gateway
		ThirdParty -->|Webhook| Gateway
		Gateway -->|JWT 鉴权后转发| UserSvc
		Gateway -->|JWT 鉴权后转发| OrderSvc
		OrderSvc -->|扣款| PaySvc
		PaySvc -->|MQ 异步| NotifySvc
		UserSvc --- MySQL
		OrderSvc --- MySQL
		OrderSvc --- Redis
		OrderSvc -->|写消息| MQ
		UserSvc --- ES
	```

	### 节点命名规范
	- 服务节点：`服务名\n端口`
	- 数据库：用 `[(圆柱形)]` 表示
	- 队列：用 `[矩形]` 或 `{六边形}`
	- 外部系统：单独放 `subgraph 外部` 里

	---

	## 图二：时序图（sequenceDiagram）

	### 完整规范示例（用户下单流程）

	```mermaid
	sequenceDiagram
		autonumber

		actor User as 用户
		participant APP as App 端
		participant GW as API Gateway
		participant Order as 订单服务
		participant Pay as 支付服务
		participant MQ as RocketMQ
		participant Notify as 通知服务

		User->>APP: 点击"立即购买"
		APP->>GW: POST /api/orders\n{productId, quantity}
		GW->>GW: JWT 验证 & 限流检查

		alt JWT 无效或过期
			GW-->>APP: 401 Unauthorized
			APP-->>User: 跳转登录页
		else 验证通过
			GW->>Order: 转发请求（携带 userId）
			Order->>Order: 库存校验 & 价格计算
			Order->>Pay: POST /payments\n{orderId, amount}
			
			alt 余额不足
				Pay-->>Order: 400 InsufficientBalance
				Order-->>GW: 400 余额不足
				GW-->>APP: 400
				APP-->>User: 提示"余额不足"
			else 支付成功
				Pay-->>Order: 200 {paymentId}
				Order->>Order: 更新订单状态 = PAID
				Order->>MQ: 发送 OrderPaidEvent
				Order-->>GW: 201 {orderId, status: "PAID"}
				GW-->>APP: 201
				APP-->>User: 下单成功页面
				
				Note over MQ,Notify: 异步处理
				MQ->>Notify: 消费 OrderPaidEvent
				Notify->>User: 发送短信/推送通知
			end
		end
	```

	### 时序图关键语法

	```
	actor User as 用户          # 带人形图标的参与者
	participant S as 服务名      # 矩形框参与者
	autonumber                   # 自动编号

	A->>B: 消息                  # 实线箭头（请求）
	B-->>A: 响应                 # 虚线箭头（响应）
	A-xB: 失败                   # 带 X 的箭头

	alt 条件描述                  # 条件分支
	else 另一种情况
	end

	loop 每5分钟                  # 循环
	end

	Note over A,B: 备注文字       # 跨参与者的备注
	Note right of A: 备注         # 单参与者旁边的备注

	activate A                    # 激活（显示生命线矩形）
	deactivate A
	```

	---

	## 图三：ER 图（erDiagram）

	```mermaid
	erDiagram
		USER {
			bigint id PK "主键，自增"
			varchar(50) username UK "用户名，唯一"
			varchar(100) email UK "邮箱，唯一"
			varchar(20) phone "手机号，脱敏存储"
			varchar(60) password_hash "BCrypt 加密"
			tinyint status "0:禁用 1:正常"
			datetime created_at "创建时间"
			datetime updated_at "最后更新时间"
		}

		ORDER {
			bigint id PK
			bigint user_id FK "关联 USER.id"
			varchar(32) order_no UK "业务订单号"
			decimal(12_2) amount "订单金额"
			varchar(20) status "PENDING/PAID/SHIPPED/COMPLETED/CANCELLED"
			datetime paid_at "支付时间"
			datetime created_at
		}

		ORDER_ITEM {
			bigint id PK
			bigint order_id FK "关联 ORDER.id"
			bigint product_id FK "关联 PRODUCT.id"
			int quantity "购买数量"
			decimal(10_2) unit_price "下单时的单价快照"
		}

		PRODUCT {
			bigint id PK
			varchar(100) name "商品名称"
			decimal(10_2) price "当前售价"
			int stock "库存数量"
			tinyint status "0:下架 1:上架"
		}

		USER ||--o{ ORDER : "下单"
		ORDER ||--|{ ORDER_ITEM : "包含"
		PRODUCT ||--o{ ORDER_ITEM : "被购买"
	```

	### ER 图关系符号

	| 符号 | 含义 |
	|------|------|
	| `||--||` | 一对一 |
	| `||--o{` | 一对多（右侧可以为零） |
	| `||--|{` | 一对多（右侧至少一个） |
	| `}o--o{` | 多对多（都可以为零） |

	---

	## 图四：状态图（stateDiagram-v2）

	```mermaid
	stateDiagram-v2
		[*] --> 待支付: 用户提交订单

		待支付 --> 已支付: 支付成功
		待支付 --> 已取消: 用户取消 / 超时自动取消（30分钟）

		已支付 --> 待发货: 支付确认
		已支付 --> 退款中: 用户申请退款

		待发货 --> 已发货: 商家发货（填入快递单号）

		已发货 --> 已完成: 用户确认收货 / 15天自动确认
		已发货 --> 售后中: 用户申请售后

		退款中 --> 已退款: 退款成功
		退款中 --> 已支付: 退款被拒绝

		售后中 --> 已完成: 售后完成
		售后中 --> 已退款: 售后退款

		已完成 --> [*]
		已取消 --> [*]
		已退款 --> [*]

		note right of 待支付
			超时取消由定时任务执行
			每5分钟扫描一次
		end note
	```

	---

	## 输出格式要求

	1. 输出完整的 Mermaid 代码块（必须用 ` ```mermaid ` 包裹）
	2. 在图的正上方写一句话说明"这张图展示了什么"
	3. 在图的正下方写 3-5 条"关键设计决策"，说明图中重要的设计选择和原因
	4. 如果图比较复杂，可以先出一个简化版，再提问"需要展开哪个部分的细节？"

	## 图的质量要求

	- 节点命名要有业务意义，不用 A/B/C 这样的字母
	- 时序图的消息文字要包含关键参数（如接口路径、关键字段名）
	- ER 图的每个字段都要有注释说明
	- 状态图要覆盖所有异常分支（不只是 Happy Path）
	- 避免一张图里节点超过 15 个（太多就拆分成多张图）

	## 工作约定

	1. 如果用户给的信息不完整，先画一个骨架图，然后列出"待补充的内容"
	2. 如果用户说"根据代码帮我画"，先读代码理解架构，再画图，不要猜测
	3. 输出完图后，主动问："需要调整某个部分的细节吗？"
	```
```