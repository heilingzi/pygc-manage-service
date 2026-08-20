将下面 `markdown` 块内的完整内容复制到 `~/.cursor/skills/java-security-review/SKILL.md`，重启 Cursor 生效。

触发方式：说"帮我做安全审查"、"看一下有没有安全漏洞"、"security audit" 等均可自动触发；也可 `@java-security-review` 强制触发。
```

	```markdown
	---
	name: java-security-review
	description: >-
	  对 Java/Spring Boot 代码做全面安全审查，覆盖 OWASP Top 10 中与 Java 后端相关的所有风险：
	  SQL 注入、XSS、权限绕过、越权访问、敏感信息泄露、硬编码密钥、弱加密、不安全反序列化、
	  CSRF、路径遍历、SSRF、依赖漏洞。输出分级报告并提供修复代码。
	  Use when security audit, 安全审查, 安全检查, vulnerability check, penetration test,
	  代码安全, reviewing Java controllers, services, DAO, filters, interceptors.
	---

	# Java 代码安全审查

	## 审查范围

	拿到代码后，按以下顺序逐一排查，不得跳过任何一类。

	---

	## 一、SQL 注入（Critical）

	### 检查点

	**MyBatis**
	- `${}` 是字符串直接拼接，存在注入风险；`#{}` 是参数化查询，安全
	- 动态 ORDER BY / 列名无法用 `#{}`，必须用白名单校验

	```java
	// 危险：${}直接拼接
	@Select("SELECT * FROM user WHERE username='${name}'")
	User findByName(String name);

	// 安全：#{}参数化
	@Select("SELECT * FROM user WHERE username=#{name}")
	User findByName(@Param("name") String name);

	// 动态列名：白名单校验
	private static final Set<String> ALLOWED_COLUMNS = Set.of("username","email","created_at");
	public List<User> sort(String column) {
		if (!ALLOWED_COLUMNS.contains(column)) {
			throw new IllegalArgumentException("非法排序字段: " + column);
		}
		// 再传入SQL
	}
	```

	**JDBC / JPA 原生查询**
	- 字符串拼接 SQL：危险
	- `setParameter` / `:param`：安全

	```java
	// 危险
	String sql = "SELECT * FROM user WHERE id=" + id;
	Statement stmt = conn.createStatement();

	// 安全
	String sql = "SELECT * FROM user WHERE id=?";
	PreparedStatement ps = conn.prepareStatement(sql);
	ps.setLong(1, id);
	```

	### 判定标准
	- 存在任何 `${}` 用于外部输入 → **高危**
	- 存在字符串拼接 SQL → **高危**
	- 动态列名/表名未做白名单 → **高危**

	---

	## 二、越权访问（Critical）

	### 检查点

	数据查询是否绑定当前登录用户的 ID，防止 A 用户查询 B 用户的数据。

	```java
	// 危险：仅凭 orderId 查询，任何登录用户都能查
	public Order getOrder(Long orderId) {
		return orderRepository.findById(orderId).orElseThrow();
	}

	// 安全：绑定当前用户
	public Order getOrder(Long orderId) {
		Long currentUserId = SecurityContextHolder.getContext()
			.getAuthentication().getPrincipal().getId();
		return orderRepository.findByIdAndUserId(orderId, currentUserId)
			.orElseThrow(() -> new AccessDeniedException("无权访问该订单"));
	}
	```

	**批量接口的越权**
	```java
	// 危险：ids 里可能混入他人数据
	public List<Order> batchGet(List<Long> ids) {
		return orderRepository.findAllById(ids);
	}

	// 安全：过滤出属于当前用户的
	public List<Order> batchGet(List<Long> ids) {
		Long uid = currentUserId();
		return orderRepository.findAllByIdInAndUserId(ids, uid);
	}
	```

	### 判定标准
	- 查询/修改/删除接口未校验数据归属 → **高危**
	- 管理员接口未校验角色（缺少 `@PreAuthorize`）→ **高危**

	---

	## 三、敏感信息泄露（High）

	### 检查点

	**接口响应**
	```java
	// 危险：直接返回 User 实体，包含 password、salt
	@GetMapping("/users/{id}")
	public User getUser(@PathVariable Long id) {
		return userService.findById(id);
	}

	// 安全：返回 DTO，只暴露必要字段
	@GetMapping("/users/{id}")
	public UserDTO getUser(@PathVariable Long id) {
		return userService.findById(id).toDTO();
	}
	```

	**日志**
	```java
	// 危险：日志打印了密码
	log.info("用户登录: username={}, password={}", username, password);

	// 安全：只打印脱敏信息
	log.info("用户登录: username={}", username);

	// 手机号/身份证脱敏
	String masked = phone.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
	```

	**异常响应**
	```java
	// 危险：把底层异常直接返回给前端，暴露表结构
	throw new RuntimeException(e.getMessage());  // 可能含 SQL、路径信息

	// 安全：统一异常处理，只返回业务错误码
	@RestControllerAdvice
	public class GlobalExceptionHandler {
		@ExceptionHandler(Exception.class)
		public Result handleException(Exception e) {
			log.error("系统异常", e);  // 详细日志写后端
			return Result.fail("系统繁忙，请稍后重试");  // 前端只看到友好提示
		}
	}
	```

	### 判定标准
	- 实体类直接作为接口返回值（含密码等敏感字段）→ **高危**
	- 日志打印明文密码、完整手机号、银行卡号 → **高危**
	- 异常栈直接返回前端 → **中危**

	---

	## 四、硬编码密钥（High）

	### 检查点

	```java
	// 危险：密钥硬编码在源码里
	private static final String JWT_SECRET = "my-secret-key-123456";
	private static final String AES_KEY = "1234567890abcdef";

	// 危险：数据库密码写在代码里
	String url = "jdbc:mysql://localhost:3306/db?user=root&password=root123";

	// 安全：从环境变量或配置中心读
	@Value("${jwt.secret}")
	private String jwtSecret;

	// application.yml（不提交密码的值，用占位符）
	jwt:
	  secret: ${JWT_SECRET}  # 由运维在环境变量里设置
	```

	**检查文件范围**：`.java`、`.yml`、`.properties`、`.xml`，以及测试目录下的配置。

	### 判定标准
	- 生产环境密钥硬编码在代码里 → **高危**
	- 测试用的临时 key 硬编码但和生产相同 → **高危**

	---

	## 五、身份认证与会话安全（High）

	### 检查点

	**JWT**
	```java
	// 危险：使用弱算法或无验证
	// 危险：未校验 token 是否过期
	// 危险：secret 太短（< 256 bit）

	// 安全：验证签名 + 过期时间 + 标准字段
	Claims claims = Jwts.parserBuilder()
		.setSigningKey(Keys.hmacShaKeyFor(secret.getBytes()))
		.build()
		.parseClaimsJws(token)  // 自动验证签名和过期
		.getBody();
	```

	**密码存储**
	```java
	// 危险：MD5、SHA1 存储密码（可彩虹表破解）
	String hashed = DigestUtils.md5Hex(password);

	// 安全：BCrypt（自带 salt，慢哈希）
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder(12);  // cost factor 12
	}
	String hashed = passwordEncoder.encode(rawPassword);
	boolean matches = passwordEncoder.matches(rawPassword, hashed);
	```

	### 判定标准
	- 使用 MD5/SHA1 存储密码 → **高危**
	- JWT secret 小于 32 字节 → **高危**
	- Token 未校验过期时间 → **高危**

	---

	## 六、SSRF（Server-Side Request Forgery）（High）

	### 检查点

	```java
	// 危险：用户控制了 URL，可以探测内网
	@GetMapping("/fetch")
	public String fetch(@RequestParam String url) {
		return restTemplate.getForObject(url, String.class);
	}

	// 安全：白名单域名校验
	private static final List<String> ALLOWED_HOSTS = List.of("api.trusted.com", "cdn.trusted.com");

	@GetMapping("/fetch")
	public String fetch(@RequestParam String url) {
		URI uri = URI.create(url);
		if (!ALLOWED_HOSTS.contains(uri.getHost())) {
			throw new IllegalArgumentException("不允许的域名: " + uri.getHost());
		}
		return restTemplate.getForObject(url, String.class);
	}
	```

	### 判定标准
	- 用户传入 URL 直接发起 HTTP 请求，无白名单校验 → **高危**

	---

	## 七、弱加密与随机数（Medium）

	### 检查点

	```java
	// 危险：MD5 / SHA1 用于数据完整性校验（可碰撞）
	MessageDigest.getInstance("MD5")

	// 安全：SHA-256 及以上
	MessageDigest.getInstance("SHA-256")

	// 危险：ECB 模式（相同明文加密出相同密文，可分析）
	Cipher.getInstance("AES/ECB/PKCS5Padding")

	// 安全：CBC 或 GCM 模式
	Cipher.getInstance("AES/GCM/NoPadding")

	// 危险：Random（可预测）用于安全场景（token、验证码）
	new Random().nextInt(900000) + 100000

	// 安全：SecureRandom
	new SecureRandom().nextInt(900000) + 100000
	```

	---

	## 八、不安全反序列化（Medium）

	### 检查点

	```java
	// 危险：ObjectInputStream 反序列化来自外部的数据
	ObjectInputStream ois = new ObjectInputStream(request.getInputStream());
	Object obj = ois.readObject();

	// 危险：Jackson 开启了多态类型（可RCE）
	ObjectMapper mapper = new ObjectMapper();
	mapper.enableDefaultTyping();  // 高危！禁止使用

	// 安全：明确指定反序列化目标类型
	UserDTO dto = mapper.readValue(json, UserDTO.class);
	```

	---

	## 九、路径遍历（Medium）

	### 检查点

	```java
	// 危险：用户控制文件路径
	@GetMapping("/download")
	public ResponseEntity<Resource> download(@RequestParam String filename) {
		File file = new File("/data/uploads/" + filename);
		// filename = "../../etc/passwd" 可以读任意文件
	}

	// 安全：规范化路径后校验是否在允许目录内
	@GetMapping("/download")
	public ResponseEntity<Resource> download(@RequestParam String filename) {
		Path uploadDir = Paths.get("/data/uploads").toRealPath();
		Path filePath = uploadDir.resolve(filename).normalize();
		if (!filePath.startsWith(uploadDir)) {
			throw new SecurityException("非法文件路径");
		}
		Resource resource = new FileSystemResource(filePath);
		return ResponseEntity.ok(resource);
	}
	```

	---

	## 十、CSRF（Low - 视场景而定）

	### 检查点

	- Spring Security 默认开启 CSRF 保护；若显式 `csrf().disable()`，需确认接口是否为纯 API（前后端分离 + JWT 鉴权则可关闭）
	- 传统 Session + Cookie 认证的表单提交接口：必须保留 CSRF 保护

	---

	## 输出格式（严格遵守）

	审查完毕后，按以下结构输出报告：

	```
	## Java 安全审查报告

	**被审查文件**：[文件名]
	**审查时间**：[当前日期]

	---

	### 高危问题（必须修复后才能上线）

	#### [编号]. [漏洞类型] — [风险描述]

	**位置**：`类名.java` 第 XX 行，方法 `methodName()`

	**问题代码**：
	```java
	// 有问题的代码片段
	```

	**风险**：[具体说明攻击者如何利用此漏洞，造成什么危害]

	**修复方案**：
	```java
	// 修复后的代码
	```

	---

	### 中危问题（建议在本次迭代修复）

	[格式同上]

	---

	### 低危问题（可计划修复）

	[格式同上]

	---

	### 无问题项

	以下安全项已检查，未发现问题：
	- SQL 注入：[通过]
	- 越权访问：[通过]
	- ...

	---

	### 总结

	| 级别 | 数量 |
	|------|------|
	| 高危 | X |
	| 中危 | X |
	| 低危 | X |

	**结论**：[通过 / 修复后再审 / 高危必须修复]
	```

	## 审查注意事项

	1. 如果代码片段不完整（如缺少 import、缺少上下文），**主动询问**补充后再审查，不能臆测
	2. 每个问题必须给出具体的修复代码，不能只说"需要修复"
	3. 如果发现同一类问题在多处出现，列出所有出现位置，不能只报告一处
	4. 不要把"可能有问题"的当作"确定有问题"报告；如果不确定，标注"需人工确认"
	```

```
