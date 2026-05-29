-- 政府版数据库初始化脚本 - 步骤2: 创建剩余表（跳过sys_user）
-- 使用 sed 或类似工具删除 sys_user 相关行后执行

USE legal_gov;

-- 案件信息表
CREATE TABLE IF NOT EXISTS `case_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `case_no` VARCHAR(50) NOT NULL COMMENT '案件编号',
    `case_name` VARCHAR(255) NOT NULL COMMENT '案件名称',
    `case_type` VARCHAR(50) DEFAULT NULL COMMENT '案件类型',
    `case_category` VARCHAR(50) NOT NULL COMMENT '案件分类',
    `court` VARCHAR(100) DEFAULT NULL COMMENT '法院',
    `trial_court` VARCHAR(100) DEFAULT NULL COMMENT '审理法院',
    `case_cause` VARCHAR(200) DEFAULT NULL COMMENT '案由',
    `parties` TEXT COMMENT '当事人信息',
    `facts` TEXT COMMENT '案件事实',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '案件状态',
    `current_stage_code` VARCHAR(50) DEFAULT NULL COMMENT '当前阶段代码',
    `current_stage_name` VARCHAR(100) DEFAULT NULL COMMENT '当前阶段名称',
    `accept_date` DATE DEFAULT NULL COMMENT '案件受理日期',
    `filing_date` DATE DEFAULT NULL COMMENT '立案日期',
    `closed_date` DATE DEFAULT NULL COMMENT '结案日期',
    `archived_date` DATE DEFAULT NULL COMMENT '归档日期',
    `amount` DECIMAL(15,2) DEFAULT NULL COMMENT '案件金额',
    `handler_id` BIGINT DEFAULT NULL COMMENT '承办人ID',
    `handler_name` VARCHAR(50) DEFAULT NULL COMMENT '承办人姓名',
    `department_id` BIGINT DEFAULT NULL COMMENT '部门ID',
    `department_name` VARCHAR(100) DEFAULT NULL COMMENT '部门名称',
    `judge_name` VARCHAR(50) DEFAULT NULL COMMENT '法官姓名',
    `clerk_name` VARCHAR(50) DEFAULT NULL COMMENT '书记员',
    `judgment_result` TEXT COMMENT '判决结果',
    `remark` TEXT COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_case_no` (`case_no`),
    KEY `idx_handler_id` (`handler_id`),
    KEY `idx_department_id` (`department_id`),
    KEY `idx_status` (`status`),
    KEY `idx_case_category` (`case_category`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='案件信息表';

-- 案件流程阶段表
CREATE TABLE IF NOT EXISTS `case_stage` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `case_id` BIGINT NOT NULL COMMENT '案件ID',
    `stage_code` VARCHAR(50) NOT NULL COMMENT '阶段代码',
    `stage_name` VARCHAR(100) NOT NULL COMMENT '阶段名称',
    `case_type` VARCHAR(50) DEFAULT NULL COMMENT '案件类型',
    `stage_order` INT NOT NULL COMMENT '阶段序号',
    `start_date` DATE DEFAULT NULL COMMENT '阶段开始日期',
    `end_date` DATE DEFAULT NULL COMMENT '阶段结束日期',
    `legal_deadline_days` INT DEFAULT NULL COMMENT '法定时限',
    `current_node_order` INT DEFAULT 0 COMMENT '当前节点序号',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '阶段状态',
    `remark` TEXT COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_case_id` (`case_id`),
    KEY `idx_stage_code` (`stage_code`),
    KEY `idx_status` (`status`),
    KEY `idx_case_stage` (`case_id`, `stage_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='案件流程阶段表';

-- 案件时间期限表
CREATE TABLE IF NOT EXISTS `case_deadline` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `case_id` BIGINT NOT NULL COMMENT '案件ID',
    `stage_code` VARCHAR(50) DEFAULT NULL COMMENT '阶段代码',
    `stage_name` VARCHAR(100) DEFAULT NULL COMMENT '阶段名称',
    `node_order` INT DEFAULT 0 COMMENT '节点序号',
    `node_name` VARCHAR(100) NOT NULL COMMENT '流程节点名称',
    `legal_deadline_days` INT DEFAULT NULL COMMENT '法定时限',
    `deadline_date` DATE DEFAULT NULL COMMENT '截止日期',
    `remind_ahead_days` INT DEFAULT 3 COMMENT '提前提醒天数',
    `first_remind_time` DATETIME DEFAULT NULL COMMENT '首次提醒时间',
    `second_remind_time` DATETIME DEFAULT NULL COMMENT '二次提醒时间',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态',
    `completed_time` DATETIME DEFAULT NULL COMMENT '完成时间',
    `remark` TEXT COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_case_id` (`case_id`),
    KEY `idx_deadline_date` (`deadline_date`),
    KEY `idx_status` (`status`),
    KEY `idx_stage_code` (`stage_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='案件时间期限表';

-- 个人待办事项表
CREATE TABLE IF NOT EXISTS `todo_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `title` VARCHAR(255) NOT NULL COMMENT '待办标题',
    `content` TEXT COMMENT '待办内容',
    `case_id` BIGINT DEFAULT NULL COMMENT '关联案件ID',
    `case_no` VARCHAR(50) DEFAULT NULL COMMENT '关联案件编号',
    `case_name` VARCHAR(255) DEFAULT NULL COMMENT '关联案件名称',
    `stage_code` VARCHAR(50) DEFAULT NULL COMMENT '关联阶段代码',
    `todo_type` VARCHAR(20) DEFAULT 'GENERAL' COMMENT '待办类型',
    `priority` VARCHAR(20) DEFAULT 'MEDIUM' COMMENT '紧急程度',
    `due_date` DATE DEFAULT NULL COMMENT '截止日期',
    `due_time` DATETIME DEFAULT NULL COMMENT '截止时间',
    `remind_time` DATETIME DEFAULT NULL COMMENT '提醒时间',
    `is_reminded` TINYINT(1) DEFAULT 0 COMMENT '是否已提醒',
    `user_id` BIGINT NOT NULL COMMENT '所属用户ID',
    `user_name` VARCHAR(50) DEFAULT NULL COMMENT '所属用户姓名',
    `assignee_id` BIGINT DEFAULT NULL COMMENT '负责人ID',
    `assignee_name` VARCHAR(50) DEFAULT NULL COMMENT '负责人姓名',
    `creator_id` BIGINT DEFAULT NULL COMMENT '创建人ID',
    `status` VARCHAR(20) NOT NULL DEFAULT 'TODO' COMMENT '状态',
    `completed_time` DATETIME DEFAULT NULL COMMENT '完成时间',
    `completion_note` TEXT COMMENT '完成备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_case_id` (`case_id`),
    KEY `idx_due_date` (`due_date`),
    KEY `idx_status` (`status`),
    KEY `idx_priority` (`priority`),
    KEY `idx_user_status` (`user_id`, `status`),
    KEY `idx_user_due` (`user_id`, `due_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='个人待办事项表';

-- 消息推送记录表
CREATE TABLE IF NOT EXISTS `message_push` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `title` VARCHAR(255) NOT NULL COMMENT '消息标题',
    `content` TEXT NOT NULL COMMENT '消息内容',
    `message_type` VARCHAR(50) NOT NULL COMMENT '消息类型',
    `case_id` BIGINT DEFAULT NULL COMMENT '关联案件ID',
    `case_no` VARCHAR(50) DEFAULT NULL COMMENT '关联案件编号',
    `priority` VARCHAR(20) DEFAULT 'NORMAL' COMMENT '消息优先级',
    `receiver_id` BIGINT NOT NULL COMMENT '接收用户ID',
    `receiver_name` VARCHAR(50) DEFAULT NULL COMMENT '接收用户姓名',
    `send_time` DATETIME DEFAULT NULL COMMENT '发送时间',
    `read_time` DATETIME DEFAULT NULL COMMENT '阅读时间',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态',
    `channel` VARCHAR(20) DEFAULT 'SYSTEM' COMMENT '推送渠道',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_receiver_id` (`receiver_id`),
    KEY `idx_case_id` (`case_id`),
    KEY `idx_message_type` (`message_type`),
    KEY `idx_status` (`status`),
    KEY `idx_send_time` (`send_time`),
    KEY `idx_receiver_status` (`receiver_id`, `status`),
    KEY `idx_receiver_unread` (`receiver_id`, `read_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息推送记录表';

-- 案件关注/订阅表
CREATE TABLE IF NOT EXISTS `case_subscription` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `case_id` BIGINT NOT NULL COMMENT '案件ID',
    `subscribe_type` VARCHAR(50) NOT NULL DEFAULT 'ALL' COMMENT '订阅类型',
    `notify_method` VARCHAR(50) DEFAULT 'SYSTEM' COMMENT '通知方式',
    `enabled` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_case` (`user_id`, `case_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_case_id` (`case_id`),
    KEY `idx_enabled` (`enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='案件关注/订阅表';

-- 为 message_push 表添加索引
ALTER TABLE `message_push` ADD INDEX `idx_receiver_read` (`receiver_id`, `read_time`);

-- 插入测试数据
INSERT INTO `case_info` (`case_no`, `case_name`, `case_type`, `case_category`, `court`, `trial_court`, `case_cause`, `parties`, `status`, `accept_date`, `filing_date`, `amount`, `handler_id`, `handler_name`, `department_id`, `department_name`, `judge_name`, `clerk_name`, `create_time`) VALUES
('2024MS001', '王某与李某合同纠纷案', 'CONTRACT', 'CIVIL', '北京市朝阳区人民法院', '北京市朝阳区人民法院', '合同纠纷', '原告：王某，被告：李某', 'IN_PROGRESS', '2024-01-15', '2024-01-18', 500000.00, 3, '李法官', 2, '民事审判庭', '陈院长', '孙书记', NOW()),
('2024MS002', '张某与房地产公司房屋买卖合同纠纷', 'CONTRACT', 'CIVIL', '北京市海淀区人民法院', '北京市海淀区人民法院', '房屋买卖合同纠纷', '原告：张某，被告：XX房地产公司', 'IN_PROGRESS', '2024-02-01', '2024-02-05', 2000000.00, 3, '李法官', 2, '民事审判庭', '陈院长', '孙书记', NOW()),
('2024XS001', '刘某盗窃案', 'CRIMINAL_PUBLIC', 'CRIMINAL', '北京市朝阳区人民法院', '北京市朝阳区人民法院', '盗窃罪', '被告人：刘某，受害人：赵某', 'IN_PROGRESS', '2024-01-20', '2024-01-22', NULL, 4, '王法官', 3, '刑事审判庭', '周院长', '吴书记', NOW()),
('2024XZ001', '孙某不服行政处罚决定案', 'ADMINISTRATIVE', 'ADMINISTRATIVE', '北京市朝阳区人民法院', '北京市朝阳区人民法院', '行政处罚', '原告：孙某，被告：北京市XX区市场监督管理局', 'IN_PROGRESS', '2024-02-10', '2024-02-12', NULL, 3, '李法官', 2, '民事审判庭', '陈院长', '孙书记', NOW()),
('2024MS003', '周某与陈某婚姻家庭纠纷', 'FAMILY', 'CIVIL', '北京市朝阳区人民法院', '北京市朝阳区人民法院', '离婚纠纷', '原告：周某，被告：陈某', 'PENDING', '2024-03-01', NULL, 0, NULL, NULL, 2, '民事审判庭', NULL, NULL, NOW());

INSERT INTO `todo_item` (`title`, `content`, `case_id`, `case_no`, `case_name`, `todo_type`, `priority`, `due_date`, `user_id`, `user_name`, `status`, `create_time`) VALUES
('准备开庭材料', '整理2024MS001案的开庭所需材料', 1, '2024MS001', '王某与李某合同纠纷案', 'TRIAL', 'HIGH', DATE_ADD(CURDATE(), INTERVAL 3 DAY), 3, '李法官', 'TODO', NOW()),
('完成答辩状撰写', '撰写并提交王某案的答辩状', 1, '2024MS001', '王某与李某合同纠纷案', 'DOCUMENT', 'MEDIUM', DATE_ADD(CURDATE(), INTERVAL 5 DAY), 3, '李法官', 'TODO', NOW()),
('联系当事人确认开庭时间', '电话联系双方当事人确认开庭时间', 2, '2024MS002', '张某与房地产公司房屋买卖合同纠纷', 'GENERAL', 'MEDIUM', DATE_ADD(CURDATE(), INTERVAL 2 DAY), 3, '李法官', 'TODO', NOW()),
('整理案卷材料', '将刘某盗窃案的证据材料整理归档', 3, '2024XS001', '刘某盗窃案', 'DOCUMENT', 'HIGH', DATE_ADD(CURDATE(), INTERVAL 1 DAY), 4, '王法官', 'TODO', NOW()),
('撰写审理报告', '完成孙某案的审理报告初稿', 4, '2024XZ001', '孙某不服行政处罚决定案', 'TRIAL', 'HIGH', DATE_ADD(CURDATE(), INTERVAL 7 DAY), 3, '李法官', 'TODO', NOW());

INSERT INTO `message_push` (`title`, `content`, `message_type`, `case_id`, `case_no`, `priority`, `receiver_id`, `receiver_name`, `send_time`, `status`, `channel`, `create_time`) VALUES
('案件期限提醒', '案件 2024MS001 的开庭审理节点将在3天后到期', 'DEADLINE_REMIND', 1, '2024MS001', 'HIGH', 3, '李法官', NOW(), 'READ', 'SYSTEM', NOW()),
('新案件分配通知', '您有一个新案件待处理：孙某不服行政处罚决定案', 'NEW_CASE', 4, '2024XZ001', 'NORMAL', 3, '李法官', NOW(), 'SENT', 'SYSTEM', NOW()),
('案件状态更新', '案件 2024XS001 已进入审查起诉阶段', 'CASE_UPDATE', 3, '2024XS001', 'NORMAL', 4, '王法官', NOW(), 'SENT', 'SYSTEM', NOW()),
('系统维护通知', '系统将于本周六凌晨维护', 'SYSTEM_NOTICE', NULL, NULL, 'HIGH', 3, '李法官', NOW(), 'SENT', 'SYSTEM', NOW());

INSERT INTO `case_stage` (`case_id`, `stage_code`, `stage_name`, `case_type`, `stage_order`, `start_date`, `legal_deadline_days`, `status`, `create_time`) VALUES
(1, 'FILING', '立案阶段', 'CIVIL', 1, '2024-01-18', 7, 'COMPLETED', NOW()),
(1, 'PRE_TRIAL', '审理前准备', 'CIVIL', 2, '2024-01-25', 30, 'COMPLETED', NOW()),
(1, 'TRIAL', '开庭审理', 'CIVIL', 3, '2024-02-20', 180, 'IN_PROGRESS', NOW()),
(1, 'JUDGMENT', '裁判阶段', 'CIVIL', 4, NULL, 15, 'PENDING', NOW()),
(2, 'FILING', '立案阶段', 'CIVIL', 1, '2024-02-05', 7, 'COMPLETED', NOW()),
(2, 'PRE_TRIAL', '审理前准备', 'CIVIL', 2, '2024-02-12', 30, 'IN_PROGRESS', NOW()),
(3, 'FILING', '立案阶段', 'CRIMINAL', 1, '2024-01-22', 7, 'COMPLETED', NOW()),
(3, 'PRE_TRIAL', '侦查阶段', 'CRIMINAL', 2, '2024-01-29', 60, 'COMPLETED', NOW()),
(3, 'TRIAL', '审查起诉', 'CRIMINAL', 3, '2024-03-15', 45, 'IN_PROGRESS', NOW()),
(4, 'FILING', '立案阶段', 'ADMINISTRATIVE', 1, '2024-02-12', 7, 'COMPLETED', NOW()),
(4, 'PRE_TRIAL', '审理前准备', 'ADMINISTRATIVE', 2, '2024-02-19', 30, 'COMPLETED', NOW()),
(4, 'TRIAL', '开庭审理', 'ADMINISTRATIVE', 3, '2024-03-10', 180, 'IN_PROGRESS', NOW());

INSERT INTO `case_deadline` (`case_id`, `stage_code`, `stage_name`, `node_order`, `node_name`, `legal_deadline_days`, `deadline_date`, `remind_ahead_days`, `status`, `create_time`) VALUES
(1, 'FILING', '立案阶段', 1, '起诉材料审查', 7, '2024-01-25', 3, 'COMPLETED', NOW()),
(1, 'FILING', '立案阶段', 2, '决定立案/不予立案', 7, '2024-01-25', 2, 'COMPLETED', NOW()),
(1, 'PRE_TRIAL', '审理前准备', 1, '送达起诉状副本', 5, '2024-01-30', 2, 'COMPLETED', NOW()),
(1, 'TRIAL', '开庭审理', 1, '送达开庭传票', 3, '2024-02-23', 1, 'COMPLETED', NOW()),
(2, 'FILING', '立案阶段', 1, '起诉材料审查', 7, '2024-02-12', 3, 'COMPLETED', NOW()),
(2, 'PRE_TRIAL', '审理前准备', 1, '送达起诉状副本', 5, '2024-02-17', 2, 'COMPLETED', NOW()),
(3, 'FILING', '立案阶段', 1, '立案审查', 7, '2024-01-29', 3, 'COMPLETED', NOW()),
(3, 'TRIAL', '审查起诉', 1, '案件受理审查', 7, '2024-03-22', 3, 'IN_PROGRESS', NOW()),
(4, 'FILING', '立案阶段', 1, '起诉材料审查', 7, '2024-02-19', 3, 'COMPLETED', NOW()),
(4, 'PRE_TRIAL', '审理前准备', 1, '被告提交答辩状', 15, '2024-03-05', 5, 'COMPLETED', NOW()),
(4, 'TRIAL', '开庭审理', 1, '送达开庭传票', 3, '2024-03-13', 1, 'COMPLETED', NOW());

INSERT INTO `case_subscription` (`user_id`, `case_id`, `subscribe_type`, `notify_method`, `enabled`, `create_time`) VALUES
(3, 1, 'ALL', 'SYSTEM', 1, NOW()),
(3, 2, 'ALL', 'SYSTEM', 1, NOW()),
(3, 4, 'ALL', 'SYSTEM', 1, NOW()),
(4, 3, 'ALL', 'SYSTEM', 1, NOW());

SELECT 'legal_gov 数据库初始化完成' AS message;
