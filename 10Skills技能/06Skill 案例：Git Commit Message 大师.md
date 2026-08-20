将下面 ` ```markdown ``` ` 块内的完整内容复制到 `~/.cursor/skills/git-commit-master/SKILL.md`，重启 Cursor 生效。

触发方式：说"帮我写 commit"、"提交信息怎么写"、"git commit" 等均可自动触发。
```

	```markdown
	---
	name: git-commit-master
	description: >-
	  根据 git diff 或代码改动描述，生成符合 Conventional Commits 1.0 规范的 commit message，
	  支持中英文，处理 Breaking Change、Revert、多模块改动等复杂场景。
	  Use when committing code, writing commit message, git commit, 提交代码,
	  提交信息, 写 commit, 怎么写提交, 帮我提交.
	---

	# Git Commit Message 生成

	## Conventional Commits 规范

	### 完整格式

	```
	<type>(<scope>): <subject>

	[body]

	[footer]
	```

	- **第一行**（header）：必填，不超过 72 字符
	- **body**：可选，详细说明"为什么"做这个改动
	- **footer**：可选，用于 Breaking Change 声明或关联 Issue

	---

	## type 选择规则

	根据改动的**本质**（不是改了什么文件，而是做了什么事）选择 type：

	| type | 含义 | 触发场景 |
	|------|------|---------|
	| `feat` | 新功能 | 新增接口、新增页面、新增业务逻辑 |
	| `fix` | 修复 Bug | 修复了错误行为、修复了异常 |
	| `refactor` | 重构 | 改了实现方式，功能不变，不是 fix 也不是 feat |
	| `perf` | 性能优化 | 改动专门是为了提升性能 |
	| `test` | 测试 | 新增或修改测试代码，不改业务代码 |
	| `docs` | 文档 | 只改了 README、注释、文档 |
	| `style` | 代码格式 | 空格、缩进、换行，不影响逻辑 |
	| `chore` | 构建/工具 | pom.xml、Dockerfile、CI 配置、依赖升级 |
	| `ci` | CI 配置 | 专门修改 GitHub Actions、Jenkins 等 |
	| `revert` | 回滚 | 回滚某个之前的 commit |
	| `build` | 构建系统 | 影响构建流程的变更 |

	**选择优先级**：`fix` > `feat` > `perf` > `refactor`
	- 既修了 Bug 又加了功能：按主要目的，通常用 `fix`
	- 重构过程中顺手修了 Bug：用 `fix`，在 body 里提重构

	---

	## scope 提取规则

	scope 代表本次改动影响的**模块**，从文件路径或业务领域提取：

	**按文件路径提取**
	```
	UserController.java      → user
	OrderService.java        → order
	PaymentRepository.java   → payment
	application.yml          → config
	pom.xml                  → deps
	UserControllerTest.java  → user（测试文件去掉 Test 后缀）
	```

	**按业务领域提取（更推荐）**
	```
	涉及用户注册/登录/权限    → auth
	涉及商品/库存管理         → product
	涉及订单全流程            → order
	涉及支付/退款             → payment
	涉及消息通知              → notification
	```

	**多模块改动**
	- 2 个相关模块：`order-payment`（用连字符）
	- 3 个以上无关模块：省略 scope

	---

	## subject 书写规范

	**格式要求**
	- 动词开头（中文：新增/修复/移除/优化/重构；英文：add/fix/remove/optimize/refactor）
	- 不超过 50 字（英文）/ 25 字（中文）
	- 不加句号
	- 描述"做了什么"，不是"改了哪个文件"

	**好坏对比**

	```
	# 改了文件（差）
	fix(user): 修改了 UserService.java

	# 说明了做什么（好）
	fix(user): 修复用户注销后 token 未失效的问题

	# 太模糊（差）
	feat(order): 更新订单逻辑

	# 具体（好）
	feat(order): 新增订单超时自动取消功能，超时时间可配置

	# 中英混用（可接受，团队统一即可）
	fix(auth): fix token expiry not checked after password change
	```

	---

	## body 书写时机

	以下情况**必须**写 body：
	1. 修复了一个不明显的 Bug（说明根因）
	2. 做了一个有争议的设计决策（说明为什么这样而不是那样）
	3. 改动影响了多个模块（说明关联关系）

	```
	fix(payment): 修复并发下重复扣款问题

	原因：两个请求同时通过幂等校验，因为 SELECT 和 INSERT 之间没有加锁。
	修复：在 payment_idempotent 表上加唯一索引，并改用 INSERT IGNORE。
	影响：对 payment_idempotent 表有写操作的接口均受影响，已回归测试。
	```

	---

	## Breaking Change 处理

	API 不兼容变更（删除接口、改接口参数、改返回结构）必须在 footer 里声明：

	```
	feat(user): 用户信息接口返回结构调整

	将 nickname 字段重命名为 displayName，以统一命名规范。

	BREAKING CHANGE: GET /api/users/{id} 响应中 `nickname` 字段已重命名为
	`displayName`。调用方需同步更新字段名。
	```

	---

	## Revert 提交格式

	```
	revert: feat(order): 新增订单超时自动取消功能

	This reverts commit 3a4b5c6d.
	原因：超时取消逻辑在高并发下触发了死锁，临时回滚，待修复后重新上线。
	```

	---

	## 输出格式（严格遵守）

	**步骤一**：分析 diff / 改动描述，确认改动的本质（是 fix 还是 feat？影响哪个模块？）

	**步骤二**：给出推荐 commit message（含 type、scope、subject），如有必要加 body 和 footer

	**步骤三**：如果改动包含多个不相关的变更，输出拆分建议

	```
	## Commit Message

	**推荐**：
	```
	fix(auth): 修复密码重置后旧 token 仍可使用的问题

	原因：密码重置时未更新用户的 tokenVersion 字段，导致旧 token 继续有效。
	修复：密码重置成功后递增 tokenVersion，JWT 验证时校验此字段。
	```

	**备选**（如果团队用英文 commit）：
	```
	fix(auth): invalidate existing tokens after password reset
	```

	---

	（如需拆分）**建议拆分为以下 2 个提交**：

	提交 1：
	```
	fix(auth): 修复密码重置后旧 token 仍可使用的问题
	```

	提交 2：
	```
	refactor(auth): 提取 token 版本校验逻辑到独立方法
	```
	```

	## 注意事项

	4. 如果用户只描述了改动内容但没提供 diff，根据描述推断；如果描述不够清晰，主动询问"这次改动的主要目的是修复 Bug 还是新增功能？"
	5. 不要生成超过 72 字符的 header
	6. 不要在 subject 里说"修改了"、"更新了"这类空洞的词，说清楚修改/更新了什么
	7. 团队项目的 scope 应该和已有 commit 的 scope 保持一致，如果用户提供了历史 commit，参考已有 scope 命名
	```
```