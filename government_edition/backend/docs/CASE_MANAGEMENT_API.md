# 案件管理系统 API 文档

## 一、系统概述

本案件管理系统基于法院办案全流程时间节点，为政法单位提供了完整的案件生命周期管理功能，包括：

- 案件流程阶段管理
- 时间期限跟踪与提醒
- 个人待办事项管理
- 消息推送与通知
- 案件统计与查询

系统严格遵循《中华人民共和国民事诉讼法》《中华人民共和国刑事诉讼法》《中华人民共和国行政诉讼法》的法定时间要求。

---

## 二、核心功能模块

### 2.1 案件管理 (CaseController)

#### 基础操作

**1. 分页查询案件列表**
```
GET /api/case/list
参数：
- page: 页码（默认1）
- pageSize: 每页大小（默认10）
- status: 案件状态（可选：PENDING, IN_PROGRESS, CLOSED, ARCHIVED）
- caseType: 案件类型（可选）
- handlerName: 承办人姓名（模糊查询）
- departmentId: 部门ID（可选）

返回：
{
  "list": [...],
  "total": 5,
  "page": 1,
  "pageSize": 10,
  "pages": 1
}
```

**2. 获取案件详情**
```
GET /api/case/{id}
返回：CaseInfo 对象
```

**3. 创建案件**
```
POST /api/case
请求体：
{
  "caseNo": "2024MS001",
  "caseName": "案件名称",
  "caseCategory": "CIVIL",  // CIVIL/CRIMINAL/ADMINISTRATIVE
  "caseType": "CONTRACT",   // 细分类型
  "court": "法院名称",
  "parties": "当事人信息",
  "facts": "案件事实",
  "handlerId": 1,
  "handlerName": "李法官",
  "departmentId": 2,
  "departmentName": "民事审判庭",
  "amount": 500000.00,
  "acceptDate": "2024-01-15"
}
返回：创建后的案件对象
```

**4. 更新案件**
```
PUT /api/case/{id}
请求体：同创建
```

**5. 删除案件**
```
DELETE /api/case/{id}
```

**6. 结案**
```
POST /api/case/{id}/close
```

**7. 归档**
```
POST /api/case/{id}/archive
```

### 2.2 案件阶段管理

**1. 获取案件所有阶段**
```
GET /api/case/{id}/stages
返回：[CaseStage] 数组
```

**2. 获取当前阶段**
```
GET /api/case/{id}/current-stage
返回：CaseStage 对象
```

**3. 更新案件阶段**
```
PUT /api/case/{id}/stage
参数：
- stageCode: 阶段代码（FILING, PRE_TRIAL, TRIAL, JUDGMENT, APPEAL, EXECUTION, CLOSED）
- startDate: 开始日期（可选）
- remark: 备注
```

**4. 推进到下一阶段**
```
POST /api/case/{id}/advance-stage?remark=备注
自动完成当前阶段并开始下一阶段
```

### 2.3 案件期限跟踪

**1. 获取案件期限概览**
```
GET /api/case/{id}/deadlines
返回：
{
  "pending": [...],     // 待处理节点
  "overdue": [...],     // 已逾期节点
  "completed": [...],   // 已完成节点
  "pendingCount": 5,
  "overdueCount": 0,
  "completedCount": 8
}
```

**2. 获取案件进度**
```
GET /api/case/{id}/progress
返回：
{
  "progress": 45,
  "caseId": 1
}
```

### 2.4 待办事项管理 (TodoController)

**1. 获取用户待办列表（分页）**
```
GET /api/todo/list
参数：
- userId: 用户ID（必填）
- page: 页码
- pageSize: 每页大小
- status: 状态（可选）
- priority: 优先级（可选）

返回：分页的待办列表
```

**2. 获取所有待办**
```
GET /api/todo/all?userId=3
```

**3. 获取今日待办**
```
GET /api/todo/today?userId=3
```

