# Navicat 创建数据库和导入SQL文件指南

## 方法一：使用Navicat创建数据库并导入SQL

### 第一步：连接MySQL服务器

1. **打开Navicat**
   - 启动Navicat for MySQL

2. **创建新连接**
   - 点击左上角的"连接"按钮
   - 选择"MySQL"
   
3. **配置连接信息**
   - 连接名：可以随便起名，例如 `本地MySQL`
   - 主机：`localhost` 或 `127.0.0.1`
   - 端口：`3306`（默认）
   - 用户名：`root`（或您的MySQL用户名）
   - 密码：输入您的MySQL密码
   - 点击"测试连接"，确保连接成功
   - 点击"确定"保存连接

### 第二步：创建数据库

1. **双击打开刚才创建的连接**
   - 在左侧连接列表中双击您的连接

2. **创建新数据库**
   - 右键点击连接名
   - 选择"新建数据库"
   
3. **配置数据库**
   - 数据库名：`wanlong_community`
   - 字符集：选择 `utf8mb4`
   - 排序规则：选择 `utf8mb4_unicode_ci`
   - 点击"确定"

### 第三步：导入SQL文件

#### 方法1：使用运行SQL文件功能（推荐）

1. **选择数据库**
   - 在左侧展开连接，找到 `wanlong_community` 数据库
   - 双击打开数据库

2. **打开SQL文件**
   - 点击顶部菜单栏的"查询" → "新建查询"
   - 或直接点击工具栏的"查询"按钮（绿色+号）

3. **打开并运行SQL文件**
   - 在查询窗口中，点击左上角的"打开"按钮（文件夹图标）
   - 浏览并选择项目中的 `database/schema.sql` 文件
   - 完整路径：`e:\AAA\邹姐\Code_project\社区文化活动管理系统\database\schema.sql`
   - SQL内容会显示在查询窗口中

4. **执行SQL**
   - 点击工具栏的"运行"按钮（绿色三角形）
   - 或按快捷键 `F5` 或 `Ctrl+R`
   - 等待执行完成

5. **验证导入**
   - 在左侧数据库树中，展开 `wanlong_community`
   - 展开"表"节点，应该能看到12个表：
     - user
     - role
     - permission
     - role_permission
     - activity
     - category
     - registration
     - checkin
     - evaluation
     - notification
     - system_config
     - operation_log

#### 方法2：使用"运行SQL文件"功能

1. **右键点击数据库**
   - 在左侧找到 `wanlong_community` 数据库
   - 右键点击数据库名

2. **选择运行SQL文件**
   - 在右键菜单中选择"运行SQL文件..."

3. **选择文件**
   - 浏览并选择 `database/schema.sql`
   - 点击"开始"按钮

4. **等待完成**
   - 导入完成后会显示成功信息

### 第四步：查看和验证数据

1. **查看表结构**
   - 展开"表"节点
   - 双击任意表名（如 `user`）查看表结构

2. **查看初始数据**
   - 右键点击表名（如 `role`）
   - 选择"打开表"
   - 应该能看到3条角色数据：
     - 系统管理员 (ADMIN)
     - 活动组织者 (ORGANIZER)
     - 普通用户 (USER)

3. **验证管理员账号**
   - 打开 `user` 表
   - 应该能看到1条管理员记录：
     - 用户名：admin
     - 真实姓名：系统管理员
     - 手机号：13800138000

---

## 方法二：使用Navicat的数据传输功能（备选）

如果方法一遇到问题，可以尝试这个方法：

1. **工具** → **数据传输**
2. 选择源和目标连接
3. 导入SQL文件

---

## 常见问题解决

### 问题1：测试连接失败

**解决方法**：
1. 检查MySQL服务是否启动
   - Windows：打开"服务"，查找MySQL服务，确保正在运行
   - 或在命令行输入：`net start mysql`

2. 检查端口是否正确（默认3306）

3. 检查用户名和密码是否正确

### 问题2：字符集选项找不到utf8mb4

**解决方法**：
- 确保MySQL版本是5.5.3以上
- 手动输入字符集名称：`utf8mb4`
- 排序规则输入：`utf8mb4_unicode_ci`

### 问题3：SQL执行报错

**常见错误及解决**：

**错误：Access denied**
- 确保使用的MySQL用户有创建数据库和表的权限
- 建议使用root用户

**错误：Unknown database**
- 确保已经选中了 `wanlong_community` 数据库
- 在查询窗口顶部的数据库下拉列表中选择正确的数据库

**错误：Syntax error**
- 确保SQL文件编码是UTF-8
- 检查SQL文件是否完整

### 问题4：表已存在

如果需要重新导入：

1. **删除所有表**
   - 选中所有表
   - 右键 → "删除表"

2. **或删除整个数据库重建**
   - 右键点击 `wanlong_community`
   - 选择"删除数据库"
   - 重新创建并导入

---

## 导入成功的标志

导入成功后，您应该看到：

✅ **12个数据表**：
- user, role, permission, role_permission
- activity, category, registration, checkin, evaluation
- notification, system_config, operation_log

✅ **初始数据**：
- role表中有3条记录
- category表中有5条记录
- user表中有1条管理员记录

✅ **可以登录测试**：
- 启动后端和前端
- 使用 admin/admin123 登录

---

## 截图参考位置

### 创建连接界面
- 连接名位置：顶部输入框
- 主机/端口：中间部分
- 用户名/密码：下方

### 新建数据库界面
- 数据库名：第一个输入框
- 字符集：第二个下拉框
- 排序规则：第三个下拉框

### 查询窗口
- 打开按钮：左上角工具栏
- 运行按钮：绿色三角形图标
- 数据库选择：顶部下拉菜单

---

## 快捷操作提示

- **F5** 或 **Ctrl+R**：运行SQL
- **Ctrl+O**：打开SQL文件
- **Ctrl+Shift+R**：运行选中的SQL语句
- **F6**：刷新

---

## 验证数据库是否正常

执行以下SQL查询测试：

```sql
-- 查看所有表
SHOW TABLES;

-- 查看角色数据
SELECT * FROM role;

-- 查看分类数据
SELECT * FROM category;

-- 查看管理员账号
SELECT * FROM user WHERE username = 'admin';
```

如果以上查询都能正常返回结果，说明数据库导入成功！

---

## 下一步

数据库创建和导入完成后：

1. ✅ 修改后端配置文件中的数据库密码
2. ✅ 启动后端服务
3. ✅ 启动前端服务
4. ✅ 登录测试

详细步骤请参考 [README.md](README.md)

---

**祝您使用顺利！** 🎉
