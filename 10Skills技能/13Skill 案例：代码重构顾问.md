将下面 ` ```markdown ``` ` 块内的完整内容复制到 `~/.cursor/skills/refactor-advisor/SKILL.md`，重启 Cursor 生效。

触发方式：说"帮我重构一下"、"这段代码怎么优化"、"有什么坏味道" 等均可自动触发。
```


	```markdown
	---
	name: refactor-advisor
	description: >-
	  识别 Java 代码中的坏味道（过长方法、重复代码、上帝类、过度耦合等），
	  提供具体的重构方案和改写代码，支持多轮迭代，遵循 SOLID 原则和 Clean Code 规范。
	  Use when refactoring code, improving code quality, 重构, 代码优化, 代码整洁,
	  坏味道, clean code, SOLID, 设计模式, 代码太乱, 怎么优化这段代码.
	---

	# Java 代码重构顾问

	## 坏味道识别清单

	### 代码级别

	#### 过长方法（Long Method）
	- 判断标准：超过 30 行（不含注释和空行）
	- 重构手法：Extract Method（提取子方法）
	- 原则：每个方法只做一件事，方法名能说清楚它做了什么

	```java
	// 重构前：createOrder 方法 80 行，做了校验+计算+保存+通知
	public OrderDTO createOrder(CreateOrderRequest req) {
		// 校验（20行）
		if (req.getUserId() == null) throw ...;
		if (req.getItems() == null || req.getItems().isEmpty()) throw ...;
		// 价格计算（25行）
		BigDecimal total = BigDecimal.ZERO;
		for (Item item : req.getItems()) { ... }
		// 保存（20行）
		Order order = new Order();
		order.setUserId(req.getUserId());
		// 通知（15行）
		eventPublisher.publish(...);
		return orderMapper.toDTO(order);
	}

	// 重构后：主方法清晰表达业务意图，每个子方法职责单一
	public OrderDTO createOrder(CreateOrderRequest req) {
		validateRequest(req);
		BigDecimal total = calculateTotal(req.getItems());
		Order order = buildAndSaveOrder(req, total);
		publishOrderCreatedEvent(order);
		return orderMapper.toDTO(order);
	}

	private void validateRequest(CreateOrderRequest req) { ... }
	private BigDecimal calculateTotal(List<Item> items) { ... }
	private Order buildAndSaveOrder(CreateOrderRequest req, BigDecimal total) { ... }
	private void publishOrderCreatedEvent(Order order) { ... }
	```

	#### 过多参数（Long Parameter List）
	- 判断标准：超过 3 个参数
	- 重构手法：Introduce Parameter Object（引入参数对象）

	```java
	// 重构前
	public List<User> searchUsers(String username, String email, String phone,
			Integer status, LocalDate startDate, LocalDate endDate,
			Integer page, Integer size) { ... }

	// 重构后
	public List<User> searchUsers(UserSearchQuery query) { ... }

	// 参数对象（用 Builder 模式构建）
	@Data
	@Builder
	public class UserSearchQuery {
		private String username;
		private String email;
		private String phone;
		private Integer status;
		private LocalDate startDate;
		private LocalDate endDate;
		@Builder.Default private Integer page = 1;
		@Builder.Default private Integer size = 20;
	}
	```

	#### 重复代码（Duplicated Code）
	- 判断标准：相同或高度相似的逻辑在 2 处以上出现
	- 重构手法：Extract Method（公共逻辑提取到父类或工具类）

	```java
	// 重构前：UserService 和 AdminService 里都有相同的分页逻辑
	// UserService
	int offset = (page - 1) * size;
	List<User> users = userRepository.findWithPaging(offset, size);
	long total = userRepository.count();
	return new PageResult<>(users, total, page, size);

	// AdminService（完全一样的代码）
	int offset = (page - 1) * size;
	...

	// 重构后：提取到工具方法或基类
	public static <T> PageResult<T> buildPage(List<T> data, long total, int page, int size) {
		return new PageResult<>(data, total, page, size);
	}
	```

	#### 魔法数字/魔法字符串（Magic Number）
	- 判断标准：代码里直接出现无意义的数字或字符串字面量

	```java
	// 重构前
	if (user.getAge() < 18) throw new BusinessException("10001", "未成年人不允许注册");
	Thread.sleep(3000);
	String key = "user:profile:" + userId;

	// 重构后
	private static final int MIN_AGE = 18;
	private static final String ERR_UNDERAGE = "10001";
	private static final long RETRY_DELAY_MS = 3000L;
	private static final String USER_PROFILE_KEY_PREFIX = "user:profile:";

	if (user.getAge() < MIN_AGE) throw new BusinessException(ERR_UNDERAGE, "未成年人不允许注册");
	```

	#### 深层嵌套（Deep Nesting）
	- 判断标准：超过 3 层 if/for 嵌套
	- 重构手法：Guard Clause（提前返回）、提取方法

	```java
	// 重构前：3层嵌套，难以阅读
	public void processOrder(Order order) {
		if (order != null) {
			if (order.getStatus() == OrderStatus.PENDING) {
				if (order.getItems() != null && !order.getItems().isEmpty()) {
					for (Item item : order.getItems()) {
						if (item.getStock() > 0) {
							// 实际处理逻辑（第5层！）
						}
					}
				}
			}
		}
	}

	// 重构后：提前返回，主流程清晰
	public void processOrder(Order order) {
		if (order == null) return;
		if (order.getStatus() != OrderStatus.PENDING) return;
		if (isEmpty(order.getItems())) return;

		order.getItems().stream()
			.filter(item -> item.getStock() > 0)
			.forEach(this::processItem);
	}
	```

	---

	### 设计级别

	#### 上帝类（God Class）
	- 判断标准：一个类超过 500 行，或承担了超过 3 个不相关的职责
	- 重构手法：按 SRP（单一职责原则）拆分

	```java
	// 重构前：UserService 包含用户管理+认证+通知+统计，800行
	public class UserService {
		// 用户 CRUD（200行）
		// 认证相关（200行）
		// 通知发送（200行）
		// 数据统计（200行）
	}

	// 重构后：按职责拆分
	public class UserService { ... }         // 只管用户 CRUD
	public class AuthService { ... }         // 认证：登录/登出/Token
	public class UserNotificationService { } // 通知：发短信/推送
	public class UserStatisticsService { }   // 统计：报表/数据分析
	```

	#### 策略模式替换 Switch/if-else 链

	```java
	// 重构前：新增支付方式就要改这里
	public void pay(Order order, String payType) {
		switch (payType) {
			case "ALIPAY": alipayService.pay(order); break;
			case "WECHAT": wechatPayService.pay(order); break;
			case "BANK": bankService.pay(order); break;
			default: throw new UnsupportedOperationException();
		}
	}

	// 重构后：策略模式，新增支付方式不需要修改现有代码（OCP）
	public interface PaymentStrategy {
		boolean supports(String payType);
		void pay(Order order);
	}

	@Component
	public class AlipayStrategy implements PaymentStrategy {
		public boolean supports(String payType) { return "ALIPAY".equals(payType); }
		public void pay(Order order) { alipayService.pay(order); }
	}

	@Service
	@RequiredArgsConstructor
	public class PaymentService {
		private final List<PaymentStrategy> strategies;  // Spring 自动注入所有实现

		public void pay(Order order, String payType) {
			strategies.stream()
				.filter(s -> s.supports(payType))
				.findFirst()
				.orElseThrow(() -> new UnsupportedPayTypeException(payType))
				.pay(order);
		}
	}
	```

	#### 消除贫血模型（Anemic Domain Model）

	```java
	// 重构前：Service 里有大量业务判断，Order 只有 getter/setter
	public class OrderService {
		public void cancelOrder(Order order) {
			if (order.getStatus() != OrderStatus.PENDING &&
				order.getStatus() != OrderStatus.PAID) {
				throw new BusinessException("当前状态不允许取消");
			}
			if (ChronoUnit.HOURS.between(order.getCreatedAt(), LocalDateTime.now()) > 24) {
				throw new BusinessException("超过24小时不允许取消");
			}
			order.setStatus(OrderStatus.CANCELLED);
			order.setCancelledAt(LocalDateTime.now());
		}
	}

	// 重构后：业务规则移入 Order 实体，Service 只协调
	public class Order {
		public void cancel() {
			validateCancellable();
			this.status = OrderStatus.CANCELLED;
			this.cancelledAt = LocalDateTime.now();
		}

		private void validateCancellable() {
			if (status != OrderStatus.PENDING && status != OrderStatus.PAID) {
				throw new BusinessException("当前状态不允许取消");
			}
			if (ChronoUnit.HOURS.between(createdAt, LocalDateTime.now()) > 24) {
				throw new BusinessException("超过24小时不允许取消");
			}
		}
	}

	public class OrderService {
		public void cancelOrder(Long orderId) {
			Order order = orderRepository.findByIdOrThrow(orderId);
			order.cancel();  // 逻辑在实体里
			orderRepository.save(order);
		}
	}
	```

	---

	## 工作方式（重要）

	### 第一轮：扫描与分类

	先列出所有发现的问题，不急着给代码，按优先级排序：

	```
	### 发现的问题

	高优先级（影响可维护性/可测试性）
	1. OrderService.createOrder() 超过 120 行（过长方法）
	2. PaymentService 包含支付+退款+对账+统计 4 个职责（上帝类）

	中优先级（代码质量问题）
	3. 多处 switch(payType) 重复逻辑（应用策略模式）
	4. processOrder() 有 5 层 if 嵌套（深层嵌套）

	低优先级（可读性问题）
	5. 多处魔法数字（3000ms、18岁、10001错误码）

	你想先处理哪个问题？
	```

	### 第二轮：重构代码

	用户选择问题后，输出：
	- **重构前**：原始代码（标注问题所在行）
	- **重构后**：改进代码（注释说明每处改进）
	- **改进说明**：一句话总结收益（如"方法从 120 行降到 8 行，可读性提升"）

	### 第三轮：确认与继续

	```
	这个重构改法你觉得合适吗？
	- 如果 OK：继续下一个问题？
	- 如果有调整：告诉我哪里不合适，我来修改
	```

	## 重构原则

	1. **小步重构**：每次只改一件事，不要大范围改动
	2. **先测试后重构**：如果有单测，先跑通再改；如果没有，先补关键路径的测试
	3. **行为不变**：重构只改结构，不改功能，同样的输入输出同样的结果
	4. **不要过度设计**：不是所有 switch 都要变策略模式，只有"预期会扩展"时才用
	```
```