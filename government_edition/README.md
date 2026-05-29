# 检管家 - 政法事业单位版

## 📖 项目简介

面向律所、法院、检察院等政法单位的智能法律服务平台。提供案件全流程管理、风险智能预警、规则引擎配置等核心功能。

## 🚀 在线API文档

本项目提供基于 Flask 的交互式 API 文档系统，支持在线查看、搜索和测试 API 接口。

### 启动在线文档服务

```bash
cd government_edition

# 安装依赖
pip install -r requirements-api-docs.txt

# 启动服务
python flask_api_docs.py

# 访问 http://localhost:5000
```

### 功能特性

- **交互式文档** - 完整的 API 接口文档展示
- **在线搜索** - 支持关键词快速搜索接口
- **示例代码** - 自动生成请求/响应示例
- **API测试** - 内置接口测试功能
- **实时更新** - 支持重新加载最新代码

## 🏗️ 项目结构

```
government_edition/
├── backend/                    # Spring Boot 后端
│   ├── src/main/java/com/legal/government/
│   │   ├── controller/          # 接口层
│   │   │   ├── CaseController.java      # 案件管理
│   │   │   ├── WarningController.java    # 风险预警
│   │   │   ├── RuleController.java       # 规则引擎
│   │   │   ├── DocumentController.java   # 文书管理
│   │   │   └── UserController.java       # 用户管理
│   │   ├── service/             # 业务层
│   │   │   ├── impl/            # 实现类
│   │   ├── mapper/              # 数据层 (MyBatis-Plus)
│   │   ├── entity/              # 实体类
│   │   │   ├── User.java
│   │   │   ├── CaseInfo.java
│   │   │   └── RiskWarning.java
│   │   ├── config/              # 配置类
│   │   │   ├── SecurityConfig.java       # 安全配置
│   │   │   ├── MybatisPlusConfig.java     # MyBatis配置
│   │   │   ├── RedisConfig.java           # Redis配置
│   │   │   └── SwaggerConfig.java         # API文档
│   │   ├── algorithm/           # 算法模块
│   │   │   ├── NLPAnalyzer.java   # NLP文本分析
│   │   │   ├── RiskDetector.java  # 异常检测
│   │   │   └── DocumentParser.java # 文书解析
│   │   ├── graph/               # Neo4j知识图谱
│   │   │   ├── KnowledgeGraphService.java
│   │   │   └── GraphRepository.java
│   │   └── utils/               # 工具类
│   ├── src/main/resources/
│   │   ├── application.yml       # 主配置
│   │   ├── application-dev.yml   # 开发环境
│   │   └── mapper/               # MyBatis XML
│   ├── pom.xml                  # Maven依赖
│   └── Dockerfile               # 容器化
│
├── web_frontend/                # Vue3 + Element Plus Web端
│   ├── src/
│   │   ├── api/                 # API接口
│   │   │   ├── user.js
│   │   │   ├── case.js
│   │   │   ├── warning.js
│   │   │   └── rule.js
│   │   ├── components/          # 公共组件
│   │   │   ├── Layout.vue       # 布局组件
│   │   │   └── StatCard.vue     # 统计卡片
│   │   ├── views/               # 页面
│   │   │   ├── dashboard/       # 数据看板
│   │   │   ├── case/            # 案件管理
│   │   │   │   └── index.vue
│   │   │   ├── warning/         # 风险预警
│   │   │   │   └── index.vue
│   │   │   ├── rule/            # 规则引擎
│   │   │   └── user/            # 用户管理
│   │   ├── router/              # 路由
│   │   ├── store/               # Pinia状态管理
│   │   ├── utils/               # 工具函数
│   │   ├── App.vue
│   │   └── main.js
│   ├── package.json
│   └── vite.config.js
│
└── miniprogram/                 # 微信小程序端
    ├── pages/
    │   ├── index/               # 首页
    │   ├── warning/             # 预警中心
    │   ├── case/                # 案件查询
    │   └── mine/                # 个人中心
    ├── components/              # 组件
    ├── utils/                   # 工具
    ├── api/                     # 接口封装
    ├── app.js
    ├── app.json
    ├── app.wxss
    └── project.config.json
```

## 🎯 核心功能

### 1. 案件全流程管理
- 案件创建与立案
- 流程节点跟踪
- 办案进度监控
- 文书自动生成

