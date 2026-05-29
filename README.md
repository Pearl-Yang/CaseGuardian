# 检察院文书校验与管理系统

## 项目介绍

本项目是一套完整的检察院文书校验与管理系统，实现了以下核心功能：

### 1. 文书校验模块
- **内容一致性校验**：检查文书中的案件编号、当事人信息、日期逻辑等是否一致
- **语病与法条校验**：检查语法错误、法条引用准确性、罪名表述规范性
- **格式与文字校验**：检查标题格式、落款格式、错别字、标点符号等
- **要素完整性校验**：检查文书是否包含法定必备要素
- **程序性事项校验**：检查审批流程、签批权限、送达时限等

### 2. 校验模式
- **强制校验**：关键问题不整改无法提交
- **提示校验**：轻微问题仅提示，不阻断流程

### 3. 文书管理模块
- 文书创建、编辑、删除
- 文书版本管理
- 文书对比功能
- 审批流程管理
- 多条件检索和统计

## 技术栈

### 后端
- Java 17
- Spring Boot 3.2
- MyBatis-Plus 3.5
- PostgreSQL 15
- Redis 7
- Flowable 6.8

### 前端
- Vue 3 + Composition API
- TypeScript
- Element Plus
- Vite 5
- ECharts

## 项目结构

```
LawyerAssistant/
├── database/           # 数据库脚本
│   └── schema.sql      # 数据库初始化脚本
├── backend/           # 后端项目
│   ├── src/main/java/com/lawyer/document/
│   │   ├── controller/     # 控制器
│   │   ├── service/        # 服务层
│   │   ├── mapper/         # 数据访问层
│   │   ├── entity/         # 实体类
│   │   ├── validator/      # 校验引擎
│   │   │   ├── impl/       # 校验器实现
│   │   │   └── result/     # 校验结果模型
│   │   └── common/         # 公共类
│   └── src/main/resources/
│       └── application.yml # 配置文件
├── frontend/           # 前端项目
│   └── src/
│       ├── api/           # API接口
│       ├── components/    # 组件
│       ├── router/        # 路由
│       ├── stores/        # 状态管理
│       ├── utils/         # 工具类
│       └── views/         # 页面
└── 技术方案.md          # 详细技术方案
```

## 快速开始

### 1. 环境要求
- JDK 17+
- Node.js 18+
- PostgreSQL 15+
- Redis 7+

### 2. 后端启动

```bash
# 创建数据库
createdb -U postgres lawyer_assistant

# 导入数据库脚本
psql -U postgres -d lawyer_assistant -f database/schema.sql

# 启动后端
cd backend
./mvnw spring-boot:run
```

### 3. 前端启动

```bash
cd frontend
npm install
npm run dev
```

### 4. 访问系统
- 前端地址: http://localhost:3000
- 后端API: http://localhost:8080/api

## API文档

### 文书管理

| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /documents | 创建文书 |
| GET | /documents/{id} | 获取文书详情 |
| PUT | /documents/{id} | 更新文书 |
| DELETE | /documents/{id} | 删除文书 |
| POST | /documents/{id}/validate | 校验文书 |
| POST | /documents/{id}/submit | 提交审批 |
| GET | /documents/{id}/versions | 获取版本列表 |
| GET | /documents/{id}/compare | 版本对比 |

### 校验规则

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /validation-rules | 获取规则列表 |
| POST | /validation-rules | 创建规则 |
| PUT | /validation-rules/{id} | 更新规则 |
| DELETE | /validation-rules/{id} | 删除规则 |
| POST | /validation-rules/{id}/enable | 启用规则 |
| POST | /validation-rules/{id}/disable | 禁用规则 |

## 校验规则说明

### 内容一致性校验 (CONSISTENCY)
- CONSIST_001: 案件编号一致性
- CONSIST_002: 当事人信息一致性
- CONSIST_003: 日期逻辑一致性
- CONSIST_004: 金额数字一致性
- CONSIST_005: 犯罪事实一致性

### 语病与法条校验 (GRAMMAR_LAW)
- GRAM_001: 法条引用准确性
- GRAM_002: 条文序号正确性
- GRAM_003: 罪名表述规范性
- GRAM_004: 语句通顺性
- GRAM_005: 法律术语准确性

### 格式与文字校验 (FORMAT_TEXT)
- FORMAT_001: 标题格式规范
- FORMAT_002: 落款格式规范
- FORMAT_003: 错别字检测
- FORMAT_004: 标点符号规范
- FORMAT_005: 页码格式规范

### 要素完整性校验 (ELEMENT_COMPLETE)
- ELEM_001: 起诉书必备要素
- ELEM_002: 审查报告必备要素
- ELEM_003: 权利告知完整性
- ELEM_004: 证据说明完整性
- ELEM_005: 监督事项完整性

### 程序性事项校验 (PROCEDURE)
- PROC_001: 审批流程完整性
- PROC_002: 签批权限校验
- PROC_003: 送达时限校验
- PROC_004: 未审先发检查
- PROC_005: 文书编号唯一性

## License

MIT License
