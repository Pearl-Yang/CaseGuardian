-- =====================================================
-- 公检法协同办案系统 - 数据库表结构设计
-- =====================================================
-- 版本: v1.0
-- 创建时间: 2026-04-22
-- 模块一: 公检法跨部门合规消息互通
-- 模块二: 公检法协同办案流程监督数据看板
-- 模块三: 涉案款项银行联动精准匹配
-- =====================================================

-- ----------------------------
-- 1. 跨部门消息主表 (cross_dept_message)
-- 用途: 存储来自公安、法院的告知消息
-- ----------------------------
CREATE TABLE `cross_dept_message` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `message_no` VARCHAR(50) NOT NULL COMMENT '消息编号（来源单位生成）',
  `source_org_type` VARCHAR(20) NOT NULL COMMENT '来源单位类型：POLICE-公安，COURT-法院',
  `source_org_code` VARCHAR(50) NOT NULL COMMENT '来源单位代码',
  `source_org_name` VARCHAR(100) NOT NULL COMMENT '来源单位名称',
  `message_type` VARCHAR(30) NOT NULL COMMENT '消息类型',
  `message_title` VARCHAR(200) NOT NULL COMMENT '消息标题',
  `message_content` TEXT NOT NULL COMMENT '消息内容（JSON格式存储完整消息体）',
  `case_id` BIGINT DEFAULT NULL COMMENT '关联案件ID（本院案件）',
  `case_no` VARCHAR(50) DEFAULT NULL COMMENT '关联案件编号',
  `case_name` VARCHAR(200) DEFAULT NULL COMMENT '关联案件名称',
  `priority` VARCHAR(20) DEFAULT 'NORMAL' COMMENT '优先级：URGENT-紧急，HIGH-高，NORMAL-普通，LOW-低',
  `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING-待接收，RECEIVED-已接收，CONFIRMED-已确认，REPLIED-已回复，ARCHIVED-已归档',
  `receive_time` DATETIME DEFAULT NULL COMMENT '接收时间',
  `confirm_time` DATETIME DEFAULT NULL COMMENT '确认时间',
  `confirm_user_id` BIGINT DEFAULT NULL COMMENT '确认人ID',
  `confirm_user_name` VARCHAR(50) DEFAULT NULL COMMENT '确认人姓名',
  `reply_content` TEXT DEFAULT NULL COMMENT '回复内容',
  `reply_time` DATETIME DEFAULT NULL COMMENT '回复时间',
  `reply_user_id` BIGINT DEFAULT NULL COMMENT '回复人ID',
  `reply_user_name` VARCHAR(50) DEFAULT NULL COMMENT '回复人姓名',
  `is_archived` TINYINT(1) DEFAULT 0 COMMENT '是否归档',
  `archive_time` DATETIME DEFAULT NULL COMMENT '归档时间',
  `checksum` VARCHAR(64) DEFAULT NULL COMMENT '消息校验和（用于完整性校验）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标志',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_message_no` (`message_no`),
  KEY `idx_case_id` (`case_id`),
  KEY `idx_status` (`status`),
  KEY `idx_source_org` (`source_org_type`, `source_org_code`),
  KEY `idx_receive_time` (`receive_time`),
  KEY `idx_priority` (`priority`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='跨部门消息主表';

-- ----------------------------
-- 2. 跨部门消息推送记录表 (cross_dept_message_receiver)
-- 用途: 记录消息推送给哪些人，以及阅读状态
-- ----------------------------
CREATE TABLE `cross_dept_message_receiver` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `message_id` BIGINT NOT NULL COMMENT '消息ID',
  `receiver_user_id` BIGINT NOT NULL COMMENT '接收人ID',
  `receiver_user_name` VARCHAR(50) NOT NULL COMMENT '接收人姓名',
  `receiver_dept_id` BIGINT DEFAULT NULL COMMENT '接收人部门ID',
  `receiver_dept_name` VARCHAR(100) DEFAULT NULL COMMENT '接收人部门名称',
  `receiver_role` VARCHAR(30) DEFAULT NULL COMMENT '接收人角色',
  `status` VARCHAR(20) DEFAULT 'UNREAD' COMMENT '状态：UNREAD-未读，READ-已读，CONFIRMED-已确认',
  `is_push` TINYINT(1) DEFAULT 1 COMMENT '是否已推送',
  `push_time` DATETIME DEFAULT NULL COMMENT '推送时间',
  `read_time` DATETIME DEFAULT NULL COMMENT '阅读时间',
  `confirm_time` DATETIME DEFAULT NULL COMMENT '确认时间',
  `read_device` VARCHAR(100) DEFAULT NULL COMMENT '阅读设备/IP',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标志',
  PRIMARY KEY (`id`),
  KEY `idx_message_id` (`message_id`),
  KEY `idx_receiver_user` (`receiver_user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='跨部门消息接收记录表';

-- ----------------------------
-- 3. 跨部门消息类型配置表 (cross_dept_message_type)
-- 用途: 定义可接收的消息类型及处理规则
-- ----------------------------
CREATE TABLE `cross_dept_message_type` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `type_code` VARCHAR(30) NOT NULL COMMENT '类型代码',
  `type_name` VARCHAR(100) NOT NULL COMMENT '类型名称',
  `source_org_type` VARCHAR(20) NOT NULL COMMENT '来源单位类型',
  `description` TEXT DEFAULT NULL COMMENT '类型描述',
  `notification_template` TEXT DEFAULT NULL COMMENT '通知模板',
  `handle_deadline_days` INT DEFAULT 7 COMMENT '处理时限（天）',
  `need_reply` TINYINT(1) DEFAULT 1 COMMENT '是否需要回复',
  `reply_template` TEXT DEFAULT NULL COMMENT '回复模板',
  `auto_forward_roles` VARCHAR(500) DEFAULT NULL COMMENT '自动转发角色（逗号分隔）',
  `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
  `sort_order` INT DEFAULT 0 COMMENT '排序号',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_type_code` (`type_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='跨部门消息类型配置表';

-- 初始化消息类型数据
INSERT INTO `cross_dept_message_type` (`type_code`, `type_name`, `source_org_type`, `description`, `handle_deadline_days`, `need_reply`, `auto_forward_roles`, `sort_order`) VALUES
('CASE_WITHDRAWN', '撤案通知', 'POLICE', '公安机关撤销案件的通知', 3, 1, 'CASE_MANAGER,CASE_HANDLER', 1),
('INVESTIGATION_TERMINATED', '终止侦查通知', 'POLICE', '公安机关终止侦查的通知', 3, 1, 'CASE_MANAGER,CASE_HANDLER', 2),
('CASE_RESUBMITTED', '重新移送审查通知', 'POLICE', '案件重新移送检察院审查的通知', 5, 1, 'CASE_MANAGER,CASE_HANDLER', 3),
('CASE_TRANSFERRED', '案件移送管辖通知', 'POLICE', '案件移送其他检察院管辖的通知', 5, 1, 'CASE_MANAGER,CASE_HANDLER', 4),
('TRIAL_POSTPONED', '延期审理通知', 'COURT', '法院延期审理的通知', 3, 1, 'CASE_MANAGER,CASE_HANDLER', 5),
('TRIAL_SUSPENDED', '中止审理通知', 'COURT', '法院中止审理的通知', 3, 1, 'CASE_MANAGER,CASE_HANDLER', 6),
('JUDGMENT_EFFECTIVE', '裁判生效通知', 'COURT', '法院判决/裁定生效的通知', 5, 0, 'CASE_MANAGER,CASE_HANDLER', 7),
('TRIAL_DATE_CHANGED', '开庭时间变更通知', 'COURT', '法院开庭时间变更的通知', 1, 0, 'CASE_MANAGER,CASE_HANDLER', 8),
('HEARING_SCHEDULED', '开庭安排通知', 'COURT', '法院安排开庭的通知', 1, 0, 'CASE_MANAGER,CASE_HANDLER', 9),
('EXECUTION_STARTED', '执行开始通知', 'COURT', '法院开始执行的通知', 5, 0, 'CASE_MANAGER', 10);

-- ----------------------------
-- 4. 协同监督案件表 (supervision_case)
-- 用途: 存储需要跨部门协同监督的案件信息
-- ----------------------------
CREATE TABLE `supervision_case` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `case_id` BIGINT NOT NULL COMMENT '本院案件ID',
  `case_no` VARCHAR(50) NOT NULL COMMENT '案件编号',
  `case_name` VARCHAR(200) NOT NULL COMMENT '案件名称',
  `case_type` VARCHAR(20) NOT NULL COMMENT '案件类型：CRIMINAL-刑事，CIVIL-民事，ADMINISTRATIVE-行政',
  `handler_id` BIGINT DEFAULT NULL COMMENT '承办人ID',
  `handler_name` VARCHAR(50) DEFAULT NULL COMMENT '承办人姓名',
  `dept_id` BIGINT DEFAULT NULL COMMENT '所属部门ID',
  `dept_name` VARCHAR(100) DEFAULT NULL COMMENT '所属部门名称',
  -- 公安阶段信息
  `police_case_no` VARCHAR(50) DEFAULT NULL COMMENT '公安案件编号',
  `police_org_code` VARCHAR(50) DEFAULT NULL COMMENT '公安办案单位代码',
  `police_org_name` VARCHAR(100) DEFAULT NULL COMMENT '公安办案单位名称',
  `police_filing_date` DATE DEFAULT NULL COMMENT '公安立案日期',
  `police_investigation_end_date` DATE DEFAULT NULL COMMENT '公安侦查截止日期（羁押期限）',
  `police_supplementary_date` DATE DEFAULT NULL COMMENT '补充侦查截止日期',
  `police_status` VARCHAR(20) DEFAULT 'PROCESSING' COMMENT '公安阶段状态',
  `police_progress` INT DEFAULT 0 COMMENT '公安阶段进度百分比',
  -- 检察院阶段信息
  `prosecution_arrest_date` DATE DEFAULT NULL COMMENT '批准逮捕日期',
  `prosecution_arrest_deadline` DATE DEFAULT NULL COMMENT '逮捕羁押截止日期',
  `prosecution_prosecution_date` DATE DEFAULT NULL COMMENT '起诉日期',
  `prosecution_prosecution_deadline` DATE DEFAULT NULL COMMENT '审查起诉截止日期',
  `prosecution_status` VARCHAR(20) DEFAULT 'PROCESSING' COMMENT '检察阶段状态',
  `prosecution_progress` INT DEFAULT 0 COMMENT '检察阶段进度百分比',
  -- 法院阶段信息
  `court_case_no` VARCHAR(50) DEFAULT NULL COMMENT '法院案号',
  `court_org_code` VARCHAR(50) DEFAULT NULL COMMENT '法院代码',
  `court_org_name` VARCHAR(100) DEFAULT NULL COMMENT '法院名称',
  `court_trial_date` DATE DEFAULT NULL COMMENT '开庭日期',
  `court_judgment_date` DATE DEFAULT NULL COMMENT '判决日期',
  `court_trial_deadline` DATE DEFAULT NULL COMMENT '审理截止日期',
  `court_status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '法院阶段状态',
  `court_progress` INT DEFAULT 0 COMMENT '法院阶段进度百分比',
  -- 综合预警
  `overall_status` VARCHAR(20) DEFAULT 'NORMAL' COMMENT '整体状态：NORMAL-正常，ATTENTION-关注，WARNING-警告，OVERDUE-超期',
  `warning_level` VARCHAR(20) DEFAULT 'GREEN' COMMENT '预警级别：GREEN-绿色，YELLOW-黄色，ORANGE-橙色，RED-红色',
  `warning_reasons` TEXT DEFAULT NULL COMMENT '预警原因（JSON数组）',
  `last_warning_time` DATETIME DEFAULT NULL COMMENT '最近预警时间',
  `supervision_level` VARCHAR(20) DEFAULT 'NORMAL' COMMENT '督办级别：NORMAL-普通，URGENT-紧急，CRITICAL-危急',
  `is_supervised` TINYINT(1) DEFAULT 0 COMMENT '是否被督办',
  `supervision_start_time` DATETIME DEFAULT NULL COMMENT '督办开始时间',
  `supervision_end_time` DATETIME DEFAULT NULL COMMENT '督办结束时间',
  `supervision_note` TEXT DEFAULT NULL COMMENT '督办备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标志',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_case_no` (`case_no`),
  KEY `idx_case_id` (`case_id`),
  KEY `idx_handler_id` (`handler_id`),
  KEY `idx_warning_level` (`warning_level`),
  KEY `idx_overall_status` (`overall_status`),
  KEY `idx_court_trial_deadline` (`court_trial_deadline`),
  KEY `idx_police_investigation_end_date` (`police_investigation_end_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='协同监督案件表';

-- ----------------------------
-- 5. 协同监督阶段节点表 (supervision_stage_node)
-- 用途: 存储案件的各阶段时间节点
-- ----------------------------
CREATE TABLE `supervision_stage_node` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `supervision_case_id` BIGINT NOT NULL COMMENT '协同监督案件ID',
  `stage_type` VARCHAR(20) NOT NULL COMMENT '阶段类型：POLICE-公安，PROSECUTION-检察院，TRIAL-法院，EXECUTION-执行',
  `stage_name` VARCHAR(100) NOT NULL COMMENT '阶段名称',
  `node_type` VARCHAR(30) NOT NULL COMMENT '节点类型',
  `node_name` VARCHAR(100) NOT NULL COMMENT '节点名称',
  `scheduled_start_date` DATE DEFAULT NULL COMMENT '计划开始日期',
  `scheduled_end_date` DATE DEFAULT NULL COMMENT '计划结束日期（截止日期）',
  `actual_start_date` DATE DEFAULT NULL COMMENT '实际开始日期',
  `actual_end_date` DATE DEFAULT NULL COMMENT '实际结束日期',
  `deadline_days` INT DEFAULT NULL COMMENT '法定期限（天）',
  `elapsed_days` INT DEFAULT 0 COMMENT '已用天数',
  `remaining_days` INT DEFAULT 0 COMMENT '剩余天数',
  `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING-待开始，PROCESSING-进行中，COMPLETED-已完成，OVERDUE-已超期',
  `warning_level` VARCHAR(20) DEFAULT 'GREEN' COMMENT '预警级别',
  `is_milestone` TINYINT(1) DEFAULT 0 COMMENT '是否里程碑节点',
  `is_critical` TINYINT(1) DEFAULT 0 COMMENT '是否关键节点',
  `completion_certificate` VARCHAR(200) DEFAULT NULL COMMENT '完成凭证（文书编号等）',
  `notes` TEXT DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标志',
  PRIMARY KEY (`id`),
  KEY `idx_supervision_case` (`supervision_case_id`),
  KEY `idx_stage_type` (`stage_type`),
  KEY `idx_deadline` (`scheduled_end_date`),
  KEY `idx_status` (`status`),
  KEY `idx_warning_level` (`warning_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='协同监督阶段节点表';

-- ----------------------------
-- 6. 涉案款项表 (fund_transaction)
-- 用途: 存储从银行接收的涉案款项信息
-- ----------------------------
CREATE TABLE `fund_transaction` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `transaction_no` VARCHAR(50) NOT NULL COMMENT '交易流水号（银行生成）',
  `bank_code` VARCHAR(20) NOT NULL COMMENT '银行代码',
  `bank_name` VARCHAR(100) NOT NULL COMMENT '银行名称',
  `account_no` VARCHAR(50) NOT NULL COMMENT '收款账户',
  `account_name` VARCHAR(100) DEFAULT NULL COMMENT '账户名称（户名）',
  `amount` DECIMAL(18,2) NOT NULL COMMENT '交易金额',
  `currency` VARCHAR(10) DEFAULT 'CNY' COMMENT '币种',
  `transaction_type` VARCHAR(20) NOT NULL COMMENT '交易类型：INCOME-收入，EXPENSE-支出',
  `transaction_date` DATETIME NOT NULL COMMENT '交易日期时间',
  `arrival_date` DATETIME NOT NULL COMMENT '到账日期时间',
  `purpose` VARCHAR(200) DEFAULT NULL COMMENT '用途/附言',
  `remark` TEXT DEFAULT NULL COMMENT '备注',
  `source_system` VARCHAR(50) DEFAULT NULL COMMENT '来源系统',
  `raw_data` JSON DEFAULT NULL COMMENT '原始数据（JSON）',
  -- 匹配状态
  `match_status` VARCHAR(20) DEFAULT 'UNMATCHED' COMMENT '匹配状态：UNMATCHED-未匹配，AUTO_MATCHED-自动匹配，MANUAL_MATCHED-人工匹配，PENDING_CONFIRM-待确认，CONFIRMED-已确认',
  `match_case_id` BIGINT DEFAULT NULL COMMENT '匹配案件ID',
  `match_case_no` VARCHAR(50) DEFAULT NULL COMMENT '匹配案件编号',
  `match_asset_id` BIGINT DEFAULT NULL COMMENT '匹配财物ID',
  `match_confidence` DECIMAL(5,4) DEFAULT NULL COMMENT '匹配置信度',
  `match_keywords` VARCHAR(500) DEFAULT NULL COMMENT '匹配关键词',
  `match_time` DATETIME DEFAULT NULL COMMENT '匹配时间',
  `match_user_id` BIGINT DEFAULT NULL COMMENT '匹配操作人ID',
  `match_user_name` VARCHAR(50) DEFAULT NULL COMMENT '匹配操作人姓名',
  `confirm_time` DATETIME DEFAULT NULL COMMENT '确认时间',
  `confirm_user_id` BIGINT DEFAULT NULL COMMENT '确认人ID',
  `confirm_user_name` VARCHAR(50) DEFAULT NULL COMMENT '确认人姓名',
  -- 推送状态
  `push_status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '推送状态：PENDING-待推送，PUSHED-已推送',
  `push_time` DATETIME DEFAULT NULL COMMENT '推送时间',
  `receive_time` DATETIME DEFAULT NULL COMMENT '接收时间（银行推送时间）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标志',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_transaction_no` (`transaction_no`),
  KEY `idx_match_case` (`match_case_id`),
  KEY `idx_match_status` (`match_status`),
  KEY `idx_transaction_date` (`transaction_date`),
  KEY `idx_arrival_date` (`arrival_date`),
  KEY `idx_amount` (`amount`),
  KEY `idx_bank_account` (`bank_code`, `account_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='涉案款项表';

-- ----------------------------
-- 7. 款项匹配记录表 (fund_match_record)
-- 用途: 记录款项匹配的过程和结果
-- ----------------------------
CREATE TABLE `fund_match_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `fund_transaction_id` BIGINT NOT NULL COMMENT '款项ID',
  `case_id` BIGINT DEFAULT NULL COMMENT '关联案件ID',
  `case_no` VARCHAR(50) DEFAULT NULL COMMENT '关联案件编号',
  `case_name` VARCHAR(200) DEFAULT NULL COMMENT '关联案件名称',
  `asset_id` BIGINT DEFAULT NULL COMMENT '关联财物ID',
  `match_type` VARCHAR(20) NOT NULL COMMENT '匹配类型：CASE_NO-案号匹配，PARTY_NAME-当事人匹配，KEYWORD-关键词匹配，MANUAL-人工匹配，AUTO-自动匹配',
  `match_method` VARCHAR(50) DEFAULT NULL COMMENT '匹配方式',
  `match_fields` JSON DEFAULT NULL COMMENT '匹配字段详情',
  `match_confidence` DECIMAL(5,4) NOT NULL COMMENT '匹配置信度',
  `is_final` TINYINT(1) DEFAULT 1 COMMENT '是否为最终匹配结果',
  `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING-待确认，CONFIRMED-已确认，REJECTED-已拒绝，EXPIRED-已失效',
  `confirm_time` DATETIME DEFAULT NULL COMMENT '确认时间',
  `confirm_user_id` BIGINT DEFAULT NULL COMMENT '确认人ID',
  `confirm_user_name` VARCHAR(50) DEFAULT NULL COMMENT '确认人姓名',
  `reject_reason` TEXT DEFAULT NULL COMMENT '拒绝原因',
  `operator_id` BIGINT DEFAULT NULL COMMENT '操作人ID',
  `operator_name` VARCHAR(50) DEFAULT NULL COMMENT '操作人姓名',
  `operate_time` DATETIME DEFAULT NULL COMMENT '操作时间',
  `operate_type` VARCHAR(20) DEFAULT NULL COMMENT '操作类型：CREATE-创建，AUTO_MATCH-自动匹配，MANUAL_MATCH-人工匹配，CONFIRM-确认，REJECT-拒绝',
  `operate_remark` TEXT DEFAULT NULL COMMENT '操作备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标志',
  PRIMARY KEY (`id`),
  KEY `idx_fund_transaction` (`fund_transaction_id`),
  KEY `idx_case_id` (`case_id`),
  KEY `idx_status` (`status`),
  KEY `idx_match_type` (`match_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='款项匹配记录表';

-- ----------------------------
-- 8. 银行账户配置表 (bank_account_config)
-- 用途: 配置检察院接收涉案款项的银行账户
-- ----------------------------
CREATE TABLE `bank_account_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `account_no` VARCHAR(50) NOT NULL COMMENT '银行账号',
  `account_name` VARCHAR(100) NOT NULL COMMENT '账户名称',
  `bank_code` VARCHAR(20) NOT NULL COMMENT '银行代码',
  `bank_name` VARCHAR(100) NOT NULL COMMENT '银行名称',
  `branch_bank_name` VARCHAR(200) DEFAULT NULL COMMENT '支行名称',
  `branch_bank_code` VARCHAR(20) DEFAULT NULL COMMENT '支行联行号',
  `account_type` VARCHAR(20) DEFAULT 'CORPORATE' COMMENT '账户类型：CORPORATE-对公账户，SPECIAL-专用账户',
  `purpose` VARCHAR(100) DEFAULT NULL COMMENT '用途说明',
  `api_endpoint` VARCHAR(500) DEFAULT NULL COMMENT '银行API对接地址',
  `api_key` VARCHAR(200) DEFAULT NULL COMMENT 'API密钥（加密存储）',
  `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
  `is_main` TINYINT(1) DEFAULT 0 COMMENT '是否主账户',
  `balance` DECIMAL(18,2) DEFAULT 0 COMMENT '当前余额',
  `alert_threshold` DECIMAL(18,2) DEFAULT NULL COMMENT '余额预警阈值',
  `contact_person` VARCHAR(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `remarks` TEXT DEFAULT NULL COMMENT '备注',
  `last_sync_time` DATETIME DEFAULT NULL COMMENT '最后同步时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_account_no` (`account_no`),
  KEY `idx_bank_code` (`bank_code`),
  KEY `idx_is_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='银行账户配置表';

-- ----------------------------
-- 9. 款项匹配规则表 (fund_match_rule)
-- 用途: 配置款项自动匹配规则
-- ----------------------------
CREATE TABLE `fund_match_rule` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `rule_code` VARCHAR(50) NOT NULL COMMENT '规则代码',
  `rule_name` VARCHAR(100) NOT NULL COMMENT '规则名称',
  `rule_type` VARCHAR(20) NOT NULL COMMENT '规则类型：CASE_NO-案号，PARTY_NAME-当事人，AMOUNT-金额，KEYWORD-关键词',
  `match_pattern` VARCHAR(500) NOT NULL COMMENT '匹配模式/正则表达式',
  `case_field` VARCHAR(50) DEFAULT NULL COMMENT '案件字段',
  `priority` INT DEFAULT 0 COMMENT '优先级（数字越大优先级越高）',
  `weight` DECIMAL(5,4) DEFAULT '0.2500' COMMENT '匹配权重',
  `is_regex` TINYINT(1) DEFAULT 0 COMMENT '是否正则表达式',
  `case_sensitive` TINYINT(1) DEFAULT 0 COMMENT '是否区分大小写',
  `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
  `description` TEXT DEFAULT NULL COMMENT '规则描述',
  `test_cases` JSON DEFAULT NULL COMMENT '测试用例',
  `match_count` INT DEFAULT 0 COMMENT '累计匹配次数',
  `success_count` INT DEFAULT 0 COMMENT '成功匹配次数',
  `last_match_time` DATETIME DEFAULT NULL COMMENT '最后匹配时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_rule_code` (`rule_code`),
  KEY `idx_rule_type` (`rule_type`),
  KEY `idx_is_active` (`is_active`),
  KEY `idx_priority` (`priority`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='款项匹配规则表';

-- 初始化匹配规则
INSERT INTO `fund_match_rule` (`rule_code`, `rule_name`, `rule_type`, `match_pattern`, `case_field`, `priority`, `weight`, `is_regex`, `description`) VALUES
('CASE_NO_STANDARD', '标准案号匹配', 'CASE_NO', '[案号(：|:)\\s]*[（(]?[0-9A-Za-z]{1,20}[）)]?', 'caseNo', 100, 0.5000, 1, '匹配标准格式案号'),
('CASE_NO_KEYWORD', '案号关键词匹配', 'CASE_NO', '案号', NULL, 50, 0.3000, 0, '包含案号关键词'),
('PARTY_NAME_FULL', '当事人全名匹配', 'PARTY_NAME', NULL, 'defendantName', 80, 0.4000, 0, '精确匹配当事人姓名'),
('PARTY_NAME_KEYWORD', '当事人关键词匹配', 'PARTY_NAME', NULL, 'defendantName', 30, 0.2000, 0, '包含当事人姓名关键词'),
('KEYWORD_CRIMINAL', '刑事案件关键词', 'KEYWORD', '盗窃|诈骗|抢劫|贪污|受贿|挪用', NULL, 20, 0.1000, 0, '刑事案件常见罪名'),
('KEYWORD_CIVIL', '民事案件关键词', 'KEYWORD', '合同|侵权|债务|赔偿', NULL, 20, 0.1000, 0, '民事案件常见关键词');

-- ----------------------------
-- 10. 款项到账提醒记录表 (fund_notification_record)
-- 用途: 记录款项到账后的推送提醒
-- ----------------------------
CREATE TABLE `fund_notification_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `fund_transaction_id` BIGINT NOT NULL COMMENT '款项ID',
  `case_id` BIGINT DEFAULT NULL COMMENT '关联案件ID',
  `case_no` VARCHAR(50) DEFAULT NULL COMMENT '关联案件编号',
  `notification_type` VARCHAR(30) NOT NULL COMMENT '通知类型：AUTO_MATCH-自动匹配通知，MANUAL_MATCH-人工匹配通知，PENDING_CONFIRM-待确认通知',
  `title` VARCHAR(200) NOT NULL COMMENT '通知标题',
  `content` TEXT DEFAULT NULL COMMENT '通知内容',
  `receiver_user_id` BIGINT NOT NULL COMMENT '接收人ID',
  `receiver_user_name` VARCHAR(50) NOT NULL COMMENT '接收人姓名',
  `receiver_role` VARCHAR(30) DEFAULT NULL COMMENT '接收人角色',
  `channel` VARCHAR(20) DEFAULT 'SYSTEM' COMMENT '通知渠道：SYSTEM-系统消息，SMS-短信，EMAIL-邮件',
  `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING-待发送，SENT-已发送，READ-已读，FAILED-发送失败',
  `send_time` DATETIME DEFAULT NULL COMMENT '发送时间',
  `read_time` DATETIME DEFAULT NULL COMMENT '阅读时间',
  `fail_reason` TEXT DEFAULT NULL COMMENT '失败原因',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标志',
  PRIMARY KEY (`id`),
  KEY `idx_fund_transaction` (`fund_transaction_id`),
  KEY `idx_case_id` (`case_id`),
  KEY `idx_receiver` (`receiver_user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_send_time` (`send_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='款项到账提醒记录表';

-- ----------------------------
-- 11. 外部单位对接配置表 (external_org_config)
-- 用途: 配置与公安、法院的接口对接
-- ----------------------------
CREATE TABLE `external_org_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `org_type` VARCHAR(20) NOT NULL COMMENT '单位类型：POLICE-公安，COURT-法院，BANK-银行',
  `org_code` VARCHAR(50) NOT NULL COMMENT '单位代码',
  `org_name` VARCHAR(100) NOT NULL COMMENT '单位名称',
  `api_base_url` VARCHAR(500) NOT NULL COMMENT 'API基础地址',
  `api_version` VARCHAR(20) DEFAULT 'v1' COMMENT 'API版本',
  `app_key` VARCHAR(200) DEFAULT NULL COMMENT '应用Key',
  `app_secret` VARCHAR(500) DEFAULT NULL COMMENT '应用密钥（加密）',
  `cert_path` VARCHAR(500) DEFAULT NULL COMMENT '证书路径',
  `cert_password` VARCHAR(200) DEFAULT NULL COMMENT '证书密码（加密）',
  `encryption_type` VARCHAR(20) DEFAULT 'AES' COMMENT '加密类型：AES/RSA/国密',
  `sign_algorithm` VARCHAR(20) DEFAULT 'MD5' COMMENT '签名算法',
  `timeout` INT DEFAULT 30 COMMENT '请求超时时间（秒）',
  `retry_count` INT DEFAULT 3 COMMENT '重试次数',
  `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
  `last_call_time` DATETIME DEFAULT NULL COMMENT '最后调用时间',
  `last_call_status` VARCHAR(20) DEFAULT NULL COMMENT '最后调用状态',
  `call_success_count` INT DEFAULT 0 COMMENT '成功调用次数',
  `call_fail_count` INT DEFAULT 0 COMMENT '失败调用次数',
  `contact_person` VARCHAR(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `remarks` TEXT DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_org_code` (`org_code`),
  KEY `idx_org_type` (`org_type`),
  KEY `idx_is_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='外部单位对接配置表';

-- 初始化示例配置
INSERT INTO `external_org_config` (`org_type`, `org_code`, `org_name`, `api_base_url`, `is_active`, `contact_person`, `contact_phone`, `remarks`) VALUES
('POLICE', 'POLICE_LOCAL', '本地公安局', 'https://police-api.local.gov.cn', 1, '张警官', '13800138000', '本地公安对接配置'),
('COURT', 'COURT_LOCAL', '本地中级人民法院', 'https://court-api.local.gov.cn', 1, '李法官', '13900139000', '本地法院对接配置'),
('BANK', 'BANK_ICBC', '工商银行', 'https://ebank.icbc.com.cn/api', 1, '王经理', '13700137000', '工商银行对接配置');

-- ----------------------------
-- 12. 接口调用日志表 (api_call_log)
-- 用途: 记录所有与外部系统的接口调用
-- ----------------------------
CREATE TABLE `api_call_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `call_id` VARCHAR(64) NOT NULL COMMENT '调用唯一标识',
  `org_type` VARCHAR(20) NOT NULL COMMENT '对方单位类型',
  `org_code` VARCHAR(50) NOT NULL COMMENT '对方单位代码',
  `api_name` VARCHAR(100) NOT NULL COMMENT 'API名称',
  `api_path` VARCHAR(500) NOT NULL COMMENT 'API路径',
  `method` VARCHAR(10) DEFAULT 'POST' COMMENT '请求方法',
  `request_time` DATETIME NOT NULL COMMENT '请求时间',
  `request_body` TEXT DEFAULT NULL COMMENT '请求体',
  `response_time` DATETIME DEFAULT NULL COMMENT '响应时间',
  `response_body` TEXT DEFAULT NULL COMMENT '响应体',
  `status_code` VARCHAR(10) DEFAULT NULL COMMENT 'HTTP状态码',
  `result_status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '调用结果：SUCCESS-成功，FAILED-失败，TIMEOUT-超时',
  `error_message` TEXT DEFAULT NULL COMMENT '错误信息',
  `duration_ms` INT DEFAULT NULL COMMENT '耗时（毫秒）',
  `ip_address` VARCHAR(50) DEFAULT NULL COMMENT '调用方IP',
  `operator_id` BIGINT DEFAULT NULL COMMENT '操作人ID',
  `operator_name` VARCHAR(50) DEFAULT NULL COMMENT '操作人姓名',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_call_id` (`call_id`),
  KEY `idx_org_code` (`org_code`),
  KEY `idx_api_name` (`api_name`),
  KEY `idx_request_time` (`request_time`),
  KEY `idx_result_status` (`result_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='接口调用日志表';

-- ----------------------------
-- 13. 跨部门消息附件表 (cross_dept_message_attachment)
-- 用途: 存储跨部门消息的附件
-- ----------------------------
CREATE TABLE `cross_dept_message_attachment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `message_id` BIGINT NOT NULL COMMENT '消息ID',
  `file_name` VARCHAR(200) NOT NULL COMMENT '文件名',
  `file_path` VARCHAR(500) NOT NULL COMMENT '文件路径',
  `file_type` VARCHAR(50) DEFAULT NULL COMMENT '文件类型',
  `file_size` BIGINT DEFAULT NULL COMMENT '文件大小（字节）',
  `file_hash` VARCHAR(64) DEFAULT NULL COMMENT '文件哈希值',
  `upload_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  `creator_id` BIGINT DEFAULT NULL COMMENT '上传人ID',
  `creator_name` VARCHAR(50) DEFAULT NULL COMMENT '上传人姓名',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标志',
  PRIMARY KEY (`id`),
  KEY `idx_message_id` (`message_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='跨部门消息附件表';

-- ----------------------------
-- 14. 涉案财物台账表扩展 - 关联银行款项 (case_asset_fund_link)
-- 用途: 关联涉案财物与银行款项
-- ----------------------------
CREATE TABLE `case_asset_fund_link` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `case_asset_id` BIGINT NOT NULL COMMENT '涉案财物ID',
  `fund_transaction_id` BIGINT NOT NULL COMMENT '银行款项ID',
  `link_type` VARCHAR(20) DEFAULT 'AUTO' COMMENT '关联类型：AUTO-自动关联，MANUAL-人工关联',
  `linked_user_id` BIGINT DEFAULT NULL COMMENT '关联操作人ID',
  `linked_user_name` VARCHAR(50) DEFAULT NULL COMMENT '关联操作人姓名',
  `linked_time` DATETIME DEFAULT NULL COMMENT '关联时间',
  `amount` DECIMAL(18,2) DEFAULT NULL COMMENT '关联金额',
  `status` VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE-有效，RELEASED-已解除',
  `release_time` DATETIME DEFAULT NULL COMMENT '解除时间',
  `release_reason` TEXT DEFAULT NULL COMMENT '解除原因',
  `remarks` TEXT DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标志',
  PRIMARY KEY (`id`),
  KEY `idx_case_asset` (`case_asset_id`),
  KEY `idx_fund_transaction` (`fund_transaction_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='涉案财物银行款项关联表';

-- =====================================================
-- 初始化完成
-- =====================================================
