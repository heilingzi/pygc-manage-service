![](../image_files/image_1784119319207_bd3boh.png)

Skill 写得再好，AI 找不到就是白写。

AI 触发 Skill 的唯一依据是 `description` 字段。它相当于 Skill 的"标签"，AI 拿你说的话去对比所有 Skill 的 description，匹配度最高的就触发。

description 写差了，会出现两种情况：

+ **AI 不触发**：你让它审查代码，它直接给了个粗糙的回答，没用 Skill
+ **AI 触发错了**：触发了不该触发的 Skill，答非所问

![](../image_files/image_1784119319514_hubjil.png)

---

## 一、description 三要素
![](../image_files/image_1784119320173_to82c0.png)

一个好的 description 必须包含三个部分：

```plain
WHAT（做什么）+ WHEN（何时触发）+ 关键词（触发词汇）
```

**公式模板**：

```plain
[具体能力描述]。Use when [触发场景1], [触发场景2], or when user [asks for/mentions/wants] [关键词].
```

**示例**：

```yaml
description: >-
  按 Java 企业级规范审查代码，检查安全漏洞（SQL注入、权限绕过）、
  性能问题（N+1查询、缺失索引）、代码可读性（命名、注释、复杂度）。
  Use when reviewing Java code, Spring Boot controllers, service layer,
  DAO layer, or when user asks for code review, PR review, bug analysis.
```

---

## 二、10 个好坏对比
![](../image_files/image_1784119320624_azhmi7.png)

### 坏的写法
```yaml
# 1. 太模糊，没有触发词
description: "帮助用户处理代码相关的问题"

# 2. 只写了做什么，没写何时触发
description: "审查 Java 代码的质量"

# 3. 用第一人称（description 会被注入 system prompt，要用第三人称）
description: "我可以帮你审查 Java 代码"

# 4. 没有关键词，AI 匹配不到
description: "代码质量检查工具"

# 5. 太长太散，重点不突出
description: "这个技能可以帮助开发者检查他们的 Java 代码，包括但不限于检查代码的安全性、性能、可读性、命名规范、注释质量、设计模式、架构合理性等各种方面的问题，适用于各种规模的 Java 项目"
```

### 好的写法
```yaml
# 1. 具体说明能力 + 明确触发场景
description: >-
  Review Java/Spring Boot code for security vulnerabilities, performance issues,
  and code quality. Use when reviewing Java files, controllers, services, or
  when user asks for code review, PR review, or security audit.

# 2. 包含中英文关键词（用户可能用中文问）
description: >-
  按企业级 Java 规范审查代码安全、性能、可读性。
  Use when reviewing Java code, Spring Boot, or when user mentions
  代码审查、代码质量、安全检查、PR review.

# 3. commit message 生成，关键词非常具体
description: >-
  Generate conventional commit messages by analyzing git diff output.
  Use when user asks for commit message, wants to commit code,
  mentions git commit, or asks how to describe their changes.

# 4. SQL 优化，包含触发场景
description: >-
  分析 SQL 查询性能，识别慢查询原因，提供索引建议和查询重写方案。
  Use when user pastes SQL queries, mentions slow query, database performance,
  索引优化, 慢 SQL, or asks to optimize database queries.

# 5. 接口文档，包含文件类型
description: >-
  扫描 Spring Boot Controller 生成标准 API 文档（Markdown/OpenAPI 格式）。
  Use when user wants API documentation, swagger docs, interface docs,
  or when working with @RestController, @GetMapping, @PostMapping files.
```

---

## 三、中英文关键词都要写
![](../image_files/image_1784119320640_zob3g2.png)

中国开发者用中文 Cursor 的时候，description 里如果只有英文，触发率会下降。

**推荐写法**：核心描述用中文，触发词中英文都写：

```yaml
description: >-
  为 Java 方法生成完整的单元测试，使用 JUnit5 + Mockito 框架。
  Use when user asks for unit tests, test cases, 单测, 测试用例,
  or when working with @Service, @Component classes that need testing.
```

---

## 四、多个 Skill 的 description 要有区分度
![](../image_files/image_1784119320658_uynm79.png)

如果你装了多个 Skill，它们的 description 不能太相似，否则 AI 经常触发错。

**有冲突的写法**：

```yaml
# Skill A
description: "帮助分析和优化代码"

# Skill B  
description: "检查代码问题并提供建议"
```

这两个几乎一样，AI 不知道该用哪个。

**有区分度的写法**：

```yaml
# Skill A：专门做安全审查
description: >-
  检查 Java 代码安全漏洞：SQL 注入、XSS、权限绕过、敏感信息泄露。
  Use when security audit, 安全审查, vulnerability check, penetration test.

# Skill B：专门做性能优化
description: >-
  分析 Java 代码性能瓶颈：N+1 查询、内存泄漏、线程安全、缓存策略。
  Use when performance optimization, 性能优化, slow response, 慢查询.
```

---

## 五、description 长度建议
+ 最短：30 字以上，太短了 AI 匹配不精准
+ 最长：不超过 500 字（系统限制 1024 字，但太长浪费上下文）
+ 最佳：80-150 字，包含 WHAT + WHEN + 5-10 个关键词

![](../image_files/image_1784119320671_36mgl0.png)

---

## 六、快速检验：三个问题
写完 description 后，问自己三个问题：

1. **我是第三人称描述的吗？**（不能有"我"、"你"）
2. **我说清楚"什么时候用"了吗？**（有 "Use when..." 吗）
3. **有 5 个以上的触发关键词吗？**（包含用户可能说的各种表达方式）

三个都是"是"，description 就算合格了。

![](../image_files/image_1784119320696_295jy6.png)
