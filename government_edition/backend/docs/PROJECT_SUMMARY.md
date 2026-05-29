# 案件管理系统 - 项目总结

## 项目概述

基于法院办案全流程时间节点与法律文书需求，为政法事业单位版（government_edition）开发了一套完整的案件管理系统。系统涵盖案件生命周期管理、时间期限跟踪、个人待办事项、消息推送等核心功能。

---

## 一、已完成的核心功能

### 1. 案件流程阶段管理 (CaseFlowService)

**功能特性：**
- 自动初始化案件阶段（根据案件类型）
- 支持民事、刑事、行政三种案件分类
- 每个案件7个标准阶段：立案、审理前准备、开庭审理、裁判、上诉、执行、结案归档
- 实时跟踪案件进度百分比
- 支持推进案件到下一阶段

**关键接口：**
- `initializeCaseStages()` - 初始化案件阶段
- `advanceToNextStage()` - 推进到下一阶段
- `getCaseProgressPercentage()` - 获取进度
- `getCaseDeadlineOverview()` - 获取期限概览

### 2. 案件时间期限跟踪 (CaseDeadline)

**功能特性：**
- 为每个阶段创建详细的时间节点
- 记录法定时限和实际截止日期
- 支持设置提前提醒天数
- 自动状态更新（PENDING → COMPLETED/OVERDUE）
- 根据法定时效生成提醒

**内置节点示例（民事案件）：**
- 立案阶段：起诉材料审查（7日）、决定立案（7日）、送达通知（5日）
- 审理前准备：送达起诉状（5日）、被告答辩（15日）、确定举证期限（15日）
- 开庭审理：送达开庭传票（3日）、法庭调查、法庭辩论
- 裁判阶段：合议庭评议（5日）、宣告判决（10日）、送达判决书（10日）
- 上诉阶段：上诉期（15日判决/10日裁定）

### 3. 个人待办事项管理 (TodoService)

**功能特性：**
- 个人待办列表（今日、待处理、逾期、已完成）
- 支持案件关联
- 紧急程度分级（LOW/MEDIUM/HIGH/URGENT）
- 待办类型分类（立案、审判、文书、听证、上诉等）
- 自动识别逾期待办
- 批量操作（完成任务、取消）

**关键统计：**
- 待处理数量
- 进行中数量
- 已完成数量
- 逾期数量
- 今日到期数量

### 4. 消息推送系统 (MessagePushService)

**功能特性：**
- 多种消息类型：期限提醒、案件更新、新案件分配、系统通知
- 支持多渠道推送：系统消息、邮件、短信、微信
- 消息状态跟踪：PENDING → SENT → DELIVERED → READ
- 批量发送消息
- 未读消息统计

**应用场景：**
- 案件期限即将到期提醒
- 案件阶段变更通知
- 新案件分配通知
- 系统公告和维护通知

### 5. 自动定时任务 (DeadlineReminderTask)

**定时检查机制：**

| 任务 | 触发时间 | 功能 |
|------|----------|------|
| 检查即将到期期限 | 每小时整点 | 扫描未来3天到期的期限节点，发送提醒 |
| 检查逾期待办 | 每小时30分 | 扫描逾期的待办事项，发送逾期警告 |
| 每日待办提醒 | 每天9点 | 向所有活跃用户发送当日待办汇总 |

### 6. 案件查询与统计

**查询能力：**
- 根据承办人姓名模糊查询案件
- 按部门查询案件
- 按案件状态筛选（待处理/进行中/已结案/已归档）
- 个人案件视图（我的待办案件、我的已结案案件）

**统计能力：**
- 各状态案件数量统计
- 按案件分类统计
- 部门案件统计
- 承办人工作量统计

---

## 二、数据库设计

### 新建数据表（6张）

