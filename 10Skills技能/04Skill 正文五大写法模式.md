![](../image_files/image_1784119343952_o1tskk.png)

description 负责触发，正文负责"教会 AI 怎么做"。正文写得好，AI 每次都给出高质量、一致性强的输出；写得差，效果和直接问差不多。

![](../image_files/image_1784119344306_j18j3b.png)

这节总结五种经过验证的写法模式，每种附完整示例，直接复制改改就能用。

---

![](../image_files/image_1784119344787_njhj7b.png)

## 模式一：模板型（Template Pattern）
![](../image_files/image_1784119345161_tk9krq.png)

**适合场景**：输出格式固定的任务（文档、报告、commit message、API 文档）

**核心思路**：给 AI 一个填空模板，它按模板格式输出，保证每次结果格式统一。

```plain
```markdown
---
name: spring-api-doc
description: >-
  扫描 Spring Boot Controller 生成标准 API 接口文档。
  Use when documenting APIs, generating swagger-style docs,
  or when user asks for API documentation, 接口文档, 接口说明.
---

# Spring API 接口文档生成

## 输出模板

对每个接口，严格按以下格式输出：

```
## [HTTP方法] [路径]

**功能**：[一句话描述]

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| xxx    | String | 是 | xxx |

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

**错误码**

| 错误码 | 说明 |
|--------|------|
| 400    | 参数缺失 |
| 401    | 未登录 |
| 403    | 无权限 |
```

## 注意事项
- 如果有 @PathVariable，在路径里用 `{xxx}` 表示
- 如果返回 PageResult，在响应示例里展示分页字段
- 鉴权接口在功能描述里注明"需要登录"
```
```



---

## 模式二：清单型（Checklist Pattern）
![](../image_files/image_1784119345718_69fdxc.png)

**适合场景**：审查类任务（代码审查、安全审计、配置检查）

**核心思路**：把审查维度列成清单，AI 逐条核对，不会漏项。

```plain
```markdown
---
name: sql-review
description: >-
  审查 SQL 语句的安全性和性能，检查注入风险、慢查询、索引缺失。
  Use when reviewing SQL queries, database code, or when user mentions
  SQL 审查, 慢查询, 索引优化, database performance.
---

# SQL 审查清单

## 安全问题（发现必须报告）

- [ ] **SQL 注入**：是否有字符串拼接 SQL？参数是否用了 `PreparedStatement` 或 `#{}` 占位符？
- [ ] **权限越界**：查询是否携带了 `user_id` 条件防止越权访问？
- [ ] **敏感字段**：是否 `SELECT *` 返回了密码、手机号等敏感字段？

## 性能问题（建议优化）

- [ ] **全表扫描**：WHERE 子句里的字段有没有索引？
- [ ] **N+1 查询**：循环里是否有 SQL 调用？能否改为 `IN` 查询或 JOIN？
- [ ] **大 OFFSET**：是否有 `LIMIT 1000 OFFSET 100000` 的深分页？建议改为游标分页
- [ ] **SELECT ***：是否返回了大字段（TEXT、BLOB）但实际用不到？

## 规范问题（酌情处理）

- [ ] **大小写规范**：SQL 关键字是否大写（SELECT, FROM, WHERE）？
- [ ] **表别名**：多表 JOIN 时是否用了有意义的别名？
- [ ] **注释**：复杂查询是否有说明注释？

## 输出格式

逐条报告，格式：
- **[问题级别] 问题描述**：具体位置和原因
  - 修改建议：具体改法
```
```



---

## 模式三：工作流型（Workflow Pattern）
![](../image_files/image_1784119346151_qbpyte.png)

**适合场景**：多步骤任务（调试、重构、功能实现）

**核心思路**：把任务拆成明确的步骤，AI 按顺序执行，不会跳步或顺序混乱。

```markdown
---
name: debug-assistant
description: >-
  系统性调试代码错误，分析异常堆栈、定位根因、提供修复方案。
  Use when user encounters errors, exceptions, bugs, NullPointerException,
  or when debugging code, 报错, 异常, 空指针, 报错信息.
---

# 代码调试助手

## 调试工作流

按以下顺序执行，不要跳步：

### Step 1：读取错误信息
- 提取异常类型（如 `NullPointerException`、`ClassCastException`）
- 找到异常发生的行号和方法名
- 识别异常链的根因（`Caused by:` 那行）

### Step 2：分析上下文
- 检查报错行前后的代码逻辑
- 确认涉及的变量在报错时的可能状态
- 检查是否有未处理的 null 值、类型不匹配、边界条件

### Step 3：定位根因
- 用一句话说明根本原因
- 格式：`根因：[xxx] 在 [yyy 场景下] 发生了 [zzz]`

### Step 4：给出修复方案
- 提供最小改动的修复代码
- 说明为什么这样改能解决问题

### Step 5：预防建议
- 指出类似问题的预防方式（加 null 检查、改用 Optional、加断言等）

## 如果信息不足

如果错误信息不完整，先询问：
1. 完整的异常堆栈
2. 触发这个错误的操作步骤
3. 相关的配置或输入数据
```

