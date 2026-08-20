![](../image_files/image_1784120785875_5qefi3.png)

前面几节教的是"怎么写 Skill"，这节讲一个更重要的事：**怎么发现"应该写哪些 Skill"**。

最好的 Skill 不是凭空想出来的，而是从日常工作里提炼出来的——那些你做了很多遍、每次都要重新解释的事，就是最值得变成 Skill 的事。

![](../image_files/image_1784120786517_8fb0o8.png)

---

## 一、识别"值得提炼"的任务
![](../image_files/image_1784120787057_90sxab.png)

### 三个信号
**信号 1：你对 AI 说过同样的话超过 3 次**

![](../image_files/image_1784120787456_22wz0b.png)

"按我们团队的代码规范来"  
"用 Conventional Commits 格式写 commit"  
"文档按 Markdown 格式，表格要对齐"

说了三次以上，就说明这个要求是稳定的、可重复的——可以变成 Skill。

**信号 2：你在 AI 给出结果后，总是要修改同一类问题**

![](../image_files/image_1784120788024_zgrya7.png)

每次让 AI 生成接口文档，都要手动补上错误码；  
每次让 AI 审查代码，都要提醒它检查 SQL 注入；  
每次让 AI 写测试，都要让它加上边界条件测试。

这些"固定的修改"就是 Skill 正文应该包含的内容。

**信号 3：新人入职时，你要花时间专门讲这件事**

![](../image_files/image_1784120788304_7sy7s0.png)

如果你要花超过 10 分钟给新人解释某个工作流程，说明这个流程有价值，值得文档化——而 Skill 正是最好的文档化形式。

---

## 二、提炼流程：四步法
![](../image_files/image_1784120788760_ygjdrv.png)

### Step 1：收集"好的对话"
![](../image_files/image_1784120788979_dw1phx.png)

保存那些 AI 回答得特别好的对话。好在哪里？可能是因为：

+ 你这次的提示词写得很好
+ 你详细解释了背景和要求
+ 你做了几轮对话才达到好结果

把这个过程记录下来。

### Step 2：提取可复用的部分
![](../image_files/image_1784120789252_wmwtug.png)

从好的对话里，找出：

+ 哪些背景信息是必须告诉 AI 的？（变成 Skill 正文的"上下文"部分）
+ 哪些要求是每次都要说的？（变成 Skill 的"规范"部分）
+ AI 的输出应该是什么格式？（变成 Skill 的"输出模板"部分）

### Step 3：写成 Skill
按前面几节的模式，把提取的内容写成 SKILL.md。

### Step 4：在真实场景里验证
![](../image_files/image_1784120789715_7ruomn.png)

装好 Skill 后，模拟上次的场景，看 AI 这次是否直接给出高质量输出，不需要反复调整。

---

## 三、一个完整的提炼案例
![](../image_files/image_1784120790337_elrtnd.png)

**原始场景**：

鸡哥每次让 AI 帮写 MyBatis Mapper XML，都要说一大堆：

+ "用 resultMap 不用 resultType"
+ "分页用 LIMIT #{offset}, #{pageSize}"
+ "查询条件用 `<if test>` 动态拼装"
+ "SQL 里的字段用下划线命名，Java 字段用驼峰"

说了七八次之后，决定提炼成 Skill。

![](../image_files/image_1784120790918_84o1mw.png)

**Step 1：收集这次写得很好的提示词**

```plain
帮我写一个 MyBatis Mapper XML，查询条件有 username（模糊查询）、
status（精确匹配）、createTime（时间范围）。要求：
1. 用 resultMap，不用 resultType
2. 分页参数：offset 和 pageSize
3. 条件用动态 SQL if test 包裹，可选
4. 同时写 count 查询（去掉 ORDER BY 和 LIMIT）
5. SQL 字段用下划线，Java 字段用驼峰，在 resultMap 里做映射
```

**Step 2：提取可复用的内容**

+ 约束：resultMap、动态 SQL、分页格式
+ 固定结构：查询 SQL + count SQL
+ 输出模板：XML 文件结构

