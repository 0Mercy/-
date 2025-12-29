# 万隆社区文化活动管理系统

## 项目简介

万隆社区文化活动管理系统是一个基于前后端分离架构的社区文化活动管理平台，帮助社区实现活动发布、报名、签到、评价等全流程数字化管理，提升社区文化建设水平和居民参与度。

### 主要功能

✅ **用户管理** - 用户注册、登录、个人中心  
✅ **活动管理** - 活动发布、编辑、删除、浏览、搜索  
✅ **活动报名** - 在线报名、报名审核、报名记录管理  
✅ **签到管理** - 二维码签到、签到记录、签到统计  
✅ **评价反馈** - 活动评价、评分、评论管理  
✅ **消息通知** - 站内消息、活动提醒  
✅ **数据统计** - 活动统计、用户统计、数据导出  
✅ **权限管理** - 基于角色的访问控制（系统管理员、活动组织者、普通用户）

### 技术栈

#### 后端
- **框架**: Spring Boot 2.7.18
- **数据库**: MySQL 8.0
- **持久层**: MyBatis-Plus 3.5.5
- **安全认证**: Spring Security + JWT
- **工具类**: Lombok、Hutool、FastJSON
- **API文档**: Springdoc OpenAPI (Swagger)
- **数据导出**: EasyExcel

#### 前端
- **框架**: Vue 3
- **构建工具**: Vite
- **UI组件库**: Element Plus（橙色主题定制）
- **状态管理**: Pinia
- **路由**: Vue Router
- **HTTP客户端**: Axios
- **工具库**: Day.js、QRCode.js、js-cookie

### 设计特色