| 表名 | 说明 | 关键字段 |
|------|------|----------|
| case_stage | 案件流程阶段 | case_id, stage_code, stage_order, status |
| case_deadline | 案件时间期限 | case_id, node_name, deadline_date, status |
| todo_item | 个人待办事项 | user_id, case_id, due_date, priority, status |
| message_push | 消息推送记录 | receiver_id, message_type, send_time, read_time |
| case_subscription | 案件订阅 | user_id, case_id, subscribe_type, enabled |
| 扩展字段 | case_info表 | case_category, handler_name, department_id, status等 |

### 扩展表

- **case_info**：新增15个字段，完善案件元数据

---

## 三、API接口清单

### 控制器类（3个）

1. **CaseController** - 案件管理（18个接口）
   - 基础CRUD：list, get, create, update, delete
   - 阶段管理：stages, current-stage, update-stage, advance-stage
   - 期限查询：deadlines, progress
   - 状态变更：close, archive
   - 个人案件：my/pending, my/closed
   - 查询统计：search/handler, department/{id}, statistics

2. **TodoController** - 待办事项（15个接口）
   - 列表查询：list, all, today, overdue, upcoming
   - 统计：stats
   - 案件关联：case/{caseId}
   - 增删改：create, update, complete, cancel
   - 批量操作：batch/complete, batch

3. **MessageController** - 消息推送（13个接口）
   - 列表：list, system, unread-count
   - 发送：send, send/case
   - 状态：read, batch/read
   - 删除：delete, batch

**总计：46个API接口**

---

## 四、技术实现细节

### 4.1 服务层设计

**三层架构：**
- Interface层：定义业务契约
- Impl层：实现具体业务逻辑
- 事务管理：@Transactional注解

**核心服务：**
- CaseFlowService - 案件流程管理（26个方法）
- TodoService - 待办事项管理（11个方法）
- MessagePushService - 消息推送管理（12个方法）

### 4.2 数据访问层

**Mapper接口：**
- CaseInfoMapper - 案件信息查询（8个自定义方法）
- CaseStageMapper - 阶段查询（4个方法）
- CaseDeadlineMapper - 期限查询（4个方法）
- TodoItemMapper - 待办查询（2个自定义方法）
- MessagePushMapper - 消息查询（3个方法）

**XML映射文件：** 6个XML文件，包含复杂查询和统计

### 4.3 定时任务

**配置：** 在GovernmentApplication添加@EnableScheduling

**三个定时任务：**
1. `checkDeadlineReminders` - 每小时检查即将到期期限
2. `checkOverdueTodos` - 每小时检查逾期待办
3. `sendDailyTodoReminder` - 每日9点发送待办汇总

---

## 五、测试数据

系统内置丰富的测试数据：

- **5个测试用户**：admin、dept_head1、handler1-3
- **5个测试案件**：2个民事、1个刑事、1个行政、1个待立案
- **30+个案件阶段**：覆盖所有测试案件的完整阶段链
- **20+个期限节点**：模拟真实办案流程
- **5个待办事项**：涵盖不同类型和优先级
- **4条消息记录**：各种消息类型
- **8条订阅记录**：用户关注案件

---

## 六、与需求文档的对应关系

| 需求 | 实现模块 | 功能点 |
|------|----------|--------|
| 同步办案阶段和时间期限 | CaseFlowService, CaseStage, CaseDeadline | 自动生成阶段和期限，支持推进 |
| 期限内设置提醒进行消息推送 | DeadlineReminderTask, MessagePushService | 定时检查、自动发送提醒 |
| 个人待办案件 | TodoController, TodoService | 个人待办列表、今日待办、逾期待办 |
| 已结案案件查询 | CaseController - getClosedCases | 支持按状态筛选 |
| 个人案件管理 | CaseController - my/pending, my/closed | 按承办人查询 |
| 部门案件管理 | CaseController - department/{id} | 按部门查询 |
| 按承办人姓名查询 | CaseController - search/handler | 模糊查询承办人 |
| 查看案件阶段 | CaseController - getCaseStages | 获取完整阶段链 |

