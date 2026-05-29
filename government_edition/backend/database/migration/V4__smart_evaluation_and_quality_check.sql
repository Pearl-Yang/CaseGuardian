-- 数智管理功能优化 - V4版本
-- 功能：个案全景地图、智能预评系统、数据驾驶舱

-- ================================
-- 1. 案件阶段表
-- 用于个案全景地图，记录案件全流程节点
-- ================================
CREATE TABLE IF NOT EXISTS `case_stage` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '阶段ID',
    `case_id` BIGINT NOT NULL COMMENT '关联案件ID',
    `stage_code` VARCHAR(50) NOT NULL COMMENT '阶段编码：receiving-收案/filing-立案/review-审查/prosecution-起诉/trial-审判/completion-结案',
    `stage_name` VARCHAR(100) NOT NULL COMMENT '阶段名称',
    `stage_order` INT DEFAULT 0 COMMENT '阶段顺序',
    `start_time` DATETIME COMMENT '开始时间',
    `end_time` DATETIME COMMENT '结束时间',
    `status` VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending-待开始/processing-进行中/completed-已完成/delayed-延期',
    `self_check_status` VARCHAR(20) DEFAULT 'unchecked' COMMENT '自查状态：unchecked-未自查/passed-自查通过/failed-自查发现问题',
    `self_check_time` DATETIME COMMENT '自查时间',
    `self_checker_id` BIGINT COMMENT '自查人ID',
    `self_check_notes` TEXT COMMENT '自查备注',
    `is_warning` TINYINT(1) DEFAULT 0 COMMENT '是否预警：0-否/1-是',
    `warning_reason` VARCHAR(500) COMMENT '预警原因',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX `idx_case_stage_case_id` (`case_id`),
    INDEX `idx_case_stage_code` (`stage_code`),
    INDEX `idx_case_stage_status` (`status`),
    INDEX `idx_case_stage_self_check` (`self_check_status`),
    INDEX `idx_case_stage_warning` (`is_warning`),
    UNIQUE KEY `uk_case_stage_unique` (`case_id`, `stage_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案件阶段表（个案全景地图）';

-- ================================
-- 2. 案件时间节点表
-- 记录关键时间节点，用于超期预警
-- ================================
CREATE TABLE IF NOT EXISTS `case_time_node` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '节点ID',
    `case_id` BIGINT NOT NULL COMMENT '关联案件ID',
    `stage_id` BIGINT COMMENT '关联阶段ID',
    `node_type` VARCHAR(50) NOT NULL COMMENT '节点类型：deadline-期限/event-事件/milestone-里程碑',
    `node_name` VARCHAR(200) NOT NULL COMMENT '节点名称',
    `scheduled_time` DATETIME NOT NULL COMMENT '计划时间',
    `actual_time` DATETIME COMMENT '实际时间',
    `is_completed` TINYINT(1) DEFAULT 0 COMMENT '是否完成',
    `is_warning` TINYINT(1) DEFAULT 0 COMMENT '是否预警（超期）',
    `warning_time` DATETIME COMMENT '预警时间',
    `reminder_count` INT DEFAULT 0 COMMENT '提醒次数',
    `description` TEXT COMMENT '节点描述',
    `related_documents` JSON COMMENT '关联文书（JSON数组）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX `idx_case_time_node_case_id` (`case_id`),
    INDEX `idx_case_time_node_stage_id` (`stage_id`),
    INDEX `idx_case_time_node_type` (`node_type`),
    INDEX `idx_case_time_node_scheduled` (`scheduled_time`),
    INDEX `idx_case_time_node_warning` (`is_warning`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案件时间节点表';

-- ================================
-- 3. 质量检查规则表
-- 存储2800+监管规则，用于智能预评
-- ================================
CREATE TABLE IF NOT EXISTS `quality_rule` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '规则ID',
    `rule_code` VARCHAR(50) NOT NULL COMMENT '规则编码（唯一）',
    `rule_version` VARCHAR(20) DEFAULT '1.0' COMMENT '规则版本',
    `category` VARCHAR(50) NOT NULL COMMENT '规则类别：procedure-程序合规/document-文书规范/evidence-证据审查/fact-事实认定/law-法律适用/efficiency-办案效率/other-其他',
    `sub_category` VARCHAR(100) COMMENT '子类别',
    `check_item` VARCHAR(200) NOT NULL COMMENT '检查项名称',
    `check_type` VARCHAR(50) NOT NULL COMMENT '检查类型：required-必填/format-格式/range-范围/semantic-语义/logic-逻辑/cross-交叉验证',
    `rule_expression` TEXT COMMENT '规则表达式（JSON格式）',
    `rule_description` TEXT COMMENT '规则描述',
    `legal_basis` TEXT COMMENT '法律依据',
    `severity` INT DEFAULT 1 COMMENT '严重程度：1-提示/2-一般/3-重要/4-严重',
    `check_target` VARCHAR(100) COMMENT '检查对象：起诉状/证据/庭审笔录/判决书等',
    `applicable_case_types` JSON COMMENT '适用案件类型（JSON数组）',
    `example` TEXT COMMENT '示例',
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    `is_system` TINYINT(1) DEFAULT 1 COMMENT '是否系统规则',
    `created_by` BIGINT COMMENT '创建人ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX `idx_quality_rule_code` (`rule_code`),
    INDEX `idx_quality_rule_category` (`category`),
    INDEX `idx_quality_rule_target` (`check_target`),
    INDEX `idx_quality_rule_severity` (`severity`),
    INDEX `idx_quality_rule_active` (`is_active`),
    UNIQUE KEY `uk_quality_rule_code` (`rule_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质量检查规则表（2800+监管规则）';

-- ================================
-- 4. 预评任务表
-- 管理智能预评任务，实现自动分流
-- ================================
CREATE TABLE IF NOT EXISTS `pre_evaluation_task` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '任务ID',
    `task_no` VARCHAR(50) NOT NULL COMMENT '任务编号',
    `case_id` BIGINT NOT NULL COMMENT '关联案件ID',
    `case_no` VARCHAR(50) COMMENT '案件编号',
    `case_name` VARCHAR(200) COMMENT '案件名称',
    `case_type` VARCHAR(50) COMMENT '案件类型',
    `handler_id` BIGINT COMMENT '办案人ID',
    `handler_name` VARCHAR(100) COMMENT '办案人姓名',
    `status` VARCHAR(20) DEFAULT 'pending' COMMENT '任务状态：pending-待处理/running-运行中/completed-已完成/failed-失败',
    `evaluation_type` VARCHAR(20) COMMENT '评查类型：quick-快速评查/detailed-重点评查/manual-人工复核',
    `trigger_type` VARCHAR(20) DEFAULT 'auto' COMMENT '触发方式：auto-自动/manual-手动',
    `start_time` DATETIME COMMENT '开始时间',
    `end_time` DATETIME COMMENT '结束时间',
    `duration_seconds` INT COMMENT '耗时（秒）',
    `total_score` DECIMAL(5,2) DEFAULT 0 COMMENT '综合评分（0-100）',
    `procedure_score` DECIMAL(5,2) DEFAULT 0 COMMENT '程序合规评分',
    `document_score` DECIMAL(5,2) DEFAULT 0 COMMENT '文书质量评分',
    `evidence_score` DECIMAL(5,2) DEFAULT 0 COMMENT '证据审查评分',
    `law_score` DECIMAL(5,2) DEFAULT 0 COMMENT '法律适用评分',
    `efficiency_score` DECIMAL(5,2) DEFAULT 0 COMMENT '办案效率评分',
    `total_issues` INT DEFAULT 0 COMMENT '问题总数',
    `critical_issues` INT DEFAULT 0 COMMENT '严重问题数',
    `major_issues` INT DEFAULT 0 COMMENT '主要��题数',
    `minor_issues` INT DEFAULT 0 COMMENT '一般问题数',
    `risk_level` VARCHAR(20) COMMENT '风险等级：low-低/midium-中/high-高',
    `is_need_manual_review` TINYINT(1) DEFAULT 0 COMMENT '是否需要人工复核',
    `manual_review_remark` TEXT COMMENT '人工复核意见',
    `reviewer_id` BIGINT COMMENT '复核人ID',
    `review_time` DATETIME COMMENT '复核时间',
    `report_content` JSON COMMENT '评查报告内容（JSON）',
    `ai_model_version` VARCHAR(20) COMMENT 'AI模型版本',
    `error_message` TEXT COMMENT '错误信息',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX `idx_evaluation_task_case_id` (`case_id`),
    INDEX `idx_evaluation_task_no` (`task_no`),
    INDEX `idx_evaluation_task_status` (`status`),
    INDEX `idx_evaluation_task_type` (`evaluation_type`),
    INDEX `idx_evaluation_task_handler` (`handler_id`),
    INDEX `idx_evaluation_task_create_time` (`create_time`),
    INDEX `idx_evaluation_task_risk_level` (`risk_level`),
    UNIQUE KEY `uk_evaluation_task_no` (`task_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预评任务表（智能预评系统）';

-- ================================
-- 5. 质量问题表
-- 记录智能预评发现的具体问题
-- ================================
CREATE TABLE IF NOT EXISTS `quality_issue` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '问题ID',
    `task_id` BIGINT NOT NULL COMMENT '关联预评任务ID',
    `case_id` BIGINT NOT NULL COMMENT '关联案件ID',
    `rule_id` BIGINT COMMENT '关联规则ID',
    `issue_code` VARCHAR(50) COMMENT '问题编码',
    `document_id` BIGINT COMMENT '关联文书ID',
    `document_type` VARCHAR(50) COMMENT '文书类型',
    `issue_level` VARCHAR(20) NOT NULL COMMENT '问题等级：critical-严重/major-主要/minor-一般/tip-提示',
    `issue_category` VARCHAR(50) COMMENT '问题类别',
    `issue_description` TEXT NOT NULL COMMENT '问题描述',
    `document_position` VARCHAR(200) COMMENT '文书位置（章节/段落/行号）',
    `evidence_location` VARCHAR(200) COMMENT '证据位置',
    `suggestion` TEXT COMMENT '整改建议',
    `legal_basis` TEXT COMMENT '法律依据',
    `rule_reference` VARCHAR(100) COMMENT '规则引用',
    `is_auto_detected` TINYINT(1) DEFAULT 1 COMMENT '是否自动检测',
    `detection_method` VARCHAR(50) COMMENT '检测方式：nlp-自然语言处理/regex-正则匹配/semantic-语义分析/hybrid-混合',
    `confidence_score` DECIMAL(5,2) COMMENT '置信度（0-100）',
    `status` VARCHAR(20) DEFAULT 'pending' COMMENT '处理状态：pending-待处理/processing-处理中/resolved-已解决/rejected-已驳回',
    `handler_id` BIGINT COMMENT '处理人ID',
    `handler_remark` TEXT COMMENT '处理说明',
    `resolve_time` DATETIME COMMENT '解决时间',
    `is_ignored` TINYINT(1) DEFAULT 0 COMMENT '是否忽略',
    `ignore_reason` VARCHAR(500) COMMENT '忽略原因',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX `idx_quality_issue_task_id` (`task_id`),
    INDEX `idx_quality_issue_case_id` (`case_id`),
    INDEX `idx_quality_issue_rule_id` (`rule_id`),
    INDEX `idx_quality_issue_level` (`issue_level`),
    INDEX `idx_quality_issue_status` (`status`),
    INDEX `idx_quality_issue_document` (`document_id`),
    INDEX `idx_quality_issue_handler` (`handler_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质量问题表（智能预评发现问题）';

-- ================================
-- 6. 案件进度跟踪表
-- 记录案件各阶段的进度和耗时
-- ================================
CREATE TABLE IF NOT EXISTS `case_progress_track` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '跟踪ID',
    `case_id` BIGINT NOT NULL COMMENT '关联案件ID',
    `stage_id` BIGINT COMMENT '关联阶段ID',
    `event_type` VARCHAR(50) NOT NULL COMMENT '事件类型：start-开始/end-结束/transfer-转移/pause-暂停/resume-恢复',
    `event_name` VARCHAR(200) COMMENT '事件名称',
    `event_time` DATETIME NOT NULL COMMENT '事件时间',
    `operator_id` BIGINT COMMENT '操作人ID',
    `operator_name` VARCHAR(100) COMMENT '操作人姓名',
    `duration_seconds` INT COMMENT '持续时长（秒）',
    `description` TEXT COMMENT '事件描述',
    `related_documents` JSON COMMENT '关联文书',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_progress_track_case_id` (`case_id`),
    INDEX `idx_progress_track_stage_id` (`stage_id`),
    INDEX `idx_progress_track_event_time` (`event_time`),
    INDEX `idx_progress_track_event_type` (`event_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案件进度跟踪表';

-- ================================
-- 7. 学习统计表（扩展）
-- 用于数据驾驶舱的学习管理维度
-- ================================
CREATE TABLE IF NOT EXISTS `learning_statistics` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '统计ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `stat_date` DATE NOT NULL COMMENT '统计日期',
    `study_duration` INT DEFAULT 0 COMMENT '学习时长（分钟）',
    `knowledge_view_count` INT DEFAULT 0 COMMENT '知识浏览数',
    `case_view_count` INT DEFAULT 0 COMMENT '案例浏览数',
    `practice_count` INT DEFAULT 0 COMMENT '练习次数',
    `correct_rate` DECIMAL(5,2) COMMENT '正确率',
    `knowledge_coverage` DECIMAL(5,2) COMMENT '知识覆盖面',
    `case_analysis_count` INT DEFAULT 0 COMMENT '案例分析次数',
    `document_count` INT DEFAULT 0 COMMENT '文书编写数',
    `competition_participated` INT DEFAULT 0 COMMENT '参赛次数',
    `avg_score` DECIMAL(5,2) COMMENT '平均得分',
    `ranking` INT COMMENT '排名',
    `improvement_suggestions` JSON COMMENT '改进建议',
    `weak_points` JSON COMMENT '薄弱环节',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_learning_stat_user_id` (`user_id`),
    INDEX `idx_learning_stat_date` (`stat_date`),
    INDEX `idx_learning_stat_user_date` (`user_id`, `stat_date`),
    UNIQUE KEY `uk_learning_stat_unique` (`user_id`, `stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习统计表（数据驾驶舱）';

-- ================================
-- 8. 案件管理统计表（扩展）
-- 用于数据驾驶舱的案件管理维度
-- ================================
CREATE TABLE IF NOT EXISTS `case_management_statistics` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '统计ID',
    `stat_date` DATE NOT NULL COMMENT '统计日期',
    `stat_level` VARCHAR(20) DEFAULT 'all' COMMENT '统计层级：all-全部/dept-部门/user-个人',
    `dept_id` BIGINT COMMENT '部门ID',
    `user_id` BIGINT COMMENT '用户ID',
    `total_cases` INT DEFAULT 0 COMMENT '总案件数',
    `new_cases` INT DEFAULT 0 COMMENT '新收案件数',
    `processing_cases` INT DEFAULT 0 COMMENT '办理中案件数',
    `completed_cases` INT DEFAULT 0 COMMENT '已结案数',
    `delayed_cases` INT DEFAULT 0 COMMENT '延期案件数',
    `urgent_cases` INT DEFAULT 0 COMMENT '紧急案件数',
    `avg_processing_days` DECIMAL(5,2) COMMENT '平均办理天数',
    `on_time_completion_rate` DECIMAL(5,2) COMMENT '按时完成率',
    `quality_pass_rate` DECIMAL(5,2) COMMENT '质量合格率',
    `stage_distribution` JSON COMMENT '各阶段分布（JSON）',
    `case_type_distribution` JSON COMMENT '案件类型分布（JSON）',
    `top_issues` JSON COMMENT '常见问题TOP10',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_case_mgmt_stat_date` (`stat_date`),
    INDEX `idx_case_mgmt_stat_level` (`stat_level`),
    INDEX `idx_case_mgmt_dept_id` (`dept_id`),
    INDEX `idx_case_mgmt_user_id` (`user_id`),
    UNIQUE KEY `uk_case_mgmt_stat_unique` (`stat_date`, `stat_level`, `dept_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案件管理统计表（数据驾驶舱）';

-- ================================
-- 9. 质量监控统计表（扩展）
-- 用于数据驾驶舱的质量管理维度
-- ================================
CREATE TABLE IF NOT EXISTS `quality_monitoring_statistics` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '统计ID',
    `stat_date` DATE NOT NULL COMMENT '统计日期',
    `stat_level` VARCHAR(20) DEFAULT 'all' COMMENT '统计层级：all-全部/dept-部门/user-个人',
    `dept_id` BIGINT COMMENT '部门ID',
    `user_id` BIGINT COMMENT '用户ID',
    `total_evaluations` INT DEFAULT 0 COMMENT '总评查数',
    `passed_count` INT DEFAULT 0 COMMENT '合格数',
    `failed_count` INT DEFAULT 0 COMMENT '不合格数',
    `pass_rate` DECIMAL(5,2) COMMENT '合格率',
    `avg_score` DECIMAL(5,2) COMMENT '平均分',
    `high_risk_count` INT DEFAULT 0 COMMENT '高风险数',
    `medium_risk_count` INT DEFAULT 0 COMMENT '中风险数',
    `low_risk_count` INT DEFAULT 0 COMMENT '低风险数',
    `total_issues` INT DEFAULT 0 COMMENT '问题总数',
    `issue_category_distribution` JSON COMMENT '问题类别分布（JSON）',
    `issue_severity_distribution` JSON COMMENT '问题严重程度分布（JSON）',
    `common_issues` JSON COMMENT '常见问题TOP10',
    `quality_trend` JSON COMMENT '质量趋势（近30天）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_quality_mgmt_stat_date` (`stat_date`),
    INDEX `idx_quality_mgmt_stat_level` (`stat_level`),
    INDEX `idx_quality_mgmt_dept_id` (`dept_id`),
    INDEX `idx_quality_mgmt_user_id` (`user_id`),
    UNIQUE KEY `uk_quality_mgmt_stat_unique` (`stat_date`, `stat_level`, `dept_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质量监控统计表（数据驾驶舱）';

-- ================================
-- 10. 研判会商记录表
-- 记录数据驾驶舱的研判会商情况
-- ================================
CREATE TABLE IF NOT EXISTS `analysis_meeting` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    `meeting_no` VARCHAR(50) NOT NULL COMMENT '会议编号',
    `meeting_date` DATE NOT NULL COMMENT '会议日期',
    `title` VARCHAR(200) NOT NULL COMMENT '会议主题',
    `participants` JSON COMMENT '参会人员（JSON数组）',
    `dept_ids` JSON COMMENT '涉及部门（JSON数组）',
    `cases_discussed` JSON COMMENT '讨论案件（JSON数组）',
    `issues_found` JSON COMMENT '发现问题（JSON）',
    `action_items` JSON COMMENT '行动项（JSON）',
    `responsible_persons` JSON COMMENT '负责人（JSON）',
    `deadline` DATETIME COMMENT '完成期限',
    `status` VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending-待处理/processing-进行中/completed-已完成/overdue-逾期',
    `completion_rate` DECIMAL(5,2) COMMENT '完成率',
    `remark` TEXT COMMENT '备注',
    `create_user_id` BIGINT COMMENT '创建人ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX `idx_analysis_meeting_date` (`meeting_date`),
    INDEX `idx_analysis_meeting_status` (`status`),
    INDEX `idx_analysis_meeting_create_user` (`create_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='研判会商记录表';

-- ================================
-- 插入初始数据：质量检查规则示例
-- ================================
INSERT INTO `quality_rule` (`rule_code`, `category`, `check_item`, `check_type`, `rule_description`, `severity`, `check_target`) VALUES
-- 程序合规类
('PROC-001', 'procedure', '立案材料完整性', 'required', '起诉状必须包含当事人信息、诉讼请求、事实与理由', 2, '起诉状'),
('PROC-002', 'procedure', '答辩期限合规性', 'range', '被告答辩期不少于15日', 3, '案件流程'),
('PROC-003', 'procedure', '举证期限规范性', 'range', '举证期限应不少于15日', 2, '案件流程'),
('PROC-004', 'procedure', '开庭通知提前量', 'range', '开庭应提前3日送达传票', 3, '案件流程'),
-- 文书规范类
('DOC-001', 'document', '当事人信息完整性', 'required', '当事人信息必须包含姓名、身份证号、联系方式', 2, '起诉状'),
('DOC-002', 'document', '诉讼请求明确性', 'semantic', '诉讼请求应具体明确，有具体金额或行为要求', 2, '起诉状'),
('DOC-003', 'document', '事实与理由逻辑性', 'semantic', '事实与理由应逻辑清晰，与诉讼请求对应', 2, '起诉状'),
('DOC-004', 'document', '证据清单规范性', 'format', '证据清单应包含证据编号、名称、来源、证明目的', 2, '证据清单'),
('DOC-005', 'document', '判决书结构完整性', 'required', '判决书应包含事实认定、法律适用、判决结果', 3, '判决书'),
('DOC-006', 'document', '引用法条准确性', 'semantic', '引用法条应与案件事实相关且准确', 3, '判决书'),
-- 证据审查类
('EVI-001', 'evidence', '证据形式合法性', 'logic', '证据形式应符合法律规定', 3, '证据材料'),
('EVI-002', 'evidence', '证据关联性', 'semantic', '证据应与案件事实相关', 3, '证据材料'),
('EVI-003', 'evidence', '证据链条完整性', 'logic', '关键事实应有充分证据支持', 3, '证据材料'),
-- 法律适用类
('LAW-001', 'law', '法条引用准确性', 'semantic', '引用的法条应准确无误', 3, '判决书'),
('LAW-002', 'law', '法律适用适当性', 'semantic', '适用的法律应与案件性质相符', 4, '判决书'),
('LAW-003', 'law', '司法解释适用', 'semantic', '应正确适用相关司法解释', 2, '判决书'),
-- 办案效率类
('EFF-001', 'efficiency', '立案审查期限', 'range', '立案审查应在7日内完成', 2, '案件流程'),
('EFF-002', 'efficiency', '审理期限合规性', 'range', '普通程序应在6个月内审结', 3, '案件流程'),
('EFF-003', 'efficiency', '超期预警', 'range', '临近期限应提前预警', 2, '案件流程');

-- ================================
-- 插入初始数据：案件阶段配置
-- ================================
INSERT INTO `case_stage_config` (`stage_code`, `stage_name`, `stage_order`, `expected_duration_days`, `description`) VALUES
('receiving', '收案阶段', 1, 7, '接收案件材料，进行立案审查'),
('filing', '立案阶段', 2, 7, '决定是否立案，送达受理通知'),
('review', '审查起诉阶段', 3, 30, '审查案件材料，讯问犯罪嫌疑人'),
('prosecution', '起诉阶段', 4, 15, '提起公诉，移送法院'),
('trial', '审判阶段', 5, 180, '法院审理，开庭判决'),
('completion', '结案归档', 6, 30, '案件结案，整理归档');

-- 注意：case_stage_config 表在之前的迁移文件中已存在，这里只插入数据