### 2. 风险智能预警
- 实时风险识别
- 多级预警推送
- 可视化风险图谱
- 异常行为检测

### 3. 规则引擎配置
- 可视化规则配置
- 条件表达式编辑
- 规则版本管理
- 触发阈值设置

### 4. 知识图谱（Neo4j）
- 法律关系建模
- 案例关联分析
- 证据链可视化
- 智能推荐

## 🚀 快速开始

### 环境要求
- JDK 17+
- MySQL 8.0+
- Redis 6+
- Neo4j 5+ (可选，知识图谱功能)

### 1. 数据库初始化
```sql
-- 导入数据库脚本
mysql -u root -p < docs/数据库设计.sql
```

### 2. 后端启动
```bash
cd government_edition/backend

# 配置数据库连接（修改 application.yml）
# 修改以下配置:
# spring.datasource.url, username, password
# spring.redis.host, port
# neo4j.uri, username, password

# 编译打包
mvn clean package

# 运行
mvn spring-boot:run
# 或
java -jar target/government-edition-backend-1.0.0.jar

# 服务访问: http://localhost:8080/api
```

### 3. Web前端启动
```bash
cd government_edition/web_frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 访问: http://localhost:3000
```

### 4. 小程序端启动
```bash
cd government_edition/miniprogram

# 使用微信开发者工具打开该目录
# 在工具中编译运行

# 需在 project.config.json 中配置自己的 AppID
```

## 🔧 配置说明

### 后端配置（application.yml）
```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/legal_gov
    username: root
    password: your_password

  redis:
    host: localhost
    port: 6379

jwt:
  secret: your_secret_key
  expiration: 86400000
```

### 前端环境变量
在 `web_frontend/.env` 中配置：
```
VITE_API_BASE_URL=http://localhost:8080/api
```

## 📊 技术栈

| 层级 | 技术选型 | 说明 |
|------|----------|------|
| 后端框架 | Spring Boot 3.x | 企业级Java框架 |
| ORM | MyBatis-Plus | 数据访问层 |
| 数据库 | MySQL 8.0 | 关系型存储 |
| 图数据库 | Neo4j 5.x | 知识图谱 |
| 缓存 | Redis 6.x | 会话缓存 |
| 安全 | Spring Security + JWT | 认证授权 |
| 前端框架 | Vue 3 + Composition API | 渐进式框架 |
| UI组件 | Element Plus | 组件库 |
| 状态管理 | Pinia | 轻量级状态管理 |
| 图表 | ECharts 5 | 数据可视化 |
| 构建工具 | Vite 5 | 极速构建 |

## 🔐 接口认证

所有API请求需在Header中携带JWT Token：
```
Authorization: Bearer {token}
```

获取Token方式：
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "password"
}
```

## 📁 数据库设计

主要数据表：
- `sys_user` - 系统用户
- `case_info` - 案件信息
- `case_process` - 案件流程
- `risk_warning` - 风险预警
- `rule_engine` - 规则引擎
- `document_template` - 文书模板

详见 `docs/数据库设计.sql`

## 🧪 测试

### 后端测试
```bash
cd government_edition/backend
mvn test
```

### 前端测试
```bash
cd government_edition/web_frontend
npm run test
```

## 🐳 容器化部署

### 后端
```bash
cd government_edition/backend
docker build -t legal-gov-backend .
docker run -d -p 8080:8080 --name gov-backend legal-gov-backend
```

### 前端
```bash
cd government_edition/web_frontend
npm run build
# 将dist目录部署到Nginx
```

## 📝 开发规范

### 代码风格
- Java代码遵循Alibaba Java规范
- Vue组件使用Composition API
- 提交前执行 `npm run lint`

### 分支管理
```
main          # 主分支，生产环境
develop       # 开发分支
feature/*     # 功能分支
hotfix/*      # 热修复分支
```

### 提交规范
```
feat: 新功能
fix: 修复bug
docs: 文档更新
style: 代码格式
refactor: 重构
test: 测试
chore: 构建/工具变更
```

## 🤝 贡献指南

1. Fork 本项目
2. 创建 feature 分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'feat: add amazing feature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

## 📄 许可证

MIT License

## 📞 联系方式

项目负责人: [姓名]
邮箱: [邮箱地址]
