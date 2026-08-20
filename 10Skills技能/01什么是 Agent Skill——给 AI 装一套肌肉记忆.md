![](../image_files/image_1784119243375_vw842o.png)

你有没有发现一个规律：每次让 AI 做代码审查，都要重新解释一遍"按我们团队的规范来"；每次让 AI 生成 commit message，都要重新说"用 Conventional Commits 格式"。

![](../image_files/image_1784119243874_qcm21w.png)

同样的事，说了一遍又一遍。

**Agent Skill 就是解决这个问题的**——把你说过的最好的那段话固化下来，变成 AI 永久拥有的能力，以后自动触发，不用再重复说。

![](../image_files/image_1784119244226_hi502w.png)

---

## 一、三个概念的区别
![](../image_files/image_1784119244582_a2st9k.png)

新手最容易把 Skill、Prompt、Rule 混在一起。鸡哥把区别说清楚：

|  | Prompt | Rule | Skill |
| --- | --- | --- | --- |
| **存在形式** | 对话里临时说的 | `.cursor/rules/` 文件 | `.cursor/skills/` 目录 |
| **生效范围** | 当次对话 | 全局持续生效 | 按需触发 |
| **触发方式** | 手动输入 | 自动注入 | 对话匹配触发 |
| **适合场景** | 一次性任务 | 约束 AI 默认行为 | 特定任务流程 |
| **类比** | 临时交代 | 公司规章制度 | 员工培训手册 |


**一句话总结**：

+ Rule 是"AI 的行为准则"——永远生效，约束它的一切输出
+ Skill 是"AI 的专项技能"——用到时才触发，教它做特定任务
+ Prompt 是"临时吩咐"——说完就忘

---

## 二、Skill 的文件结构
每个 Skill 是一个目录，核心是 `SKILL.md` 文件：

![](../image_files/image_1784119245039_yr88f8.png)

```plain
~/.cursor/skills/
└── java-code-review/
    ├── SKILL.md          ← 必须有，AI 读这个学技能
    ├── reference.md      ← 可选，详细参考资料
    ├── examples.md       ← 可选，示例
    └── scripts/          ← 可选，辅助脚本
        └── check.sh
```

`SKILL.md` 的格式固定，分两部分：

```markdown
---
name: java-code-review
description: 按 Java 企业级规范审查代码，检查安全、性能、可读性。Use when reviewing Java code, Spring Boot controllers, or when user asks for code review.
---

# Java 代码审查

## 审查清单

- [ ] 是否有 SQL 注入风险
- [ ] 是否有空指针隐患
...
```

+ `---` 之间是 YAML frontmatter，告诉系统这个 Skill 叫什么、什么时候用
+ 下面是正文，就是你要教给 AI 的内容

---

## 三、两种存放位置
![](../image_files/image_1784119245061_ifpbfo.png)

**Cursor**

```plain
个人 Skill：~/.cursor/skills/skill-name/
项目 Skill：.cursor/skills/skill-name/（在项目根目录里）
```

**Claude Code**

```plain
个人 Skill：~/.claude/skills/skill-name/
项目 Skill：.claude/skills/skill-name/（在项目根目录里）
```

两者只是软件不同，目录前缀从 `.cursor` 换成 `.claude`，其他规则（文件结构、YAML 格式、触发方式、个人/项目区别）完全一致。

|  | 个人 Skill | 项目 Skill |
| --- | --- | --- |
| **作用范围** | 你自己所有项目 | 只对这个项目有效 |
| **能否共享** | 不能（只在你本机） | 可以（提交到 Git） |
| **适合放什么** | 你的个人工作习惯 | 团队统一的开发规范 |


---

## 四、Skill 的触发机制
![](../image_files/image_1784119245081_way3uz.png)

AI 读取所有 Skill 的 `description` 字段，根据你说的话判断要不要用某个 Skill。

你说："帮我看一下这段代码有没有问题" → AI 匹配到 `java-code-review` 的 description → 自动读取 SKILL.md → 按里面的规范审查

**description 是 Skill 的灵魂**，写好了 AI 每次都能精准触发，写差了 AI 永远找不到它。下一节专门讲怎么写。

---

## 五、为什么值得花时间写 Skill
![](../image_files/image_1784119245112_xoahh6.png)

一次写好，永久受益：

+ 今天写了一个 `java-code-review` Skill，从此每次让 AI 审查代码都按你的标准来
+ 团队写了一个 `spring-api-doc` Skill，所有人生成的 API 文档格式统一
+ 积累 20 个 Skill 之后，你的 AI 相当于一个了解所有团队规范的资深同事

**Skill 库就是你的知识资产**，可以带着走，换项目直接复用。
