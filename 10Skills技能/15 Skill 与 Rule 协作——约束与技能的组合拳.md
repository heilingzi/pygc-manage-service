![](../image_files/image_1784120739646_bqi95u.png)

很多人装了 Skill 之后，发现和 Rule 的关系有点模糊——两个都能"教 AI 怎么做"，到底什么时候用 Rule，什么时候用 Skill？

把这个搞清楚，AI 的行为才能又稳又准。

![](../image_files/image_1784120740016_8fh5y9.png)

---

## 一、核心区别回顾
![](../image_files/image_1784120740273_lz8vsv.png)

|  | Rule | Skill |
| --- | --- | --- |
| **生效时机** | 永远生效（每次对话都注入） | 按需触发（匹配到才加载） |
| **适合内容** | 所有输出都要遵守的约束 | 特定任务的操作指南 |
| **类比** | 公司制度手册 | 岗位操作手册 |
| **例子** | "所有代码用中文注释" | "代码审查按这个清单来" |


---

## 二、应该放 Rule 还是 Skill？
![](../image_files/image_1784120741383_1vky85.png)

**放 Rule 的判断标准**：

+ 这件事和任务类型无关，任何时候都应该遵守
+ 是"约束"而不是"操作流程"
+ 很短，几句话就说完

**放 Skill 的判断标准**：

+ 只在做特定任务的时候才有用
+ 包含步骤、模板、清单等"操作内容"
+ 内容较多，放 Rule 里会让 AI 的系统提示太臃肿

---

## 三、实际案例：代码审查
![](../image_files/image_1784120742086_q4jt9d.png)

**错误的做法**：把审查清单全放进 Rule

```markdown
# .cursor/rules/code-review.md（不应该这样）

你做代码审查时，检查 SQL 注入、XSS、权限绕过、
密码哈希、证书校验、依赖漏洞...（几百字的内容）
```

问题：Rule 是全局的，AI 每次对话都要处理这段内容，浪费上下文，也影响其他任务。

**正确的做法**：Rule 写约束，Skill 写流程

![](../image_files/image_1784120742271_e7x7jr.png)

```markdown
# .cursor/rules/code-style.md（放在 Rule）

所有代码只用中文写注释。
变量命名不能使用拼音，必须用英文。
```

```markdown
# .cursor/skills/java-security-review/SKILL.md（放在 Skill）

---
name: java-security-review
description: 审查 Java 代码安全漏洞...
---

# 安全审查清单
（几百字的具体内容）
```

这样，每次对话 AI 都遵守注释风格约束（Rule），只有在用户要求审查代码时才加载安全审查清单（Skill）。

---

## 四、Skill 和 Rule 的分工模型
一个完整的 AI 工作规范由两层组成：

```plain
┌─────────────────────────────────┐
│         Rule 层（全局约束）        │
│  - 语言风格（用中文）              │
│  - 输出格式（用 Markdown）         │
│  - 代码风格（变量命名、注释语言）   │
│  - 安全红线（不返回密码字段）       │
└──────────────┬──────────────────┘
               │ 任务触发时叠加
┌──────────────▼──────────────────┐
│         Skill 层（任务指南）       │
│  - 代码审查：按哪些维度审         │
│  - 文档生成：用什么模板           │
│  - 提交信息：遵守什么规范         │
│  - 重构建议：按哪些原则来         │
└─────────────────────────────────┘
```

两层叠加，AI 先遵守 Rule 的约束，再按 Skill 的指南执行任务。

---

## 五、团队实践：Rule + Skill 组合配置
![](../image_files/image_1784120742448_0w0oy3.png)

以下是一个 Java 后端团队的完整配置示例：

### Rule 配置（`.cursor/rules/`）
```markdown
# .cursor/rules/team-base.md

适用：所有文件

规范：
1. 代码注释必须用中文
2. 不要在代码注释里解释显而易见的事（如"// 创建对象"）
3. 日志级别：业务异常用 WARN，系统异常用 ERROR
4. 不要返回含有 password、salt、secretKey 字段的对象
```

```markdown
# .cursor/rules/java-style.md

适用：*.java 文件

规范：
1. 用 Lombok（@Data, @Builder, @RequiredArgsConstructor）减少样板代码
2. Service 方法参数超过 3 个，封装成 Request 对象
3. 不写空的 catch 块，至少要 log.error 并重新抛出
4. 不用 `new Date()`，用 `LocalDateTime`
```

### Skill 配置（`.cursor/skills/`）
```plain
.cursor/skills/
├── java-security-review/     ← 安全审查
├── spring-api-doc/           ← 接口文档
├── git-commit-master/        ← commit 信息
├── sql-optimizer/            ← SQL 优化
└── unit-test-generator/      ← 单测生成
```

### 工作效果
+ AI 每次输出代码：自动遵守注释风格、日志规范（Rule 生效）
+ 用户说"帮我看一下这段代码"：触发 java-security-review（Skill 生效）
+ 两者叠加：审查报告用中文写，符合团队规范，又按清单逐项检查

---

## 六、常见错误用法
### 错误 1：把 Skill 当 Rule 用
![](../image_files/image_1784120742464_smusom.png)

```markdown
# .cursor/rules/everything.md（）

你做代码审查时检查以下内容...（长篇大论）
你生成 commit message 时遵守以下规范...（长篇大论）
你生成文档时使用以下模板...（长篇大论）
```

后果：Rule 太长，AI 每次对话都要处理海量无关内容，系统提示溢出，AI 容易忘记约束。

### 错误 2：把 Rule 当 Skill 用（不写 Rule）
只装了一堆 Skill，但没有任何 Rule，导致 AI 的基础行为不一致——有时候用英文注释，有时候用中文；有时候返回密码字段，有时候不返回。

### 正确做法
![](../image_files/image_1784120742498_8zllle.png)

+ **Rule**：少而精，只写跨任务都要遵守的约束，总字数控制在 500 字以内
+ **Skill**：按任务拆分，每个 Skill 专注一类任务，内容可以很详细

---

## 七、一张图总结
![](../image_files/image_1784120742514_odp6ze.png)

```plain
需要教 AI 做某件事？
         │
         ├─ 这件事任何时候都要遵守？→ 放 Rule
         │   例：所有代码用中文注释
         │
         └─ 这件事只在特定任务时需要？→ 放 Skill
             例：代码审查时按安全清单来
                 生成文档时用这个模板
                 写 commit 时用这个规范
```