**Step 3：写成 Skill**

```markdown
---
name: mybatis-mapper
description: >-
  生成 MyBatis Mapper XML 文件，包含动态查询 SQL 和分页。
  Use when writing MyBatis mapper, XML 映射文件, DAO 查询, mapper xml,
  动态 SQL, MyBatis 查询, 数据库查询接口.
---

# MyBatis Mapper XML 生成

## 固定规范（每次必须遵守）

- 用 `<resultMap>` 做字段映射，不用 `resultType`
- 分页格式：`LIMIT #{offset}, #{pageSize}`
- SQL 字段用下划线命名，Java 字段用驼峰，在 resultMap 里显式映射
- 条件查询字段用 `<if test="xxx != null and xxx != ''">` 包裹

## 必须同时生成的内容

每个列表查询接口，都要生成两个 SQL：
1. **查询 SQL**：带 WHERE 动态条件 + ORDER BY + LIMIT
2. **count SQL**：只有 WHERE 条件，去掉 ORDER BY 和 LIMIT

## 输出模板

```xml
<!-- 1. ResultMap -->
<resultMap id="XxxResultMap" type="com.example.domain.Xxx">
    <id column="id" property="id"/>
    <result column="user_name" property="userName"/>
    <!-- 其他字段 -->
</resultMap>
<!-- 2. 查询 SQL -->
<select id="selectByCondition" resultMap="XxxResultMap">
    SELECT id, user_name, status, create_time
    FROM xxx
    <where>
        <if test="userName != null and userName != ''">
            AND user_name LIKE CONCAT('%', #{userName}, '%')
        </if>
        <if test="status != null">
            AND status = #{status}
        </if>
    </where>
    ORDER BY create_time DESC
    LIMIT #{offset}, #{pageSize}
</select>
<!-- 3. Count SQL -->
<select id="countByCondition" resultType="long">
    SELECT COUNT(*)
    FROM xxx
    <where>
        <!-- 同上，不含 ORDER BY 和 LIMIT -->
    </where>
</select>

```

Step 4：验证

装好之后，说"帮我写一个用户列表查询的 Mapper XML"，AI 直接按模板生成，不需要再重复解释任何要求。

## 四、迭代改进 Skill
Skill 不是一次写好就不动了，应该随着经验积累不断改进。

### 改进时机
**AI 又输出了不符合要求的内容**  
→ 说明 Skill 有漏洞，把这个要求加进去

**发现了更好的输出格式**  
→ 更新 Skill 里的输出模板

**团队规范更新了**  
→ 同步更新 Skill

### 改进方法
记录 AI 犯的每一个"固定错误"，每次修正后，把修正的内容补进 Skill：

```markdown
## 常见问题（已经踩过的坑）

- 不要在 resultMap 里省略主键的 `<id>` 标签
- 模糊查询必须用 `CONCAT('%', #{xxx}, '%')`，不能直接 `'%#{xxx}%'`（会变成字符串，不是参数）
- count SQL 里不能有 `ORDER BY`，MySQL 不报错但性能差
```

这样 Skill 会越来越完善，AI 不会反复犯同样的错误。

---

## 五、建立你的个人 Skill 库
![](../image_files/image_1784120791291_tmo9fo.png)

把提炼出来的 Skill 存到个人目录 `~/.cursor/skills/`，形成自己的知识资产：

```plain
~/.cursor/skills/
├── mybatis-mapper/        ← 这周提炼的
├── java-code-review/      ← 上周提炼的
├── spring-api-doc/        ← 上个月提炼的
├── git-commit-master/     ← 半年前提炼的，已迭代 5 次
└── sql-optimizer/         ← 第一个 Skill，从那时起 SQL 就没写差过
```

坚持三个月，积累 10-15 个高质量 Skill，你的 AI 就相当于一个懂所有团队规范的资深同事。

![](../image_files/image_1784120791598_tzlvps.png)

**这就是把经验沉淀成生产力的方式。**
