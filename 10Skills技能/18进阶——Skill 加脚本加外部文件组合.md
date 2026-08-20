![](../image_files/image_1784120828835_qiegx0.png)

基础 Skill 只有一个 SKILL.md，进阶玩法是给 Skill 配上脚本和参考文件，把"AI 能力"和"工具能力"结合起来，让 Skill 完成更复杂的任务。

---

## 一、Skill 目录的完整结构
![](../image_files/image_1784120828867_u8ql0k.png)

```plain
~/.cursor/skills/java-code-review/
├── SKILL.md              ← AI 的工作指南（必须）
├── reference.md          ← 详细参考资料（可选，减轻 SKILL.md 的体积）
├── examples/             ← 示例（可选）
│   ├── good-example.java
│   └── bad-example.java
└── scripts/              ← 辅助脚本（可选）
    ├── run-checkstyle.sh
    └── find-security-issues.sh
```

SKILL.md 是核心，其他文件是辅助。

![](../image_files/image_1784120828883_dg180p.png)

---

## 二、外部文件：减轻 SKILL.md 的体积
![](../image_files/image_1784120828899_nyvgcc.png)

当 Skill 的内容很多时（比如包含大量规范文档、代码示例），不要全塞进 SKILL.md，把详细内容放进辅助文件，SKILL.md 里引用它们。

### 结构示例：Java 代码审查 Skill
```plain
java-code-review/
├── SKILL.md
├── security-checklist.md    ← 详细的安全清单
├── performance-guide.md     ← 详细的性能规范
└── examples/
    ├── sql-injection-bad.java
    └── sql-injection-good.java
```

**SKILL.md**（保持简短，引用详细内容）：

![](../image_files/image_1784120828912_oxpzre.png)

```markdown
---
name: java-code-review
description: >-
  按企业级规范审查 Java 代码的安全、性能、可读性。
  Use when code review, 代码审查, security audit, 安全检查.
---

# Java 代码审查

## 审查步骤

1. 按 `security-checklist.md` 检查安全漏洞
2. 按 `performance-guide.md` 检查性能问题
3. 检查代码可读性（命名、注释、复杂度）

## 输出格式

按"高危 → 中危 → 低危"分级列出，每条包含位置、问题、修复建议。

## 参考文件

- 安全清单详见：`security-checklist.md`
- 性能规范详见：`performance-guide.md`
- 好坏代码对比：`examples/` 目录
```

**security-checklist.md**（放详细内容）：

```markdown
# 安全审查清单

## SQL 注入
检查所有数据库操作：
- MyBatis：确认用 `#{}` 而不是 `${}`
  - `${}`：字符串直接拼接，存在注入风险
  - `#{}`：参数化查询，安全
- JDBC：确认用 `PreparedStatement`，不用 `Statement`

危险示例：
```java
String sql = "SELECT * FROM user WHERE id=" + id;

安全示例：
@Select("SELECT * FROM user WHERE id=#{id}")
User findById(Long id);

## 权限绕过
每个数据查询接口都必须包含当前用户 ID 的过滤条件...
（更多详细内容）
```

这样 SKILL.md 保持精简，AI 加载快；详细内容在辅助文件里，需要时 AI 会读取。

## 三、脚本：让 Skill 能自动执行工具
在 Skill 里指引 AI 使用脚本，可以完成纯 prompt 做不到的事：运行静态分析、格式化代码、执行测试等。

### 案例：代码审查 + Checkstyle 自动检查
脚本 `scripts/run-checkstyle.sh`：

```plain
```bash
#!/bin/bash
# 运行 Checkstyle 静态分析，输出结果
mvn checkstyle:check 2>&1 | grep "ERROR" | head -50
```

**SKILL.md 里引导 AI 使用脚本**：

```markdown
---
name: java-code-review
description: 审查 Java 代码质量，结合静态分析工具...
---

# Java 代码审查

## 审查工作流

### Step 1：运行自动检查

告诉用户运行以下命令获取静态分析结果：

```bash
bash .cursor/skills/java-code-review/scripts/run-checkstyle.sh

让用户把输出结果粘贴到对话里。

### Step 2：分析静态分析结果
解读 Checkstyle 输出，说明每个 ERROR 的含义和修复方法。

### Step 3：人工审查
在静态分析基础上，进一步检查逻辑问题和安全漏洞...
```