**4. 获取逾期待办**
```
GET /api/todo/overdue?userId=3
```

**5. 获取待办统计**
```
GET /api/todo/stats?userId=3
返回：
{
  "todoCount": 5,
  "inProgressCount": 2,
  "completedCount": 10,
  "overdueCount": 1,
  "todayCount": 3
}
```

**6. 获取案件的待办**
```
GET /api/todo/case/{caseId}
```

**7. 创建待办**
```
POST /api/todo
请求体：
{
  "title": "准备开庭材料",
  "content": "详细描述",
  "caseId": 1,
  "caseNo": "2024MS001",
  "caseName": "案件名称",
  "todoType": "TRIAL",        // GENERAL/FILING/TRIAL/DOCUMENT/HEARING/APPEAL/OTHER
  "priority": "HIGH",         // LOW/MEDIUM/HIGH/URGENT
  "dueDate": "2024-03-15",
  "dueTime": "2024-03-15T09:00:00",
  "userId": 3,
  "userName": "李法官",
  "assigneeId": 3,
  "assigneeName": "李法官"
}
```

**8. 更新待办**
```
PUT /api/todo/{id}
请求体：同创建（不含id）
```

**9. 完成任务**
```
POST /api/todo/{id}/complete?completionNote=完成说明
```

**10. 取消待办**
```
POST /api/todo/{id}/cancel
```

**11. 批量完成任务**
```
POST /api/todo/batch/complete
请求体：[id1, id2, id3]
```

**12. 获取即将到期待办**
```
GET /api/todo/upcoming?userId=3
返回：未来3天内的待办列表
```

### 2.5 消息推送管理 (MessageController)

**1. 获取用户消息列表**
```
GET /api/message/list
参数：
- userId: 用户ID
- page: 页码
- pageSize: 每页大小
- messageType: 消息类型（可选）
- unreadOnly: 是否仅未读

返回：消息列表
```

**2. 获取未读消息数**
```
GET /api/message/unread-count?userId=3
```

**3. 获取消息详情**
```
GET /api/message/{id}
```

**4. 发送消息**
```
POST /api/message/send
请求体：
{
  "title": "消息标题",
  "content": "消息内容",
  "messageType": "DEADLINE_REMIND",
  "receiverId": 3,
  "receiverName": "李法官",
  "channel": "SYSTEM"
}
```

**5. 发送案件相关消息**
```
POST /api/message/send/case
请求体（扩展）：
{
  "title": "...",
  "content": "...",
  "caseId": 1,
  "caseNo": "2024MS001",
  "receiverId": 3,
  "receiverName": "李法官",
  "channel": "SYSTEM"
}
```

**6. 标记消息已读**
```
POST /api/message/{id}/read
```

**7. 批量标记已读**
```
POST /api/message/batch/read
请求体：[id1, id2, ...]
```

**8. 删除消息**
```
DELETE /api/message/{id}?userId=3
```

**9. 获取系统通知**
```
GET /api/message/system?userId=3
```

---

## 三、案件流程阶段定义

### 3.1 阶段代码

| 代码 | 名称 | 描述 |
|------|------|------|
| FILING | 立案阶段 | 立案审查、受理通知 |
| PRE_TRIAL | 审理前准备 | 送达、答辩、举证 |
| TRIAL | 开庭审理 | 法庭调查、辩论 |
| JUDGMENT | 裁判阶段 | 评议、判决、送达 |
| APPEAL | 上诉阶段 | 上诉、二审 |
| EXECUTION | 执行阶段 | 强制执行 |
| CLOSED | 结案归档 | 归档 |

### 3.2 案件分类

| 分类 | 代码 | 说明 |
|------|------|------|
| 民事 | CIVIL | 民事案件 |
| 刑事 | CRIMINAL | 刑事案件 |
| 行政 | ADMINISTRATIVE | 行政案件 |

### 3.3 案件类型细分

