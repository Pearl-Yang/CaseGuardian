# 青朗法治 - 高校法学院学生版

## 📖 项目简介

面向高校法学院学生的法律实践与知识竞赛平台。提供知识学习、案例分析、模拟竞赛、学情分析等功能。

## 🏗️ 项目结构

```
university_edition/
├── backend/                    # Spring Boot 后端
│   ├── src/main/java/com/legal/university/
│   │   ├── controller/          # 接口层
│   │   │   ├── AuthController.java       # 认证授权
│   │   │   ├── CompetitionController.java # 竞赛管理
│   │   │   ├── QuestionController.java    # 题目管理
│   │   │   ├── KnowledgeController.java   # 知识库
│   │   │   ├── CaseController.java        # 案例库
│   │   │   └── UserController.java        # 用户管理
│   │   ├── service/             # 业务层
│   │   │   └── impl/            # 实现类
│   │   ├── mapper/              # 数据层
│   │   ├── entity/              # 实体类
│   │   │   ├── User.java
│   │   │   ├── Competition.java
│   │   │   ├── Question.java
│   │   │   ├── CompetitionRecord.java
│   │   │   └── LearningRecord.java
│   │   ├── config/              # 配置类
│   │   │   ├── SecurityConfig.java
│   │   │   ├── MybatisPlusConfig.java
│   │   │   ├── RedisConfig.java
│   │   │   └── CorsConfig.java
│   │   └── utils/               # 工具类
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   ├── application-dev.yml
│   │   └── mapper/              # XML映射文件
│   ├── pom.xml
│   └── Dockerfile
│
├── web_frontend/               # Vue3 + Ant Design Vue Web端
│   ├── src/
│   │   ├── api/                # API封装
│   │   │   ├── user.js
│   │   │   ├── auth.js
│   │   │   ├── competition.js
│   │   │   ├���─ question.js
│   │   │   └── rank.js
│   │   ├── components/         # 组件
│   │   │   ├── Layout.vue     # 布局
│   │   │   ├── QuestionCard.vue # 题目卡片
│   │   │   └── Timer.vue      # 计时器
│   │   ├── views/              # 页面
│   │   │   ├── hall/           # 竞赛大厅
│   │   │   ├── practice/       # 题库练习
│   │   │   │   └── index.vue
│   │   │   ├── contest/        # 在线竞赛
│   │   │   ├── rank/           # 排行榜
│   │   │   │   └── index.vue
│   │   │   └── user/           # 个人中心
│   │   │       └── index.vue
│   │   ├── router/             # 路由
│   │   ├── store/              # Pinia状态
│   │   ├── utils/              # 工具
│   │   ├── App.vue
│   │   └── main.js
│   ├── package.json
│   └── vite.config.js
│
└── miniprogram/                # 微信小程序端
    ├── pages/
    │   ├── index/              # 首页
    │   ├── practice/           # 在线练习
    │   ├── contest/            # 竞赛入口
    │   ├── rank/               # 排行榜
    │   └── mine/               # 个人中心
    ├── components/             # 组件
    ├── utils/                  # 工具
    ├── api/                    # 接口封装
    ├── app.js
    ├── app.json
    ├── app.wxss
    └── project.config.json
```

## 🎯 核心功能

### 1. 知识学习
- 法律条文库（刑法、民法、行政法等）
- 分类浏览与搜索
- 收藏与笔记
- 学习进度追踪

### 2. 案例分析
- 真实案例库
- 案例详情查看
- 案例讨论区
- 智能分析辅助

### 3. 模拟竞赛
- 竞赛创建与发布
- 多种竞赛模式（限时/闯关/练习）
- 在线答题系统
- 自动评分与排名
- 成绩分析报告

### 4. 学情分析
- 学习时长统计
- 知识点掌握度
- 能力雷达图
- 错题本管理

## 🚀 快速开始

### 环境要求
- JDK 17+
- MySQL 8.0+
- Redis 6+

### 1. 数据库初始化
```sql
-- 导入数据库脚本
mysql -u root -p < docs/数据库设计.sql
```

### 2. 后端启动
```bash
cd university_edition/backend

# 修改配���文件
vim src/main/resources/application.yml

# 编译打包
mvn clean package

# 运行
mvn spring-boot:run
# 访问: http://localhost:8081/api
```

### 3. Web前端启动
```bash
cd university_edition/web_frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 访问: http://localhost:3001
```

### 4. 小程序端启动
```bash
cd university_edition/miniprogram

# 使用微信开发者工具打开
# 配置AppID并编译运行
```

## 🔧 配置说明

### 后端配置
```yaml
server:
  port: 8081

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/legal_uni
    username: root
    password: your_password

jwt:
  secret: your_secret_key
  expiration: 86400000
```

## 📊 技术栈

| 层级 | 技术选型 | 说明 |
|------|----------|------|
| 后端框架 | Spring Boot 3.x | Java企业框架 |
| ORM | MyBatis-Plus | ORM框架 |
| 数据库 | MySQL 8.0 | 数据存储 |
| 缓存 | Redis 6.x | 缓存会话 |
| 安全 | JWT | 认证授权 |
| 前端框架 | Vue 3 | 渐进式框架 |
| UI组件 | Ant Design Vue | 组件库 |
| 状态管理 | Pinia | 状态管理 |
| 图表 | ECharts | 数据可视化 |
| 构建工具 | Vite 5 | 极速构建 |

## 🔐 接口认证

使用JWT Token认证：
```http
Authorization: Bearer {token}
```

## 📁 数据库设计

主要表结构：
- `sys_user` - 用户表
- `competition` - 竞赛表
- `question` - 题目表
- `competition_record` - 参赛记录
- `learning_record` - 学习记录
- `wrong_question` - 错题本

详见 `docs/数据库设计.sql`

## 🧪 测试

```bash
# 后端测试
cd backend
mvn test

# 前端测试
cd web_frontend
npm run test
```

## 🐳 容器化部署

```bash
# 后端
cd backend
docker build -t legal-uni-backend .
docker run -d -p 8081:8081 legal-uni-backend

# 前端
cd web_frontend
npm run build
# 部署dist到Nginx
```

## 📝 开发指南

### 添加新接口
1. 在 `controller` 创建Controller类
2. 在 `service` 创建Service接口及实现
3. 在 `mapper` 创建Mapper接口
4. 在 `entity` 创建实体类（如需要）
5. 前端在 `api/` 添加接口调用方法
6. 在页面组件中调用

### 代码规范
- 遵循Java规范
- 使用Lombok简化代码
- RESTful API设计
- 统一响应格式

## 🤝 贡献

欢迎提交Issue和Pull Request！

## 📄 许可证

MIT License