---

## 模式四：决策树型（Decision Tree Pattern）
![](../image_files/image_1784119346624_zzp3sv.png)

**适合场景**：需要根据不同情况给出不同建议的任务

**核心思路**：用条件分支告诉 AI 在不同情况下该怎么做，让输出更有针对性。

```markdown
---
name: git-commit-master
description: >-
  根据 git diff 生成符合 Conventional Commits 规范的 commit message。
  Use when user asks for commit message, wants to commit, mentions git commit,
  提交信息, commit, 提交代码.
---

# Git Commit Message 生成

## Conventional Commits 规范

格式：`type(scope): description`

## 类型判断规则

根据代码改动内容，选择对应类型：

**如果是新增功能**（新文件、新方法、新接口）→ `feat`
- 示例：`feat(user): 新增用户手机号绑定接口`

**如果是修复 Bug**（改了已有逻辑、修复了报错）→ `fix`
- 示例：`fix(auth): 修复 token 过期后未跳转登录页的问题`

**如果是重构**（改了实现但没改功能）→ `refactor`
- 示例：`refactor(order): 提取订单状态判断逻辑到独立方法`

**如果只改了注释、格式、文档**→ `docs` 或 `style`
- 示例：`docs(api): 补充用户接口的参数说明`

**如果改了测试代码**→ `test`
- 示例：`test(payment): 新增支付超时场景的单元测试`

**如果改了配置、依赖、构建脚本**→ `chore`
- 示例：`chore(deps): 升级 Spring Boot 到 3.2.0`

## scope 确定规则

- 从改动的文件路径提取模块名
- `UserService.java` → scope 是 `user`
- `OrderController.java` → scope 是 `order`
- 多个模块改动 → 省略 scope

## 输出要求

1. 给出 1 个最佳 commit message
2. 可选给出 2-3 个备选
3. 如果改动太大、包含多个不相关的改动，提示用户应该拆分提交
```

---

## 模式五：反馈循环型（Feedback Loop Pattern）
![](../image_files/image_1784119346647_te4r2m.png)

**适合场景**：需要迭代优化的任务（代码重构、文案润色、方案设计）

**核心思路**：每次输出后，主动问用户是否满意，根据反馈继续优化，形成循环。

```plain
```markdown
---
name: refactor-advisor
description: >-
  分析代码质量问题，提供重构建议，支持多轮迭代优化。
  Use when refactoring code, improving code quality, 重构, 代码优化,
  代码整洁, clean code, or asking for improvement suggestions.
---

# 重构顾问

## 工作流程

### 第一轮：快速扫描

先快速扫描代码，列出所有问题，按优先级排序：

```
高优先级（影响功能/性能/安全）
  1. [问题] → [建议改法]
  
中优先级（影响可维护性）
  2. [问题] → [建议改法]
  
低优先级（风格/习惯）
  3. [问题] → [建议改法]
```

### 第二轮：询问聚焦

问用户："你想先重构哪个部分？我来给出具体的代码实现。"

### 第三轮：给出重构代码

对用户选择的部分，给出：
- 重构前：原代码（标注问题）
- 重构后：改进代码（标注改进点）
- 一句话解释：为什么这样改更好

### 第四轮：确认并继续

重构完一个部分后，问："这个改法你觉得合适吗？需要调整吗？还有其他部分要重构吗？"

## 重构原则

- 每次只改一件事，不要一次大改
- 保持行为不变（功能相同，实现更好）
- 先改高风险问题，再改风格问题
```
```

---

## 五大模式速查表
![](../image_files/image_1784119347052_l21c44.png)

| 模式 | 适合任务 | 核心结构 |
| --- | --- | --- |
| 模板型 | 文档生成、格式化输出 | 给 AI 一个填空模板 |
| 清单型 | 审查、检查、验证 | 逐条核对清单 |
| 工作流型 | 调试、重构、实现 | 分步骤顺序执行 |
| 决策树型 | 判断、分类、选择 | 根据条件分支处理 |
| 反馈循环型 | 迭代优化、创作 | 输出→确认→继续 |


**组合使用**：复杂 Skill 可以组合多个模式，比如"清单型 + 工作流型"用于代码审查后自动生成修复代码。

![](../image_files/image_1784119347694_nd1kkv.png)
