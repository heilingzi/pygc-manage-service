将下面 ` ```markdown ``` ` 块内的完整内容复制到 `~/.cursor/skills/unit-test-generator/SKILL.md`，重启 Cursor 生效。

触发方式：说"帮我写单测"、"生成测试用例"、"这个方法的单元测试" 等均可自动触发。
```


	```markdown
	---
	name: unit-test-generator
	description: >-
	  为 Java Service/Component 方法生成完整的 JUnit5 + Mockito 单元测试，
	  覆盖正常流程、边界条件、异常场景，遵循 AAA 结构，输出可直接运行的代码。
	  Use when writing unit tests, generating test cases, 单测, 单元测试, 测试用例,
	  test coverage, 测试覆盖率, JUnit, Mockito, 帮我写测试.
	---

	# JUnit5 单元测试生成

	## 测试策略

	对每个被测方法，按以下三类场景设计测试用例，**不能只写 Happy Path**：

	| 场景类型 | 必须覆盖的内容 |
	|---------|--------------|
	| 正常路径（Happy Path） | 最常见的成功调用；验证返回值、副作用（如保存、发消息） |
	| 边界条件（Edge Cases） | null 输入、空集合、0 值、最大/最小值、空字符串、单元素列表 |
	| 异常场景（Error Cases） | 依赖抛异常、数据不存在、业务规则校验失败、并发冲突 |

	---

	## 依赖框架与注解

	```java
	// 依赖（pom.xml 里已有则无需重复添加）
	// spring-boot-starter-test 已包含 JUnit5 + Mockito + AssertJ

	// 测试类级别注解
	@ExtendWith(MockitoExtension.class)   // 纯单元测试（不启动 Spring）
	@SpringBootTest                        // 集成测试（启动完整 Spring Context，慢）
	@WebMvcTest(XxxController.class)      // 只测 Controller 层（启动 MVC 层）
	@DataJpaTest                          // 只测 Repository 层（内存数据库）

	// 字段注解
	@Mock         // 创建 Mock 对象
	@InjectMocks  // 创建被测对象，自动注入 @Mock
	@Spy          // 部分 Mock（真实执行，特定方法才 Mock）
	@Captor       // 捕获方法调用时传入的参数，用于断言
	```

	---

	## 标准测试类结构

	```java
	@ExtendWith(MockitoExtension.class)
	class OrderServiceTest {

		// 1. 声明 Mock 依赖
		@Mock
		private OrderRepository orderRepository;

		@Mock
		private PaymentService paymentService;

		@Mock
		private EventPublisher eventPublisher;

		// 2. 声明被测对象（自动注入上面的 Mock）
		@InjectMocks
		private OrderService orderService;

		// 3. 公共测试数据（@BeforeEach 初始化，避免测试间互相影响）
		private Order testOrder;
		private User testUser;

		@BeforeEach
		void setUp() {
			testOrder = Order.builder()
				.id(1L)
				.userId(100L)
				.amount(new BigDecimal("99.90"))
				.status(OrderStatus.PENDING)
				.build();

			testUser = User.builder()
				.id(100L)
				.username("zhangsan")
				.balance(new BigDecimal("500.00"))
				.build();
		}

		// 4. 正常路径测试
		@Test
		@DisplayName("创建订单 - 成功：用户余额充足，订单创建并扣款")
		void createOrder_Success_WhenBalanceSufficient() {
			// Arrange
			CreateOrderRequest request = new CreateOrderRequest(100L, "PRODUCT_001", 2);
			when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
				Order o = inv.getArgument(0);
				o.setId(1L);
				return o;
			});
			when(paymentService.deduct(eq(100L), any(BigDecimal.class))).thenReturn(true);

			// Act
			OrderDTO result = orderService.createOrder(request);

			// Assert
			assertThat(result).isNotNull();
			assertThat(result.getId()).isEqualTo(1L);
			assertThat(result.getStatus()).isEqualTo("PENDING");

			// 验证交互
			verify(orderRepository, times(1)).save(any(Order.class));
			verify(paymentService, times(1)).deduct(eq(100L), any(BigDecimal.class));
			verify(eventPublisher, times(1)).publish(any(OrderCreatedEvent.class));
		}

		// 5. 边界条件测试
		@Test
		@DisplayName("创建订单 - 边界：金额为 0.01 元（最小值），应正常处理")
		void createOrder_MinAmount_ShouldSucceed() {
			// ...
		}

		@Test
		@DisplayName("创建订单 - 边界：商品数量为 1（最小值），应正常处理")
		void createOrder_QuantityOne_ShouldSucceed() {
			// ...
		}

		// 6. 异常场景测试
		@Test
		@DisplayName("创建订单 - 失败：余额不足，抛出 InsufficientBalanceException")
		void createOrder_ThrowsException_WhenBalanceInsufficient() {
			// Arrange
			CreateOrderRequest request = new CreateOrderRequest(100L, "PRODUCT_001", 100);
			when(paymentService.deduct(anyLong(), any(BigDecimal.class)))
				.thenThrow(new InsufficientBalanceException("余额不足"));

			// Act & Assert
			assertThatThrownBy(() -> orderService.createOrder(request))
				.isInstanceOf(InsufficientBalanceException.class)
				.hasMessage("余额不足");

			// 验证订单未被保存（事务回滚）
			verify(orderRepository, never()).save(any());
		}

		@Test
		@DisplayName("创建订单 - 失败：用户不存在，抛出 UserNotFoundException")
		void createOrder_ThrowsException_WhenUserNotFound() {
			// Arrange
			when(userRepository.findById(999L)).thenReturn(Optional.empty());

			// Act & Assert
			assertThatThrownBy(() -> orderService.createOrder(
					new CreateOrderRequest(999L, "PRODUCT_001", 1)))
				.isInstanceOf(UserNotFoundException.class);
		}
	}
	```

	---

	## 参数化测试（多组数据验证同一逻辑）

	```java
	@ParameterizedTest(name = "手机号={0}, 预期结果={1}")
	@CsvSource({
		"13800138000, true",
		"12345678901, false",   // 非法：不是1开头
		"138001380,   false",   // 非法：不足11位
		"138001380000,false",   // 非法：超过11位
		",            false",   // null
	})
	void validatePhone_ReturnsExpected(String phone, boolean expected) {
		assertThat(userService.validatePhone(phone)).isEqualTo(expected);
	}
	```

	---

	## 验证方法调用参数（ArgumentCaptor）

	```java
	@Test
	@DisplayName("发送通知 - 验证通知内容正确")
	void sendNotification_CapturesCorrectContent() {
		// Arrange
		@Captor ArgumentCaptor<NotificationMessage> captor;

		orderService.completeOrder(1L);

		// 捕获并断言
		verify(notificationService).send(captor.capture());
		NotificationMessage msg = captor.getValue();
		assertThat(msg.getUserId()).isEqualTo(100L);
		assertThat(msg.getType()).isEqualTo(NotificationType.ORDER_COMPLETED);
		assertThat(msg.getContent()).contains("订单已完成");
	}
	```

	---

	## Controller 层测试（MockMvc）

	```java
	@WebMvcTest(OrderController.class)
	class OrderControllerTest {

		@Autowired
		private MockMvc mockMvc;

		@MockBean  // @WebMvcTest 里用 @MockBean 而非 @Mock
		private OrderService orderService;

		@Autowired
		private ObjectMapper objectMapper;

		@Test
		@DisplayName("POST /api/orders - 成功创建订单，返回 201")
		void createOrder_Returns201_WhenValid() throws Exception {
			// Arrange
			CreateOrderRequest request = new CreateOrderRequest(100L, "P001", 2);
			OrderDTO response = OrderDTO.builder().id(1L).status("PENDING").build();
			when(orderService.createOrder(any())).thenReturn(response);

			// Act & Assert
			mockMvc.perform(post("/api/orders")
					.contentType(MediaType.APPLICATION_JSON)
					.header("Authorization", "Bearer test-token")
					.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.data.id").value(1L))
				.andExpect(jsonPath("$.data.status").value("PENDING"));
		}

		@Test
		@DisplayName("POST /api/orders - 参数校验失败，返回 400")
		void createOrder_Returns400_WhenInvalidRequest() throws Exception {
			// 缺少必填字段
			mockMvc.perform(post("/api/orders")
					.contentType(MediaType.APPLICATION_JSON)
					.content("{}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value(40001));
		}
	}
	```

	---

	## 工作步骤

	1. 读取被测方法的代码（包括它的依赖关系）
	2. 识别所有依赖（需要 Mock 的对象）
	3. 分析方法的所有执行路径（正常、边界、异常）
	4. 生成完整测试类（包含 import、所有测试方法）
	5. 在测试类末尾注释"建议补充的测试场景"（覆盖率之外的边界）

	## 代码质量要求

	- 每个 `@Test` 方法名格式：`被测方法_场景描述_预期结果()`
	- 每个测试只断言一件事（Single Assertion Per Test）
	- `when(...).thenReturn(...)` 只 Mock **被调用到的方法**，不要过度 Mock
	- 不要在测试里写 `try-catch`（用 `assertThatThrownBy`）
	- 测试数据要有业务意义，不用 `"test"`、`1234` 这类无意义值
	- 如果被测方法有事务，在 `@Test` 里验证当出现异常时，之前的操作是否真的回滚了
	```
```