## 四、Examples：给 AI 看好坏代码对比
### 结构
java-code-review/  
└── examples/  
    ├── null-pointer-bad.java    ← 有空指针隐患的代码  
    ├── null-pointer-good.java   ← 安全的写法  
    ├── n-plus-one-bad.java      ← N+1 查询示例  
    └── n-plus-one-good.java     ← 批量查询示例



### SKILL.md 里引用
```plain
```markdown
## 典型问题示例

### 空指针隐患

危险写法（详见 `examples/null-pointer-bad.java`）：
```java
// 不检查 null 直接调用方法
String name = user.getProfile().getName();

安全写法（详见 examples/null-pointer-good.java）：

// 使用 Optional 或 null 检查
String name = Optional.ofNullable(user.getProfile())
    .map(Profile::getName)
    .orElse("unknown");

在审查代码时，如果发现类似模式，按 examples/null-pointer-good.java 给出修复建议。
```

## 五、进阶组合：Skill + 脚本 + AI 分析
![](../image_files/image_1784120828925_k0baso.png)

一个高阶的 Skill 工作流：

1. 用户触发 Skill  
 ↓
2. AI 指引用户运行脚本（或直接调用 Terminal）  
 ↓
3. 脚本输出结果（静态分析报告、测试结果等）  
 ↓
4. 用户把结果粘贴给 AI  
 ↓
5. AI 结合 Skill 里的规范，深度分析结果  
 ↓
6. AI 给出具体修复建议和代码

这个流程把"工具的速度"和"AI 的理解能力"结合起来，效果远超单独使用其中一个。

## 六、实用脚本集合
可以把这些脚本加进你的 Skill 目录：

### 代码统计
```plain
```bash
# scripts/count-complexity.sh
# 统计 Java 文件的方法长度，找出超过 30 行的方法
find src -name "*.java" | xargs grep -n "public\|private\|protected" | \
  awk -F: '{print $1, $2}' | head -100
```

### 找出 TODO 注释
```bash
# scripts/find-todos.sh
# 列出所有 TODO 和 FIXME
grep -rn "TODO\|FIXME\|HACK\|XXX" src --include="*.java"
```

### 检查未使用的导入
```bash
# scripts/check-imports.sh
# 找出可能有未使用导入的文件（需要配合 IDE 检查）
find src -name "*.java" | xargs grep -l "^import"
```

### Git 提交前检查
```bash
# scripts/pre-commit-check.sh
#!/bin/bash
echo "=== 检查未提交的调试代码 ==="
git diff --cached --name-only | xargs grep -l "System.out.println\|TODO\|FIXME" 2>/dev/null && \
  echo "发现上述文件包含调试代码，确认要提交吗？" || echo "无调试代码"

echo "=== 检查敏感信息 ==="
git diff --cached | grep -i "password\|secret\|api_key" && \
  echo "发现可能的敏感信息！" || echo "无敏感信息"
```

---

## 七、团队 Skill 的版本管理
![](../image_files/image_1784120828954_i1hauj.png)

项目 Skill 提交到 Git 后，可以用版本管理来维护 Skill 的演进：

```bash
# 查看 Skill 的修改历史
git log --oneline .cursor/skills/

# 查看某次修改的内容
git show abc1234 -- .cursor/skills/java-code-review/SKILL.md

# 在 commit message 里说明 Skill 的改动原因
git commit -m "docs(skill): java-code-review 新增反序列化漏洞检查项"
```

这样团队可以追踪"为什么这个规范被加进来"，也方便回滚不合适的改动。

---

## 总结
![](../image_files/image_1784120828965_c2vy6h.png)

| 进阶特性 | 使用场景 | 收益 |
| --- | --- | --- |
| 辅助文件（reference.md） | Skill 内容超过 500 字 | SKILL.md 保持简洁，加载更快 |
| 代码示例（examples/） | 有好坏对比的规范 | AI 理解更直观，输出更准确 |
| 脚本（scripts/） | 需要运行工具的任务 | 结合工具输出，分析更深入 |
| 版本管理 | 团队共享 Skill | 追踪演进，方便协作 |


从一个简单的 SKILL.md 开始，随着使用中不断发现需求，逐步加入辅助文件和脚本——这就是 Skill 从"能用"到"好用"到"极致好用"的路径。