---

## 七、API端点清单

### 案件管理 (CaseController)
```
GET    /api/case/list
GET    /api/case/{id}
POST   /api/case
PUT    /api/case/{id}
DELETE /api/case/{id}

GET    /api/case/{id}/stages
GET    /api/case/{id}/current-stage
PUT    /api/case/{id}/stage
POST   /api/case/{id}/advance-stage

GET    /api/case/{id}/deadlines
GET    /api/case/{id}/progress
POST   /api/case/{id}/close
POST   /api/case/{id}/archive

GET    /api/case/my/pending
GET    /api/case/my/closed
GET    /api/case/search/handler?handlerName=xxx
GET    /api/case/department/{departmentId}
GET    /api/case/statistics
```

### 待办事项 (TodoController)
```
GET    /api/todo/list?userId=&status=&priority=
GET    /api/todo/all?userId=
GET    /api/todo/today?userId=
GET    /api/todo/overdue?userId=
GET    /api/todo/stats?userId=
GET    /api/todo/case/{caseId}
GET    /api/todo/upcoming?userId=

POST   /api/todo
PUT    /api/todo/{id}
POST   /api/todo/{id}/complete
POST   /api/todo/{id}/cancel
POST   /api/todo/batch/complete
```

### 消息推送 (MessageController)
```
GET    /api/message/list?userId=&messageType=&unreadOnly=
GET    /api/message/unread-count?userId=
GET    /api/message/{id}
GET    /api/message/system?userId=

POST   /api/message/send
POST   /api/message/send/case
POST   /api/message/{id}/read
POST   /api/message/batch/read
DELETE /api/message/{id}?userId=
DELETE /api/message/batch
```

---

## 八、启动指南

### 8.1 数据库准备

```sql
-- 导入初始化脚本
mysql -u root -p legal_gov < init_case_management.sql
```

### 8.2 后端启动

```bash
cd government_edition/backend
# 确保MySQL、Redis已启动
mvn spring-boot:run
```

### 8.3 配置检查

检查 `application.yml`：
- 数据库连接：jdbc:mysql://localhost:3306/legal_gov
- Redis连接：localhost:6379
- Neo4j连接（可选）：bolt://localhost:7687

---

## 九、后续扩展建议

### 9.1 功能扩展

1. **权限控制细化**
   - 添加@PreAuthorize注解控制接口权限
   - 实现基于角色的数据权限过滤

2. **文书管理集成**
   - 与现有CaseDocument模块集成
   - 文书生成与模板管理

3. **知识图谱**
   - 利用Neo4j实现案件关联分析
   - 当事人关系图谱

4. **移动端支持**
   - 微信小程序推送
   - 移动端审批

5. **高级统计**
   - 可视化报表（ECharts）
   - 工作量分析
   - 案件趋势预测

6. **智能预警**
   - 逾期风险预测
   - 异常检测
   - 智能推荐承办人

### 9.2 性能优化

1. 添加Redis缓存层（已配置）
2. 批量操作优化
3. 分页查询优化
4. 异步消息发送

### 9.3 安全加固

1. JWT Token刷新机制
2. 接口限流
3. 操作日志审计
4. 敏感数据脱敏

---

## 十、总结

本项目完成了法院办案全流程的案件管理系统，包括：

- ✅ 完整的案件生命周期管理（7个阶段）
- ✅ 精确的时间期限跟踪（20+节点）
- ✅ 个人待办事项管理
- ✅ 自动消息推送与提醒（3个定时任务）
- ✅ 46个REST API接口
- ✅ 丰富的测试数据和文档

系统严格遵循法律规定的时间节点，能够有效帮助政法单位管理案件、跟踪期限、提高工作效率。

---

**项目完成时间**：2024年1月
**技术栈**：Spring Boot 3.x + MyBatis-Plus + MySQL + Redis
**文档位置**：government_edition/backend/docs/CASE_MANAGEMENT_API.md
