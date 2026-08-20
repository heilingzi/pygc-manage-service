![](../image_files/image_1784120763972_m556of.png)

Skill 装好了但 AI 好像没用它，或者用了但效果很差——这是新手最常遇到的问题。

这节系统梳理所有可能的问题和排查方法。

---

## 一、快速排查流程
![](../image_files/image_1784120764244_drzhqm.png)

遇到问题先跑一遍这个检查表：

```plain
□ 1. SKILL.md 文件在正确的位置吗？
□ 2. 文件名是否精确是 SKILL.md（大小写正确）？
□ 3. description 字段有没有写？
□ 4. YAML frontmatter 格式是否正确（--- 开头和结尾）？
□ 5. 重启 Cursor 了吗？
□ 6. 如果是项目 Skill，当前打开的是这个项目吗？
```

五个基础检查通过后，再看具体症状。

---

## 二、症状一：AI 完全不触发 Skill
![](../image_files/image_1784120764525_6qtqkb.png)

**表现**：说了让 AI 审查代码，它就直接回答了，没有加载 SKILL.md 的内容。

### 排查 1：文件路径是否正确
```bash
# 个人 Skill
ls ~/.cursor/skills/java-code-review/SKILL.md

# 项目 Skill
ls .cursor/skills/java-code-review/SKILL.md
```

常见错误：

+ 目录名写错了（大小写、拼写）
+ 文件名写成了 `skill.md`（小写）
+ 路径多了一层目录（`~/.cursor/skills/java/java-code-review/SKILL.md`）

### 排查 2：YAML 格式是否正确
正确格式：

```markdown
---
name: java-code-review
description: 审查 Java 代码...
---

正文内容...
```

常见错误：

```markdown
# 没有 --- 包裹
name: java-code-review
description: 审查 Java 代码...

# 用了 # 注释而不是 YAML 字段
# name: java-code-review
# description: 审查 Java 代码...

# frontmatter 和正文之间没有空行
---
name: java-code-review
---
# 正文...（缺少空行也可能导致解析问题）
```

### 排查 3：description 里的关键词和你说的话是否匹配
如果 description 里写的是 `code review`，但你说的是"帮我看一下代码"，AI 可能匹配不上。

**修复方法**：在 description 里加上用户实际可能说的各种表达方式：

```yaml
description: >-
  审查 Java 代码安全和性能问题。
  Use when reviewing Java code, Spring Boot code, 代码审查, 看代码,
  code review, 帮我看看, 有没有问题, security audit, 安全检查.
```

### 排查 4：是否重启了 Cursor
Cursor 在启动时加载 Skill，修改 SKILL.md 后必须重启才生效。

---

## 三、症状二：AI 触发了 Skill 但输出和预期不符
![](../image_files/image_1784120764870_t4q6ae.png)

**表现**：能看到 SKILL.md 被引用，但 AI 的输出没按 Skill 里的要求来。

### 排查 1：正文内容是否足够清晰
AI 不是机器人，它会"理解"你的意思，而不是逐字执行。如果描述模糊，AI 会自己解读。

**模糊的写法**（AI 容易忽略）：

```markdown
## 要求
- 检查代码质量
- 注意安全问题
- 给出建议
```

**清晰的写法**（AI 会更严格遵守）：

```markdown
## 输出格式（必须严格遵守）

逐条列出问题，每条用以下格式：

**[问题级别]** 位置：`文件名:行号`
- 问题：具体描述
- 修复：代码示例

最后输出汇总表：
| 级别 | 数量 |
|------|------|
| 高危 | X |
| 中危 | X |
```

### 排查 2：正文是否太长太乱
Skill 太长，AI 可能只读了一部分。建议：

+ 把最重要的内容放在 SKILL.md 最前面
+ 把次要的参考内容放到 `reference.md` 等辅助文件里
+ 核心指令用 `**加粗**` 或 `## 大标题` 突出

### 排查 3：Rule 和 Skill 是否有冲突
![](../image_files/image_1784120765374_43e29h.png)

如果 Rule 里的某个约束和 Skill 里的要求矛盾，AI 通常优先遵守 Rule。

比如 Rule 里说"输出要简短"，Skill 里说"要详细列出每个问题"，AI 可能最终输出一个不够详细的结果。

**修复方法**：检查 Rule 是否有和 Skill 冲突的约束，二者保持一致。

---

## 四、症状三：有时触发有时不触发（不稳定）
![](../image_files/image_1784120765669_7rinro.png)

**表现**：同样的话，有时候 AI 用了 Skill，有时候没用。

### 原因：description 匹配是模糊的
AI 不是规则引擎，是概率匹配。你说的话越接近 description 里的关键词，触发概率越高。

![](../image_files/image_1784120766119_fgt9wo.png)

### 修复方法 1：用 `@skill名称` 强制触发
```plain
@java-code-review 帮我看一下这段代码
```

这样 100% 触发，不依赖 AI 的判断。

### 修复方法 2：优化 description
把用户实际说过的那些不触发的话，也加进 description：

```yaml
description: >-
  Use when reviewing Java code, 看代码, 帮我看, 检查一下, 有没有问题,
  看看这段代码, 分析代码, 代码分析.
```

### 修复方法 3：检查是否有其他 Skill 的 description 与之重叠
如果两个 Skill 的 description 很相似，AI 可能触发了错误的那个。

```bash
# 对比所有 Skill 的 description
grep -r "description:" ~/.cursor/skills/
```

找出有重叠的，修改 description 提高区分度。

---

## 五、症状四：Skill 加载了但 AI 在聊天中间忘了
![](../image_files/image_1784120766606_gpgj85.png)

**表现**：对话开始时按 Skill 要求来，到后面又回到默认行为。

### 原因：Skill 内容太多，超出了 AI 的上下文窗口
当 SKILL.md 太长，加上对话历史，总 token 超出限制，AI 就会"忘记"早期的指令。

![](../image_files/image_1784120766911_elas62.png)

### 修复方法
1. **缩短 SKILL.md**：核心指令控制在 500 字以内，细节放辅助文件
2. **在关键地方重申**：对话里提醒 AI，如"按照安全审查的格式继续"
3. **拆分 Skill**：一个大任务拆成多个小 Skill，需要时分别触发

---

## 六、调试技巧：让 AI 解释它在做什么
![](../image_files/image_1784120767240_k98bop.png)

当不确定 AI 是否用了 Skill，直接问：

```plain
你用了哪个 Skill 来回答这个问题？
```

或者让 AI 在开始工作前说明：

```plain
在审查代码之前，先告诉我你会按什么标准来审查。
```

AI 会说明它加载的 Skill 和遵循的规范，如果答非所问，说明 Skill 没有被正确触发。

---

## 七、问题速查表
![](../image_files/image_1784120767529_ln5vqd.png)

| 症状 | 最可能的原因 | 解决方法 |
| --- | --- | --- |
| 完全不触发 | 文件路径错误 / YAML 格式错误 | 检查路径和格式，重启 |
| 触发但输出不对 | description 不匹配 / 正文不清晰 | 加关键词 / 用加粗和列表明确要求 |
| 触发了错误的 Skill | 多个 Skill description 重叠 | 提高 description 区分度 |
| 不稳定 | description 关键词不够 | 加触发词 / 改用 @skill名称 |
| 对话中途忘了 | SKILL.md 太长 | 缩短正文，拆分 Skill |
| 项目 Skill 不生效 | 项目 Skill 路径不对 | 确认在 `.cursor/skills/` 下，重启 |