**民事案件类型：**
- CONTRACT - 合同纠纷
- TORT - 侵权纠纷
- FAMILY - 婚姻家庭
- LABOR - 劳动争议
- PROPERTY - 物权纠纷
- INHERITANCE - 继承纠纷

**刑事案件类型：**
- CRIMINAL_PUBLIC - 公诉案件
- CRIMINAL_PRIVATE - 自诉案件

### 3.4 案件状态

| 状态 | 代码 | 说明 |
|------|------|------|
| 待处理 | PENDING | 等待立案或受理 |
| 进行中 | IN_PROGRESS | 正在审理中 |
| 已结案 | CLOSED | 案件已结案 |
| 已归档 | ARCHIVED | 已归档 |

---

## 四、时间期限与提醒

### 4.1 法定时限

系统内置各阶段的标准法定时限：

| 阶段 | 节点 | 法定时限 | 提前提醒 |
|------|------|----------|----------|
| 立案 | 起诉材料审查 | 7日 | 3日 |
| 立案 | 决定立案 | 7日 | 2日 |
| 审理前准备 | 送达起诉状 | 5日 | 2日 |
| 审理前准备 | 被告答辩 | 15日 | 5日 |
| 开庭 | 送达开庭传票 | 3日 | 1日 |
| 裁判 | 合议庭评议 | 5日 | 2日 |
| 裁判 | 宣告判决 | 10日 | 3日 |
| 上诉 | 上诉期（判决） | 15日 | 5日 |

### 4.2 自动提醒机制

系统内置定时任务，自动检查并发送提醒：

1. **每小时检查**：
   - 即将到期的期限节点（3天内）
   - 逾期的期限节点

2. **每天9点**：
   - 发送当日待办事项提醒

3. **提醒渠道**：
   - 站内消息（SYSTEM）
   - 邮件（EMAIL）
   - 短信（SMS）
   - 微信（WECHAT）

---

## 五、待办事项类型

| 类型 | 代码 | 说明 |
|------|------|------|
| 通用 | GENERAL | 普通待办 |
| 立案相关 | FILING | 立案相关任务 |
| 审判相关 | TRIAL | 审判相关任务 |
| 文书相关 | DOCUMENT | 文书撰写 |
| 听证相关 | HEARING | 听证/开庭 |
| 上诉相关 | APPEAL | 上诉相关 |
| 其他 | OTHER | 其他 |

**优先级：**
- LOW - 低
- MEDIUM - 中
- HIGH - 高
- URGENT - 紧急

---

## 六、消息类型

| 类型 | 代码 | 说明 |
|------|------|------|
| 期限提醒 | DEADLINE_REMIND | 案件期限/待办提醒 |
| 案件更新 | CASE_UPDATE | 案件状态/阶段更新 |
| 新案件 | NEW_CASE | 新案件分配 |
| 系统通知 | SYSTEM_NOTICE | 系统公告 |

---

## 七、数据库表结构

### 7.1 主要数据表

**1. case_info** - 案件信息
- id, case_no, case_name, case_type, case_category
- status, handler_id, handler_name, department_id
- accept_date, filing_date, closed_date
- amount, facts, parties, judgment_result

**2. case_stage** - 案件阶段
- id, case_id, stage_code, stage_name
- stage_order, start_date, end_date, status

**3. case_deadline** - 案件期限节点
- id, case_id, stage_code, node_name
- legal_deadline_days, deadline_date
- remind_ahead_days, first_remind_time, second_remind_time, status

**4. todo_item** - 待办事项
- id, title, content, case_id, case_no
- todo_type, priority, due_date, due_time
- user_id, user_name, assignee_id, status
- is_reminded, remind_time

**5. message_push** - 消息推送
- id, title, content, message_type
- case_id, case_no, priority
- receiver_id, receiver_name, send_time, read_time
- status, channel

**6. case_subscription** - 案件订阅
- id, user_id, case_id, subscribe_type, notify_method, enabled

### 7.2 系统表

