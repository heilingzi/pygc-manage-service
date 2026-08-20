![](../image_files/image_1784119284488_noqx89.png)

上一节理解了 Skill 是什么，这节直接上手——怎么装、怎么用、怎么和团队一起用。

---

## 一、安装一个 Skill（三步搞定）
![](../image_files/image_1784119284845_15budd.png)

以安装 `java-code-review` Skill 为例：

![](../image_files/image_1784119284866_kvcmuk.png)

**第一步：创建目录**

```bash
# 个人 Skill（所有项目可用）
mkdir -p ~/.cursor/skills/java-code-review

# 项目 Skill（只对当前项目有效）
mkdir -p .cursor/skills/java-code-review
```

**第二步：创建 SKILL.md**

```bash
touch ~/.cursor/skills/java-code-review/SKILL.md
```

**第三步：写入内容**（或者直接把别人写好的复制进去）

```markdown
---
name: java-code-review
description: 按 Java 企业级规范审查代码，检查安全漏洞、性能问题、代码可读性。Use when reviewing Java code, Spring Boot controllers, service layer, or when user asks for code review, PR review.
---

# Java 代码审查

## 审查维度

### 安全（必须修）
- SQL 注入：字符串拼接 SQL、未使用参数化查询
- 敏感信息：日志里打印密码、token、手机号
- 权限校验：接口是否有鉴权，数据是否做了行级隔离

### 性能（建议优化）
- N+1 查询：循环里调数据库
- 大对象序列化：返回体包含不必要的大字段
- 缺少索引：where 条件字段没有索引

### 可读性（酌情处理）
- 方法超过 30 行
- 魔法数字未提取常量
- 注释缺失或过时

## 输出格式

逐条列出问题，每条包含：位置、问题描述、修复建议。
```

重启 Cursor，Skill 生效。

---

## 二、如何触发 Skill
![](../image_files/image_1784119284880_fal6bv.png)

### 自动触发（最常用）
![](../image_files/image_1784119284907_j1s8ob.png)

直接说话，AI 根据 description 自动匹配：

```plain
你：帮我看一下这个 UserService 有没有问题
AI：（自动触发 java-code-review，按清单审查）
```

```plain
你：这段代码能不能优化一下
AI：（自动触发 java-code-review）
```

只要你说的话和 description 里的关键词沾边，AI 就会触发对应 Skill。

### 手动触发（明确指定）
![](../image_files/image_1784119284920_ov1yi8.png)

在对话里直接 `@skill名称`：

```plain
你：@java-code-review 帮我审查一下这个 Controller
```

这种方式不依赖 AI 的判断，100% 触发指定 Skill。

### 确认 AI 用了哪个 Skill
![](../image_files/image_1784119284934_37mfav.png)

在 Cursor 的对话界面，AI 回复上方会显示 context 引用，如果看到 `java-code-review/SKILL.md` 字样，说明 Skill 被成功加载了。

---

## 三、安装别人写好的 Skill
![](../image_files/image_1784119284947_dlupp4.png)

最省事的方式——直接把别人的 Skill 目录复制进来：

```bash
# 从 Git 仓库克隆 Skill 合集
git clone https://github.com/xxx/cursor-skills ~/.cursor/skills-collection

# 把需要的 Skill 复制到个人目录
cp -r ~/.cursor/skills-collection/java-code-review ~/.cursor/skills/
cp -r ~/.cursor/skills-collection/git-commit-master ~/.cursor/skills/
```

或者直接手动建目录，把 SKILL.md 内容粘贴进去，一样有效。

---

## 四、在团队中共享 Skill
项目 Skill 放在 `.cursor/skills/` 目录下，提交到 Git，团队所有人 pull 代码后就能用：

```bash
# 项目根目录
mkdir -p .cursor/skills/java-code-review
# 写入 SKILL.md...

git add .cursor/skills/
git commit -m "feat: 添加 Java 代码审查 Skill"
git push
```

团队成员 pull 之后，打开项目，Skill 自动生效。

**建议的团队 Skill 目录结构**：

```plain
.cursor/
└── skills/
    ├── java-code-review/     ← 代码审查规范
    │   └── SKILL.md
    ├── spring-api-doc/       ← 接口文档生成规范
    │   └── SKILL.md
    ├── git-commit/           ← commit message 规范
    │   └── SKILL.md
    └── sql-optimizer/        ← SQL 优化规范
        └── SKILL.md
```

---

## 五、查看当前已安装的所有 Skill
```bash
# 查看个人 Skill
ls ~/.cursor/skills/

# 查看项目 Skill
ls .cursor/skills/
```

---

## 六、实战：装好 java-code-review 并跑一次
![](../image_files/image_1784119284976_qwx7ep.png)

1. 按上面的步骤，在 `~/.cursor/skills/java-code-review/SKILL.md` 写好内容
2. 重启 Cursor
3. 打开任意 Java 文件，对话框输入：

```plain
帮我审查一下这个文件，看有没有安全问题或者性能问题
```

4. 观察 AI 的回复是否按"安全 → 性能 → 可读性"三个维度输出
5. 看 context 引用里有没有出现 `java-code-review/SKILL.md`

能看到结构化的三维度审查报告，说明 Skill 工作了。