🎨 **橙色主题** - 采用现代化的橙色 (#FF9800) 主题设计，界面美观、友好  
📱 **响应式设计** - 支持PC、平板、手机等多种设备  
⚡ **前后端分离** - 前后端独立开发、部署，易于维护和扩展  
🔐 **安全可靠** - JWT认证、BCrypt密码加密、权限控制  
📊 **数据可视化** - 支持数据统计和图表展示

---

## 快速开始

### 环境要求

#### 后端
- JDK 8 或 JDK 11
- Maven 3.6+
- MySQL 8.0
- （可选）Redis 6.x

#### 前端
- Node.js 16+
- npm 或 pnpm

### 安装步骤

#### 1. 数据库配置

##### 1.1 创建数据库

在MySQL中执行以下SQL创建数据库：

\`\`\`sql
CREATE DATABASE wanlong_community CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
\`\`\`

##### 1.2 导入数据库表

执行项目中的 \`database/schema.sql\` 文件：

\`\`\`bash
mysql -u root -p wanlong_community < database/schema.sql
\`\`\`

或者使用Navicat等数据库工具直接导入。

**默认管理员账号**：
- 用户名：\`admin\`
- 密码：\`admin123\`

#### 2. 后端配置和启动

##### 2.1 修改数据库配置

编辑 \`backend/src/main/resources/application.yml\` 文件，修改数据库配置：

\`\`\`yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/wanlong_community?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false
    username: root        # 修改为您的MySQL用户名
    password: root        # 修改为您的MySQL密码
\`\`\`

##### 2.2 启动后端服务

使用Maven启动：

\`\`\`bash
cd backend
mvn clean install
mvn spring-boot:run
\`\`\`

或者使用IDEA等IDE直接运行 \`WanlongCommunityApplication\` 主类。

启动成功后，访问：
- 后端服务：http://localhost:8080
- API文档：http://localhost:8080/swagger-ui.html

#### 3. 前端配置和启动

##### 3.1 安装依赖

\`\`\`bash
cd frontend
npm install
# 或使用pnpm
pnpm install
\`\`\`

##### 3.2 启动开发服务器

\`\`\`bash
npm run dev
# 或
pnpm dev
\`\`\`

启动成功后，访问：http://localhost:5173

---

## 使用说明

### 1. 登录系统

#### 管理员登录
- 访问：http://localhost:5173/login
- 用户名：\`admin\`
- 密码：\`admin123\`

#### 普通用户注册
1. 访问注册页面：http://localhost:5173/register
2. 填写用户信息（用户名、密码、真实姓名、手机号）
3. 注册成功后使用账号密码登录

### 2. 浏览活动

- **首页**：展示推荐活动
- **活动列表**：浏览所有活动，支持搜索和筛选（按分类、状态）
- **活动详情**：查看活动完整信息，包括时间、地点、费用等

### 3. 发布活动（管理员/组织者）

1. 登录系统（需要管理员或组织者权限）
2. 进入后台管理
3. 点击"创建活动"
4. 填写活动信息：
   - 基本信息：标题、分类、封面图片
   - 时间地点：活动时间、活动地点
   - 报名设置：报名时间、人数限制、是否需要审核
   - 其他：费用、状态、标签等
5. 提交发布

### 4. 报名活动

1. 浏览活动列表，选择感兴趣的活动
2. 进入活动详情页面
3. 点击"立即报名"按钮
4. 填写报名信息
5. 提交报名申请
6. 等待审核（如需审核）

### 5. 签到

- 活动当天，用户使用报名二维码在活动现场签到
- 组织者可以查看签到记录和统计数据

### 6. 评价活动

1. 参加活动后，进入活动详情页面
2. 填写评价内容和评分（1-5星）
3. 可选择上传图片
4. 提交评价

### 7. 数据统计（管理员）

- 查看活动统计：活动总数、参与人数、热门活动等
- 查看用户统计：用户总数、活跃用户、参与排行等
- 导出报表：Excel格式导出活动数据

---

## 项目结构

\`\`\`
社区文化活动管理系统/
├── database/               # 数据库脚本
│   └── schema.sql         # 数据库表结构和初始数据
├── backend/               # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/wanlong/community/
│   │   │   │   ├── config/          # 配置类
│   │   │   │   ├── controller/      # 控制器层
│   │   │   │   ├── service/         # 服务层
│   │   │   │   ├── mapper/          # 数据访问层
│   │   │   │   ├── entity/          # 实体类
│   │   │   │   ├── dto/             # 数据传输对象
│   │   │   │   ├── vo/              # 视图对象
│   │   │   │   ├── common/          # 公共类
│   │   │   │   └── utils/           # 工具类
│   │   │   └── resources/
│   │   │       └── application.yml  # 配置文件
│   └── pom.xml            # Maven配置
└── frontend/              # 前端项目
    ├── src/
    │   ├── api/           # API接口
    │   ├── assets/        # 静态资源
    │   ├── components/    # 组件
    │   ├── views/         # 页面
    │   ├── router/        # 路由配置
    │   ├── store/         # 状态管理
    │   └── utils/         # 工具函数
    ├── package.json       # npm配置
    └── vite.config.js     # Vite配置
\`\`\`

---

## API接口说明

### 认证接口

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/v1/auth/login | POST | 用户登录 |
| /api/v1/auth/register | POST | 用户注册 |

### 活动接口

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/v1/activities | GET | 获取活动列表（分页） |
| /api/v1/activities/{id} | GET | 获取活动详情 |
| /api/v1/activities | POST | 创建活动 |
| /api/v1/activities/{id} | PUT | 更新活动 |
| /api/v1/activities/{id} | DELETE | 删除活动 |

更多接口请访问 Swagger 文档：http://localhost:8080/swagger-ui.html

---

## 常见问题

### 1. 数据库连接失败

**问题**：启动后端时提示"Access denied for user"

**解决**：
1. 检查 \`application.yml\` 中的数据库用户名和密码是否正确
2. 确认MySQL服务已启动
3. 确认数据库 \`wanlong_community\` 已创建

### 2. 前端无法连接后端

**问题**：前端无法访问后端API

**解决**：
1. 确认后端服务已启动（http://localhost:8080）
2. 检查 \`vite.config.js\` 中的代理配置
3. 检查浏览器控制台的错误信息

### 3. 登录失败

**问题**：使用默认账号登录失败

**解决**：
1. 确认数据库表已正确导入
2. 确认 \`schema.sql\` 中的默认管理员账号已插入
3. 默认密码：\`123456\`

### 4. Maven依赖下载失败

**问题**：执行 \`mvn install\` 时依赖下载失败

**解决**：
1. 配置Maven国内镜像（阿里云）
2. 检查网络连接
3. 删除 \`.m2/repository\` 中的损坏文件重新下载

### 5. npm安装依赖慢

**问题**：\`npm install\` 非常慢

**解决**：
1. 使用淘宝镜像：\`npm config set registry https://registry.npmmirror.com\`
2. 或使用 \`pnpm\` 代替 \`npm\`

---

## 开发说明

### 数据库设计

系统包含12个核心数据表：
- 用户相关：user、role、permission、role_permission
- 活动相关：activity、category、registration、checkin、evaluation
- 系统相关：notification、system_config、operation_log

详细表结构请查看 \`database/schema.sql\`

### 技术要点

1. **认证机制**：使用JWT Token进行无状态认证
2. **密码加密**：使用BCrypt算法加密存储
3. **跨域处理**：后端使用\`@CrossOrigin\`，前端通过Vite代理
4. **统一返回格式**：所有API返回统一的Result格式
5. **异常处理**：全局异常处理器统一处理异常

### 橙色主题定制

主题色定义在 \`frontend/src/assets/styles/theme.scss\`：
- 主色：\`#FF9800\`
- 浅橙：\`#FFB74D\`
- 深橙：\`#F57C00\`

---

## 后续扩展

- [ ] 移动端小程序版本
- [ ] 在线支付功能
- [ ] 积分系统
- [ ] 活动推荐算法
- [ ] 数据大屏展示
- [ ] 短信/邮件通知

---

## 技术支持

如有问题，请查看：
1. API文档：http://localhost:8080/swagger-ui.html
2. 项目数据库表结构：\`database/schema.sql\`
3. 需求文档：\`requirements.txt\`

---

## 许可证

本项目仅供学习和研究使用。

---

**万隆社区文化活动管理系统** - 让社区更美好 🎭
