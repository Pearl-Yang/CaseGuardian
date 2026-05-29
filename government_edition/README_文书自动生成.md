# 文书自动生成系统使用指南

## 一、系统概述

本文书自动生成系统基于最高人民检察院《人民检察院刑事诉讼法律文书格式样本（2020年版）》设计，支持检察院各类法律文书的自动生成、版本管理、矛盾检测等功能。

### 核心功能

1. **文书模板管理** - 支持起诉书、不起诉决定书、起诉意见书等多种文书模板
2. **智能填充** - 从案件数据自动提取信息填充模板变量
3. **实时预览** - 所见即所得的文书预览功能
4. **版本管理** - 完整的文书版本控制与回溯
5. **矛盾检测** - 基于"七何要素"的智能矛盾检测

## 二、文书模板类型

| 模板代码 | 模板名称 | 适用场景 |
|---------|---------|---------|
| INDICTMENT_2020 | 刑事起诉书（标准版） | 检察院提起公诉 |
| NO_PROSECUTION_DECISION | 不起诉决定书 | 法定/酌定/证据不足不起诉 |
| PROSECUTION_OPINION | 起诉意见书 | 公安机关移送审查起诉 |
| ARREST_WARRANT | 批准逮捕决定书 | 检察院批准逮捕 |
| REVIEW_REPORT | 审查报告 | 案件审查报告 |

## 三、使用流程

### 3.1 初始化模板

首次使用时需要初始化默认模板：

```
POST /api/document-auto/templates/init
```

### 3.2 生成文书

#### 步骤1：选择模板

```
GET /api/document-auto/templates
GET /api/document-auto/templates/INDICTMENT_2020
```

#### 步骤2：获取变量定义

```
GET /api/document-auto/templates/{templateCode}/variables
```

#### 步骤3：预览文书

```
POST /api/document-auto/preview
{
    "templateCode": "INDICTMENT_2020",
    "variables": {
        "检察院名称": "江苏省某某市某某区人民检察院",
        "被告人姓名": "张三",
        "罪名": "盗窃",
        ...
    }
}
```

#### 步骤4：生成并保存

```
POST /api/document-auto/generate
{
    "caseId": 123,
    "templateCode": "INDICTMENT_2020",
    "variables": {...},
    "userId": 1,
    "userName": "检察官"
}
```

## 四、模板变量说明

### 起诉书模板变量

| 变量名 | 类型 | 必填 | 说明 |
|-------|------|-----|------|
| 检察院名称 | text | 是 | 检察院全称 |
| 文号 | text | 是 | 如：某检某刑诉〔2024〕1号 |
| 被告人姓名 | text | 是 | 被告人姓名 |
| 被告人性别 | select | 是 | 男/女 |
| 出生年月日 | date | 是 | 出生日期 |
| 身份证号码 | text | 是 | 18位身份证号 |
| 民族 | text | 是 | 如：汉族 |
| 文化程度 | select | 是 | 文盲/小学/初中/... |
| 住址 | text | 是 | 户籍所在地 |
| 罪名 | text | 是 | 指控罪名 |
| 案件事实 | textarea | 是 | 犯罪事实描述 |
| 证据段落 | textarea | 是 | 证据列举 |
| 受理法院 | text | 是 | 管辖法院 |
| 检察官姓名 | text | 是 | 签发检察官 |

## 五、数据库表结构

### 核心表

1. **document_template** - 文书模板表
2. **case_document** - 文书主表
3. **case_document_version** - 文书版本表
4. **document_contradiction** - 文书矛盾表
5. **evidence_contradiction** - 证据矛盾表

### 初始化SQL

```bash
# 执行数据库迁移脚本
mysql -u root -p database_name < backend/sql/V3__document_template.sql
```

## 六、前端路由

访问路径：`/document-auto` 或菜单中的"文书生成"

## 七、API接口

| 接口 | 方法 | 说明 |
|-----|------|-----|
| /api/document-auto/templates | GET | 获取模板列表 |
| /api/document-auto/templates/{code} | GET | 获取模板详情 |
| /api/document-auto/templates/{code}/variables | GET | 获取变量定义 |
| /api/document-auto/preview | POST | 预览文书 |
| /api/document-auto/generate | POST | 生成并保存 |
| /api/document-auto/categories | GET | 获取分类列表 |
| /api/document-auto/templates/init | POST | 初始化默认模板 |

## 八、矛盾检测规则

### 基于"七何要素"的矛盾检测

根据《刑事起诉书制作的原理与方法》中的"七何"要素：

1. **何人** - 被告人/当事人信息矛盾
2. **何时** - 时间要素矛盾
3. **何地** - 地点要素矛盾
4. **以何种方法** - 手段要素矛盾
5. **对何人** - 被害人/对象矛盾
6. **做了何种行为** - 行为要素矛盾
7. **导致何种后果** - 后果/金额要素矛盾

### 检测类型

| 类型 | 说明 | 严重程度 |
|-----|------|---------|
| amount | 金额矛盾 | error |
| date | 日期矛盾 | warning |
| party | 当事人矛盾 | error |
| crime | 罪名矛盾 | error |
| evidence | 证据矛盾 | warning |

## 九、最佳实践

1. **使用默认模板** - 系统提供的默认模板已符合最高检格式要求
2. **批量填充** - 从案件数据自动提取，减少手动输入
3. **定期检测** - 生成文书后使用矛盾检测功能进行校验
4. **版本管理** - 重要文书修改前先保存版本，便于回溯

## 十、技术栈

- **后端**：Spring Boot + MyBatis-Plus
- **前端**：Vue 3 + Element Plus
- **数据库**：MySQL 8.0
- **文档格式**：支持 PDF、DOCX、TXT

## 十一、注意事项

1. 模板中的 `{{变量名}}` 格式用于占位替换
2. 变量名区分大小写
3. 日期格式使用 `YYYY-MM-DD`
4. 金额建议使用中文大写或阿拉伯数字