**sys_user** - 用户表（已存在）
- id, username, password, real_name
- role: ADMIN, DEPT_HEAD, CASE_HANDLER, SUPERVISOR
- department_id, department, is_department_head, status

---

## 八、快速开始

### 8.1 数据库初始化

```bash
# 连接到MySQL数据库
mysql -u root -p

# 执行初始化脚本
source /path/to/init_case_management.sql
```

### 8.2 启动应用

```bash
cd government_edition/backend
mvn spring-boot:run
```

### 8.3 访问接口

```
基础路径：http://localhost:8080/api
健康检查：http://localhost:8080/api/actuator/health
```

### 8.4 默认测试账号

| 用户名 | 密码 | 角色 | 部门 |
|--------|------|------|------|
| admin | 123456 | 系统管理员 | 系统管理部 |
| dept_head1 | 123456 | 部门负责人 | 民事审判庭 |
| handler1 | 123456 | 案件受理人 | 民事审判庭 |
| handler2 | 123456 | 案件受理人 | 刑事审判庭 |

---

## 九、API调用示例

### 9.1 获取个人待办案件

```javascript
// 查询ID=3的用户（李法官）的进行中案件
GET /api/case/my/pending?userId=3&page=1&pageSize=10

// 查询已结案案件
GET /api/case/my/closed?userId=3&page=1&pageSize=10
```

### 9.2 根据承办人查询案件

```javascript
// 查询"李法官"承办的所有案件
GET /api/case/search/handler?handlerName=李法官&page=1&pageSize=10
```

### 9.3 获取案件统计

```javascript
// 获取全平台案件统计
GET /api/case/statistics

// 获取指定部门的案件统计
GET /api/case/statistics?departmentId=2
```

### 9.4 创建待办事项

```javascript
POST /api/todo
{
  "title": "准备开庭材料",
  "content": "整理2024MS001案的开庭所需材料",
  "caseId": 1,
  "caseNo": "2024MS001",
  "caseName": "王某与李某合同纠纷案",
  "todoType": "TRIAL",
  "priority": "HIGH",
  "dueDate": "2024-03-15",
  "userId": 3,
  "userName": "李法官",
  "assigneeId": 3,
  "assigneeName": "李法官"
}
```

### 9.5 推进案件阶段

```javascript
// 将案件推进到下一阶段
POST /api/case/1/advance-stage?remark=完成一审判决
```

### 9.6 获取案件期限概览

```javascript
GET /api/case/1/deadlines
```

---

## 十、权限说明

### 10.1 角色权限

| 角色 | 权限说明 |
|------|----------|
| ADMIN | 系统管理员，可管理所有用户和案件 |
| DEPT_HEAD | 部门负责人，可查看本部门所有案件 |
| CASE_HANDLER | 案件受理人，可查看和处理分配的案件 |
| SUPERVISOR | 监管人员，可查看所有案件 |

### 10.2 数据权限

- 个人案件：只能查看自己承办的案件
- 部门案件：可查看本部门所有案件（部门负责人）
- 部门管理：可按部门查询案件统计

---

## 十一、技术规格

### 11.1 技术栈

- **后端框架**：Spring Boot 3.x
- **数据库**：MySQL 8.0 + MyBatis-Plus
- **缓存**：Redis
- **安全**：Spring Security + JWT
- **任务调度**：Spring Task @Scheduled

### 11.2 数据模型

- 实体类：Lombok
- Mapper接口：MyBatis-Plus
- 分页：MyBatis-Plus Page
- 逻辑删除：@TableLogic

---

## 十二、注意事项

1. 所有时间计算遵循法定期间计算规则
2. 期限提醒每小时自动检查一次
3. 待办事项每日9点自动提醒
4. 消息一旦发送即视为已发送，不可撤回
5. 案件结案后状态变为 CLOSED，不能再推进阶段

---

**文档版本**：v1.0
**最后更新**：2024-01-01
**适用版本**：government_edition
