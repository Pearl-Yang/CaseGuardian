# JianGuanJia Legal Platform - API Documentation

检管家平台 API 接口文档

## 生成文档

### 静态HTML文档

```bash
cd government_edition
python generate_api_docs.py
```

生成的文档位于 `api_docs/index.html`

### 启动在线服务器

```bash
cd government_edition
python api_docs_server.py
```

访问 http://127.0.0.1:5000 查看在线文档

## API模块

| 模块 | 路径 | 说明 |
|------|------|------|
| Auth | /v1/auth | 用户认证 |
| User | /user | 用户管理 |
| Case | /case | 案件管理 |
| TimeLimit | /time-limit | 案件时效 |
| Assessment | /assessment | 考核管理 |
| Document | /api/document-auto | 文书生成 |
| CardFill | /api/card-fill | 案卡回填 |
| AIAssistant | /api/ai-assistant | AI助手 |
| Dashboard | /dashboard | 数据大屏 |
| Todo | /todo | 待办事项 |

## Swagger/OpenAPI

Spring Boot项目已集成SpringDoc，支持以下端点：

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- OpenAPI YAML: http://localhost:8080/v3/api-docs.yaml

## 文档结构

```
api_docs/
├── index.html          # HTML文档主页
├── api.json            # JSON格式API数据
└── README.md           # 本文档
```

## 更新文档

当Java代码变更后，重新运行生成脚本：

```bash
python generate_api_docs.py
```

## API统计

- **20个Controller**
- **200+个API端点**
- 覆盖用户认证、案件管理、考核管理、文书生成等核心功能
