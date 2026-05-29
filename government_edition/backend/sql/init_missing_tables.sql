-- ============================================
-- 青朗法治智能法律服务平台 - 数据库表结构
-- 创建时间: 2026-05-07
-- ============================================

USE legal_gov;

-- ============================================
-- 1. 涉案财物期限预警表
-- ============================================
CREATE TABLE IF NOT EXISTS `asset_deadline_warning` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `asset_id` BIGINT COMMENT '关联的涉案财物ID',
    `case_id` BIGINT COMMENT '关联案件ID',
    `case_no` VARCHAR(100) COMMENT '案件编号',
    `case_name` VARCHAR(500) COMMENT '案件名称',
    `asset_name` VARCHAR(200) COMMENT '财物名称',
    `asset_type` VARCHAR(50) COMMENT '财物类型：money-资金, property-房产, vehicle-车辆, evidence-证据, other-其他',
    `current_stage` VARCHAR(50) COMMENT '当前流程阶段',
    `stage_start_date` DATE COMMENT '阶段开始日期',
    `stage_deadline_date` DATE COMMENT '阶段截止日期',
    `legal_deadline_days` INT COMMENT '法定时限天数',
    `custom_remind_days` INT DEFAULT 3 COMMENT '提前提醒天数',
    `next_stage` VARCHAR(50) COMMENT '下一步流程阶段',
    `next_operation` VARCHAR(500) COMMENT '下一步操作描述',
    `legal_basis` TEXT COMMENT '下一步操作的法律依据',
    `warning_type` VARCHAR(50) COMMENT '预警类型',
    `warning_description` VARCHAR(500) COMMENT '预警描述',
    `warning_level` VARCHAR(20) COMMENT '预警级别',
    `warning_status` VARCHAR(20) DEFAULT 'NORMAL' COMMENT '预警状态',
    `handle_status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '处理状态',
    `handle_time` DATETIME COMMENT '处理时间',
    `handler_id` BIGINT COMMENT '处理人ID',
    `handle_remark` VARCHAR(500) COMMENT '处理备注',
    `first_remind_time` DATETIME COMMENT '首次提醒时间',
    `second_remind_time` DATETIME COMMENT '二次提醒时间',
    `remaining_days` INT COMMENT '剩余天数',
    `warning_time` DATETIME COMMENT '预警生成时间',
    `warning_reason` VARCHAR(500) COMMENT '预警原因',
    `suggestion` TEXT COMMENT '处理建议',
    `confidence` INT COMMENT 'AI置信度',
    `create_user_id` BIGINT COMMENT '创建人ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    INDEX `idx_case_id` (`case_id`),
    INDEX `idx_asset_id` (`asset_id`),
    INDEX `idx_deadline_date` (`stage_deadline_date`),
    INDEX `idx_warning_status` (`warning_status`),
    INDEX `idx_handle_status` (`handle_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='涉案财物期限预警表';

-- ============================================
-- 2. 财物同步记录表
-- ============================================
CREATE TABLE IF NOT EXISTS `asset_sync_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `asset_id` BIGINT COMMENT '关联的财物ID',
    `case_id` BIGINT COMMENT '关联的案件ID',
    `case_no` VARCHAR(100) COMMENT '案件编号',
    `case_name` VARCHAR(500) COMMENT '案件名称',
    `department_id` BIGINT COMMENT '部门ID',
    `department_name` VARCHAR(100) COMMENT '部门名称',
    `handler_id` BIGINT COMMENT '承办人ID',
    `handler_name` VARCHAR(100) COMMENT '承办人姓名',
    `sync_scope` VARCHAR(20) DEFAULT 'ALL' COMMENT '同步范围：DEPT-部门级, COURT-全院级, ALL-全部',
    `sync_status` VARCHAR(20) DEFAULT 'SYNCED' COMMENT '同步状态',
    `operation_type` VARCHAR(20) COMMENT '操作类型：CREATE, UPDATE, DELETE, CONFIRM',
    `operator_id` BIGINT COMMENT '操作人ID',
    `operator_name` VARCHAR(100) COMMENT '操作人姓名',
    `sync_time` DATETIME COMMENT '同步时间',
    `sync_remarks` TEXT COMMENT '同步备注',
    `asset_name` VARCHAR(200) COMMENT '财物名称',
    `asset_type` VARCHAR(50) COMMENT '财物类型',
    `asset_value` DECIMAL(18,2) COMMENT '财物价值',
    `asset_status` VARCHAR(50) COMMENT '财物状态',
    `statistics_snapshot` TEXT COMMENT '统计数据快照',
    `sync_version` INT DEFAULT 1 COMMENT '同步版本号',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_case_id` (`case_id`),
    INDEX `idx_asset_id` (`asset_id`),
    INDEX `idx_department_id` (`department_id`),
    INDEX `idx_sync_time` (`sync_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='财物同步记录表';

-- ============================================
-- 3. 涉案财物表
-- ============================================
CREATE TABLE IF NOT EXISTS `case_asset` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `case_id` BIGINT COMMENT '关联案件ID',
    `case_no` VARCHAR(100) COMMENT '案件编号',
    `asset_name` VARCHAR(200) COMMENT '财物名称',
    `asset_type` VARCHAR(50) COMMENT '财物类型',
    `description` TEXT COMMENT '财物描述',
    `quantity` INT DEFAULT 1 COMMENT '数量',
    `unit` VARCHAR(20) COMMENT '单位',
    `estimated_value` DECIMAL(18,2) COMMENT '估计价值',
    `actual_value` DECIMAL(18,2) COMMENT '实际价值',
    `status` VARCHAR(50) COMMENT '财物状态',
    `custodian` VARCHAR(100) COMMENT '保管人',
    `storage_location` VARCHAR(200) COMMENT '存放地点',
    `seizure_date` DATETIME COMMENT '扣押日期',
    `freeze_date` DATETIME COMMENT '冻结日期',
    `unfreeze_date` DATETIME COMMENT '解冻日期',
    `release_date` DATETIME COMMENT '释放日期',
    `current_stage` VARCHAR(50) COMMENT '流程阶段',
    `stage_start_date` DATE COMMENT '阶段开始日期',
    `stage_deadline_date` DATE COMMENT '阶段截止日期',
    `legal_deadline_days` INT COMMENT '法定时限天数',
    `custom_remind_days` INT DEFAULT 3 COMMENT '自定义提醒天数',
    `next_stage` VARCHAR(50) COMMENT '下一步流程阶段',
    `next_operation` VARCHAR(500) COMMENT '下一步操作',
    `has_warning` TINYINT(1) DEFAULT 0 COMMENT '是否已生成预警',
    `warning_id` BIGINT COMMENT '预警ID',
    `remarks` TEXT COMMENT '备注',
    `create_user_id` BIGINT COMMENT '创建人ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_case_id` (`case_id`),
    INDEX `idx_asset_type` (`asset_type`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='涉案财物表';

-- ============================================
-- 4. 案件文档表
-- ============================================
CREATE TABLE IF NOT EXISTS `case_document` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `case_id` BIGINT COMMENT '关联案件ID',
    `document_type` VARCHAR(50) COMMENT '文档类型',
    `document_name` VARCHAR(200) COMMENT '文档名称',
    `content` TEXT COMMENT '文档内容',
    `current_version` INT DEFAULT 1 COMMENT '当前版本',
    `status` VARCHAR(20) DEFAULT 'draft' COMMENT '状态',
    `create_user_id` BIGINT COMMENT '创建人ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_case_id` (`case_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案件文档表';

-- ============================================
-- 5. 案件文档版本表
-- ============================================
CREATE TABLE IF NOT EXISTS `case_document_version` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `case_id` BIGINT COMMENT '关联案件ID',
    `document_id` BIGINT COMMENT '关联文档ID',
    `version_number` INT COMMENT '版本号',
    `content` TEXT COMMENT '文档内容',
    `content_hash` VARCHAR(64) COMMENT '内容哈希',
    `change_summary` VARCHAR(500) COMMENT '变更摘要',
    `change_type` VARCHAR(20) COMMENT '变更类型',
    `submit_time` DATETIME COMMENT '提交时间',
    `submit_user_id` BIGINT COMMENT '提交人ID',
    `submit_user_name` VARCHAR(100) COMMENT '提交人姓名',
    `previous_version_id` BIGINT COMMENT '前一版本ID',
    `approve_status` VARCHAR(20) DEFAULT 'pending' COMMENT '审批状态',
    `approve_comment` VARCHAR(500) COMMENT '审批意见',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_document_id` (`document_id`),
    INDEX `idx_case_id` (`case_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案件文档版本表';

-- ============================================
-- 6. 文书矛盾记录表
-- ============================================
CREATE TABLE IF NOT EXISTS `document_contradiction` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `case_id` BIGINT COMMENT '关联案件ID',
    `detail` TEXT COMMENT '矛盾详情',
    `document_id1` BIGINT COMMENT '文档1ID',
    `version_id1` BIGINT COMMENT '版本1ID',
    `document_id2` BIGINT COMMENT '文档2ID',
    `version_id2` BIGINT COMMENT '版本2ID',
    `contradiction_type` VARCHAR(50) COMMENT '矛盾类型',
    `contradiction_content` TEXT COMMENT '矛盾内容',
    `contradiction_location1` VARCHAR(200) COMMENT '矛盾位置1',
    `contradiction_location2` VARCHAR(200) COMMENT '矛盾位置2',
    `severity` VARCHAR(20) COMMENT '严重程度',
    `status` VARCHAR(20) DEFAULT 'detected' COMMENT '状态',
    `review_comment` TEXT COMMENT '审核意见',
    `detected_by` VARCHAR(20) DEFAULT 'auto' COMMENT '检测方式',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_case_id` (`case_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文书矛盾记录表';

-- ============================================
-- 7. AI评查记录表
-- ============================================
CREATE TABLE IF NOT EXISTS `ai_score_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `case_id` BIGINT COMMENT '关联案件ID',
    `case_no` VARCHAR(100) COMMENT '案件编号',
    `case_name` VARCHAR(500) COMMENT '案件名称',
    `entity_score` DECIMAL(10,2) COMMENT '实体维度评分',
    `entity_max_score` DECIMAL(10,2) DEFAULT 100 COMMENT '实体维度满分',
    `entity_weight` DECIMAL(5,2) DEFAULT 0.33 COMMENT '实体维度权重',
    `entity_detail` TEXT COMMENT '实体维度详情',
    `procedure_score` DECIMAL(10,2) COMMENT '程序维度评分',
    `procedure_max_score` DECIMAL(10,2) DEFAULT 100 COMMENT '程序维度满分',
    `procedure_weight` DECIMAL(5,2) DEFAULT 0.33 COMMENT '程序维度权重',
    `procedure_detail` TEXT COMMENT '程序维度详情',
    `document_score` DECIMAL(10,2) COMMENT '文书维度评分',
    `document_max_score` DECIMAL(10,2) DEFAULT 100 COMMENT '文书维度满分',
    `document_weight` DECIMAL(5,2) DEFAULT 0.34 COMMENT '文书维度权重',
    `document_detail` TEXT COMMENT '文书维度详情',
    `total_score` DECIMAL(10,2) COMMENT '综合评分',
    `total_max_score` DECIMAL(10,2) DEFAULT 100 COMMENT '综合满分',
    `score_level` VARCHAR(20) COMMENT '评分等级',
    `level_text` VARCHAR(20) COMMENT '等级文字',
    `calculation_process` TEXT COMMENT '计算过程',
    `scoring_criteria` TEXT COMMENT '评分标准',
    `ai_analysis` TEXT COMMENT 'AI分析',
    `suggestions` TEXT COMMENT '改进建议',
    `issues_found` TEXT COMMENT '发现的问题',
    `major_issues_count` INT DEFAULT 0 COMMENT '重大问题数',
    `general_issues_count` INT DEFAULT 0 COMMENT '一般问题数',
    `minor_issues_count` INT DEFAULT 0 COMMENT '轻微问题数',
    `assessment_type` VARCHAR(20) DEFAULT 'AUTO' COMMENT '评查类型',
    `assessment_scope` VARCHAR(50) COMMENT '评查范围',
    `assessment_intensity` INT DEFAULT 1 COMMENT '评查强度',
    `assessor_id` BIGINT COMMENT '评查人ID',
    `assessor_name` VARCHAR(100) COMMENT '评查人姓名',
    `reviewer_id` BIGINT COMMENT '审核人ID',
    `reviewer_name` VARCHAR(100) COMMENT '审核人姓名',
    `review_status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '审核状态',
    `review_remark` TEXT COMMENT '审核意见',
    `review_time` DATETIME COMMENT '审核时间',
    `handler_id` BIGINT COMMENT '承办人ID',
    `handler_name` VARCHAR(100) COMMENT '承办人姓名',
    `department_id` BIGINT COMMENT '部门ID',
    `department_name` VARCHAR(100) COMMENT '部门名称',
    `case_category` VARCHAR(50) COMMENT '案件分类',
    `case_type` VARCHAR(50) COMMENT '案件类型',
    `status` VARCHAR(20) DEFAULT 'PROCESSING' COMMENT '状态',
    `assessment_time` DATETIME COMMENT '评查时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_case_id` (`case_id`),
    INDEX `idx_assessment_time` (`assessment_time`),
    INDEX `idx_handler_id` (`handler_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI评查记录表';

-- ============================================
-- 8. 质量规则表
-- ============================================
CREATE TABLE IF NOT EXISTS `quality_rule` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `rule_code` VARCHAR(50) COMMENT '规则编码',
    `rule_version` VARCHAR(20) COMMENT '规则版本',
    `category` VARCHAR(50) COMMENT '规则类别',
    `sub_category` VARCHAR(50) COMMENT '子类别',
    `check_item` VARCHAR(200) COMMENT '检查项',
    `check_type` VARCHAR(50) COMMENT '检查类型',
    `rule_expression` TEXT COMMENT '规则表达式',
    `rule_description` TEXT COMMENT '规则描述',
    `legal_basis` TEXT COMMENT '法律依据',
    `severity` INT DEFAULT 1 COMMENT '严重程度',
    `check_target` VARCHAR(50) COMMENT '检查对象',
    `applicable_case_types` TEXT COMMENT '适用案件类型',
    `example` TEXT COMMENT '示例',
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    `is_system` TINYINT(1) DEFAULT 0 COMMENT '是否系统规则',
    `created_by` BIGINT COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_category` (`category`),
    INDEX `idx_is_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质量规则表';

-- ============================================
-- 9. 评查指标表
-- ============================================
CREATE TABLE IF NOT EXISTS `assessment_indicator` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `indicator_code` VARCHAR(50) COMMENT '指标编码',
    `indicator_name` VARCHAR(100) COMMENT '指标名称',
    `indicator_type` VARCHAR(20) COMMENT '指标类型',
    `description` TEXT COMMENT '指标描述',
    `max_score` DECIMAL(10,2) DEFAULT 100 COMMENT '最高分',
    `weight` DECIMAL(5,2) DEFAULT 1 COMMENT '权重',
    `calculation_formula` VARCHAR(500) COMMENT '计算公式',
    `scoring_rule` TEXT COMMENT '评分规则',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_indicator_code` (`indicator_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评查指标表';

-- ============================================
-- 10. 工作日历提醒表
-- ============================================
CREATE TABLE IF NOT EXISTS `work_calendar_reminder` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `title` VARCHAR(200) COMMENT '标题',
    `description` TEXT COMMENT '描述',
    `reminder_type` VARCHAR(50) COMMENT '提醒类型',
    `event_date` DATE COMMENT '事件日期',
    `event_time` VARCHAR(10) COMMENT '事件时间',
    `case_id` BIGINT COMMENT '关联案件ID',
    `case_no` VARCHAR(100) COMMENT '案件编号',
    `case_name` VARCHAR(500) COMMENT '案件名称',
    `reminder_enabled` TINYINT(1) DEFAULT 1 COMMENT '是否启用提醒',
    `reminder_before_minutes` INT COMMENT '提前分钟数',
    `reminder_ahead_days` INT COMMENT '提前天数',
    `status` VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态',
    `user_id` BIGINT COMMENT '用户ID',
    `user_name` VARCHAR(100) COMMENT '用户姓名',
    `creator_id` BIGINT COMMENT '创建人ID',
    `creator_name` VARCHAR(100) COMMENT '创建人姓名',
    `is_reminded` TINYINT(1) DEFAULT 0 COMMENT '是否已提醒',
    `reminded_time` DATETIME COMMENT '提醒时间',
    `remark` TEXT COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_case_id` (`case_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_event_date` (`event_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工作日历提醒表';

-- ============================================
-- 11. 值字典表
-- ============================================
CREATE TABLE IF NOT EXISTS `value_dictionary` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `dict_type` VARCHAR(50) COMMENT '字典类型',
    `dict_value` VARCHAR(100) COMMENT '字典值',
    `dict_label` VARCHAR(100) COMMENT '字典标签',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    `description` VARCHAR(500) COMMENT '描述',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_dict_type` (`dict_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='值字典表';

-- ============================================
-- 12. 法律文书表
-- ============================================
CREATE TABLE IF NOT EXISTS `legal_document` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `case_id` BIGINT COMMENT '关联案件ID',
    `case_name` VARCHAR(500) COMMENT '案件名称',
    `document_no` VARCHAR(100) COMMENT '文书编号',
    `document_type` VARCHAR(50) COMMENT '文书类型',
    `document_category` VARCHAR(50) COMMENT '文书分类',
    `file_name` VARCHAR(200) COMMENT '文件名',
    `file_path` VARCHAR(500) COMMENT '文件路径',
    `file_size` BIGINT COMMENT '文件大小',
    `file_md5` VARCHAR(64) COMMENT '文件MD5',
    `file_extension` VARCHAR(20) COMMENT '文件扩展名',
    `page_count` INT COMMENT '页数',
    `parse_status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '解析状态',
    `parsed_at` DATETIME COMMENT '解析时间',
    `parse_error` TEXT COMMENT '解析错误',
    `is_scanned` TINYINT(1) DEFAULT 0 COMMENT '是否扫描件',
    `extracted_data` TEXT COMMENT '提取的数据',
    `extraction_summary` TEXT COMMENT '提取摘要',
    `version` INT DEFAULT 1 COMMENT '版本',
    `previous_version` INT COMMENT '前一版本',
    `uploaded_by` VARCHAR(100) COMMENT '上传人',
    `uploaded_at` DATETIME COMMENT '上传时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_case_id` (`case_id`),
    INDEX `idx_document_type` (`document_type`),
    INDEX `idx_parse_status` (`parse_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='法律文书表';

-- ============================================
-- 13. 卡片纠正反馈表
-- ============================================
CREATE TABLE IF NOT EXISTS `card_correction_feedback` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `fill_record_id` BIGINT COMMENT '填卡记录ID',
    `document_id` BIGINT COMMENT '文档ID',
    `case_id` BIGINT COMMENT '案件ID',
    `card_code` VARCHAR(50) COMMENT '卡片编码',
    `card_name` VARCHAR(100) COMMENT '卡片名称',
    `original_value` TEXT COMMENT '原始值',
    `corrected_value` TEXT COMMENT '纠正值',
    `correction_reason` TEXT COMMENT '纠正原因',
    `correction_type` VARCHAR(50) COMMENT '纠正类型',
    `correction_detail` TEXT COMMENT '纠正详情',
    `corrected_by` VARCHAR(100) COMMENT '纠正人',
    `corrected_at` DATETIME COMMENT '纠正时间',
    `is_used_for_training` TINYINT(1) DEFAULT 0 COMMENT '是否用于训练',
    `training_status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '训练状态',
    `trained_at` DATETIME COMMENT '训练时间',
    `training_batch` VARCHAR(50) COMMENT '训练批次',
    `original_confidence` DOUBLE COMMENT '原始置信度',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_case_id` (`case_id`),
    INDEX `idx_fill_record_id` (`fill_record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='卡片纠正反馈表';

-- ============================================
-- 14. 卡片填录记录表
-- ============================================
CREATE TABLE IF NOT EXISTS `card_fill_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `case_id` BIGINT COMMENT '案件ID',
    `case_name` VARCHAR(500) COMMENT '案件名称',
    `document_id` BIGINT COMMENT '文档ID',
    `document_type` VARCHAR(50) COMMENT '文档类型',
    `filled_data` TEXT COMMENT '填录数据',
    `filled_data_formatted` TEXT COMMENT '格式化数据',
    `confidence_scores` TEXT COMMENT '置信度评分',
    `total_cards` INT DEFAULT 0 COMMENT '总卡片数',
    `auto_fill_count` INT DEFAULT 0 COMMENT '自动填录数',
    `manual_fill_count` INT DEFAULT 0 COMMENT '手动填录数',
    `auto_fill_rate` DECIMAL(5,2) COMMENT '自动填录率',
    `avg_confidence` DECIMAL(5,2) COMMENT '平均置信度',
    `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态',
    `status_remark` VARCHAR(500) COMMENT '状态备注',
    `reviewed_by` VARCHAR(100) COMMENT '审核人',
    `reviewed_at` DATETIME COMMENT '审核时间',
    `review_comment` TEXT COMMENT '审核意见',
    `version` INT DEFAULT 1 COMMENT '版本',
    `previous_version` INT COMMENT '前一版本',
    `change_log` TEXT COMMENT '变更日志',
    `has_low_confidence` TINYINT(1) DEFAULT 0 COMMENT '是否有低置信度',
    `low_confidence_fields` TEXT COMMENT '低置信度字段',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_case_id` (`case_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='卡片填录记录表';

-- ============================================
-- 15. 案件卡片配置表
-- ============================================
CREATE TABLE IF NOT EXISTS `case_card_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `card_code` VARCHAR(50) COMMENT '卡片编码',
    `card_name` VARCHAR(100) COMMENT '卡片名称',
    `card_type` VARCHAR(50) COMMENT '卡片类型',
    `extraction_source` VARCHAR(200) COMMENT '提取来源',
    `extraction_rule` TEXT COMMENT '提取规则',
    `data_type` VARCHAR(50) COMMENT '数据类型',
    `max_length` INT COMMENT '最大长度',
    `is_required` TINYINT(1) DEFAULT 0 COMMENT '是否必填',
    `value_range` VARCHAR(500) COMMENT '值范围',
    `reference_table` VARCHAR(100) COMMENT '引用表',
    `mapping_strategy` VARCHAR(50) COMMENT '映射策略',
    `transform_rule` TEXT COMMENT '转换规则',
    `priority` INT DEFAULT 0 COMMENT '优先级',
    `conflict_strategy` VARCHAR(50) COMMENT '冲突策略',
    `version` VARCHAR(20) DEFAULT '1.0' COMMENT '版本',
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    `created_by` VARCHAR(100) COMMENT '创建人',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_card_code` (`card_code`),
    INDEX `idx_card_type` (`card_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案件卡片配置表';

-- ============================================
-- 16. 文书类型配置表
-- ============================================
CREATE TABLE IF NOT EXISTS `document_type_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `document_type` VARCHAR(50) COMMENT '文书类型',
    `type_name` VARCHAR(100) COMMENT '类型名称',
    `applicable_case_types` TEXT COMMENT '适用案件类型',
    `required_cards` TEXT COMMENT '必填卡片',
    `optional_cards` TEXT COMMENT '选填卡片',
    `extraction_priority` INT DEFAULT 0 COMMENT '提取优先级',
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_document_type` (`document_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文书类型配置表';

-- ============================================
-- 17. 案件时间节点表
-- ============================================
CREATE TABLE IF NOT EXISTS `case_time_node` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `case_id` BIGINT COMMENT '案件ID',
    `case_no` VARCHAR(100) COMMENT '案件编号',
    `stage_code` VARCHAR(50) COMMENT '阶段编码',
    `stage_name` VARCHAR(100) COMMENT '阶段名称',
    `node_name` VARCHAR(100) COMMENT '节点名称',
    `deadline_date` DATE COMMENT '截止日期',
    `deadline_type` VARCHAR(20) COMMENT '期限类型',
    `legal_days` INT COMMENT '法定天数',
    `actual_date` DATE COMMENT '实际日期',
    `is_overdue` TINYINT(1) DEFAULT 0 COMMENT '是否超期',
    `overdue_days` INT DEFAULT 0 COMMENT '超期天数',
    `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态',
    `remark` TEXT COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_case_id` (`case_id`),
    INDEX `idx_deadline_date` (`deadline_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案件时间节点表';

-- ============================================
-- 18. 案件时限表
-- ============================================
CREATE TABLE IF NOT EXISTS `case_time_limit` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `case_id` BIGINT COMMENT '案件ID',
    `case_no` VARCHAR(100) COMMENT '案件编号',
    `stage_code` VARCHAR(50) COMMENT '阶段编码',
    `stage_name` VARCHAR(100) COMMENT '阶段名称',
    `time_limit_type` VARCHAR(50) COMMENT '时限类型',
    `legal_deadline` DATE COMMENT '法定期限',
    `actual_deadline` DATE COMMENT '实际期限',
    `remaining_days` INT COMMENT '剩余天数',
    `warning_level` VARCHAR(20) COMMENT '预警级别',
    `is_overdue` TINYINT(1) DEFAULT 0 COMMENT '是否超期',
    `handle_status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '处理状态',
    `handler_id` BIGINT COMMENT '处理人ID',
    `handler_name` VARCHAR(100) COMMENT '处理人姓名',
    `remark` TEXT COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_case_id` (`case_id`),
    INDEX `idx_legal_deadline` (`legal_deadline`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案件时限表';

-- ============================================
-- 19. 评查汇总表
-- ============================================
CREATE TABLE IF NOT EXISTS `assessment_summary` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `case_id` BIGINT COMMENT '案件ID',
    `case_no` VARCHAR(100) COMMENT '案件编号',
    `case_name` VARCHAR(500) COMMENT '案件名称',
    `assessment_date` DATE COMMENT '评查日期',
    `total_score` DECIMAL(10,2) COMMENT '总分',
    `score_level` VARCHAR(20) COMMENT '等级',
    `level_text` VARCHAR(20) COMMENT '等级文字',
    `entity_score` DECIMAL(10,2) COMMENT '实体得分',
    `procedure_score` DECIMAL(10,2) COMMENT '程序得分',
    `document_score` DECIMAL(10,2) COMMENT '文书得分',
    `issues_count` INT DEFAULT 0 COMMENT '问题数量',
    `major_issues` INT DEFAULT 0 COMMENT '重大问题',
    `general_issues` INT DEFAULT 0 COMMENT '一般问题',
    `minor_issues` INT DEFAULT 0 COMMENT '轻微问题',
    `handler_id` BIGINT COMMENT '承办人ID',
    `handler_name` VARCHAR(100) COMMENT '承办人姓名',
    `department_id` BIGINT COMMENT '部门ID',
    `department_name` VARCHAR(100) COMMENT '部门名称',
    `assessor_id` BIGINT COMMENT '评查人ID',
    `assessor_name` VARCHAR(100) COMMENT '评查人姓名',
    `status` VARCHAR(20) DEFAULT 'COMPLETED' COMMENT '状态',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_case_id` (`case_id`),
    INDEX `idx_assessment_date` (`assessment_date`),
    INDEX `idx_handler_id` (`handler_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评查汇总表';

-- ============================================
-- 20. 案件统计表
-- ============================================
CREATE TABLE IF NOT EXISTS `case_statistics` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `stat_date` DATE COMMENT '统计日期',
    `department_id` BIGINT COMMENT '部门ID',
    `department_name` VARCHAR(100) COMMENT '部门名称',
    `case_category` VARCHAR(50) COMMENT '案件分类',
    `case_type` VARCHAR(50) COMMENT '案件类型',
    `total_cases` INT DEFAULT 0 COMMENT '案件总数',
    `new_cases` INT DEFAULT 0 COMMENT '新收案件',
    `closed_cases` INT DEFAULT 0 COMMENT '结案案件',
    `pending_cases` INT DEFAULT 0 COMMENT '待办案件',
    `overdue_cases` INT DEFAULT 0 COMMENT '超期案件',
    `avg_process_days` DECIMAL(10,2) COMMENT '平均办理天数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_stat_date` (`stat_date`),
    INDEX `idx_department_id` (`department_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案件统计表';

-- ============================================
-- 21. 质量统计表
-- ============================================
CREATE TABLE IF NOT EXISTS `quality_statistics` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `stat_date` DATE COMMENT '统计日期',
    `department_id` BIGINT COMMENT '部门ID',
    `department_name` VARCHAR(100) COMMENT '部门名称',
    `assessed_cases` INT DEFAULT 0 COMMENT '评查案件数',
    `total_score` DECIMAL(10,2) COMMENT '总分',
    `avg_score` DECIMAL(10,2) COMMENT '平均分',
    `excellent_count` INT DEFAULT 0 COMMENT '优秀数',
    `good_count` INT DEFAULT 0 COMMENT '良好数',
    `qualified_count` INT DEFAULT 0 COMMENT '合格数',
    `unqualified_count` INT DEFAULT 0 COMMENT '不合格数',
    `total_issues` INT DEFAULT 0 COMMENT '总问题数',
    `major_issues` INT DEFAULT 0 COMMENT '重大问题数',
    `general_issues` INT DEFAULT 0 COMMENT '一般问题数',
    `minor_issues` INT DEFAULT 0 COMMENT '轻微问题数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_stat_date` (`stat_date`),
    INDEX `idx_department_id` (`department_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质量统计表';

-- ============================================
-- 22. 学习统计表
-- ============================================
CREATE TABLE IF NOT EXISTS `learning_statistics` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT COMMENT '用户ID',
    `user_name` VARCHAR(100) COMMENT '用户姓名',
    `department_id` BIGINT COMMENT '部门ID',
    `department_name` VARCHAR(100) COMMENT '部门名称',
    `learning_date` DATE COMMENT '学习日期',
    `learning_type` VARCHAR(50) COMMENT '学习类型',
    `learning_duration` INT DEFAULT 0 COMMENT '学习时长(分钟)',
    `documents_viewed` INT DEFAULT 0 COMMENT '查看文书数',
    `cases_studied` INT DEFAULT 0 COMMENT '学习案件数',
    `quiz_score` DECIMAL(5,2) COMMENT '测验分数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_learning_date` (`learning_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习统计表';

-- ============================================
-- 23. AI提取日志表
-- ============================================
CREATE TABLE IF NOT EXISTS `ai_extraction_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `case_id` BIGINT COMMENT '案件ID',
    `document_id` BIGINT COMMENT '文档ID',
    `document_type` VARCHAR(50) COMMENT '文档类型',
    `extraction_type` VARCHAR(50) COMMENT '提取类型',
    `input_data` TEXT COMMENT '输入数据',
    `output_data` TEXT COMMENT '输出数据',
    `confidence` DECIMAL(5,2) COMMENT '置信度',
    `status` VARCHAR(20) DEFAULT 'SUCCESS' COMMENT '状态',
    `error_message` TEXT COMMENT '错误信息',
    `processing_time` INT COMMENT '处理时间(毫秒)',
    `model_version` VARCHAR(50) COMMENT '模型版本',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_case_id` (`case_id`),
    INDEX `idx_document_id` (`document_id`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI提取日志表';

-- ============================================
-- 24. 质量题目表
-- ============================================
CREATE TABLE IF NOT EXISTS `quality_issue` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `case_id` BIGINT COMMENT '案件ID',
    `case_no` VARCHAR(100) COMMENT '案件编号',
    `assessment_id` BIGINT COMMENT '评查记录ID',
    `issue_type` VARCHAR(50) COMMENT '问题类型',
    `issue_category` VARCHAR(50) COMMENT '问题分类',
    `issue_description` TEXT COMMENT '问题描述',
    `severity` VARCHAR(20) COMMENT '严重程度',
    `rule_code` VARCHAR(50) COMMENT '规则编码',
    `legal_basis` TEXT COMMENT '法律依据',
    `suggestion` TEXT COMMENT '整改建议',
    `is_resolved` TINYINT(1) DEFAULT 0 COMMENT '是否整改',
    `resolve_remark` TEXT COMMENT '整改说明',
    `resolve_time` DATETIME COMMENT '整改时间',
    `reviewer_id` BIGINT COMMENT '审核人ID',
    `reviewer_name` VARCHAR(100) COMMENT '审核人姓名',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_case_id` (`case_id`),
    INDEX `idx_assessment_id` (`assessment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质量题目表';

-- ============================================
-- 25. 预评估任务表
-- ============================================
CREATE TABLE IF NOT EXISTS `pre_evaluation_task` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `case_id` BIGINT COMMENT '案件ID',
    `case_no` VARCHAR(100) COMMENT '案件编号',
    `case_name` VARCHAR(500) COMMENT '案件名称',
    `evaluation_type` VARCHAR(50) COMMENT '评估类型',
    `input_data` TEXT COMMENT '输入数据',
    `result_data` TEXT COMMENT '结果数据',
    `confidence` DECIMAL(5,2) COMMENT '置信度',
    `risk_level` VARCHAR(20) COMMENT '风险等级',
    `risk_factors` TEXT COMMENT '风险因素',
    `suggestions` TEXT COMMENT '建议',
    `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态',
    `processed_at` DATETIME COMMENT '处理时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_case_id` (`case_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预评估任务表';

-- ============================================
-- 26. 案件摘要表
-- ============================================
CREATE TABLE IF NOT EXISTS `case_summary` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `case_id` BIGINT COMMENT '案件ID',
    `case_no` VARCHAR(100) COMMENT '案件编号',
    `case_name` VARCHAR(500) COMMENT '案件名称',
    `summary_type` VARCHAR(50) COMMENT '摘要类型',
    `summary_content` TEXT COMMENT '摘要内容',
    `key_points` TEXT COMMENT '关键要点',
    `legal_issues` TEXT COMMENT '法律问题',
    `case_value` DECIMAL(18,2) COMMENT '案件标的',
    `party_info` TEXT COMMENT '当事人信息',
    `timeline` TEXT COMMENT '时间线',
    `evidence_summary` TEXT COMMENT '证据摘要',
    `legal_analysis` TEXT COMMENT '法律分析',
    `risk_assessment` TEXT COMMENT '风险评估',
    `ai_confidence` DECIMAL(5,2) COMMENT 'AI置信度',
    `source_documents` TEXT COMMENT '来源文书',
    `version` INT DEFAULT 1 COMMENT '版本',
    `is_final` TINYINT(1) DEFAULT 0 COMMENT '是否最终版本',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_case_id` (`case_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案件摘要表';

-- ============================================
-- 27. 案件文档比对历史表
-- ============================================
CREATE TABLE IF NOT EXISTS `document_comparison_history` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `case_id` BIGINT COMMENT '案件ID',
    `document_id` BIGINT COMMENT '文档ID',
    `version_from` INT COMMENT '起始版本',
    `version_to` INT COMMENT '目标版本',
    `comparison_type` VARCHAR(20) COMMENT '比对类型',
    `diff_summary` TEXT COMMENT '差异摘要',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_case_id` (`case_id`),
    INDEX `idx_document_id` (`document_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档比对历史表';

-- ============================================
-- 28. AI评分配置表
-- ============================================
CREATE TABLE IF NOT EXISTS `ai_score_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `config_key` VARCHAR(100) COMMENT '配置键',
    `config_value` VARCHAR(500) COMMENT '配置值',
    `config_type` VARCHAR(50) COMMENT '配置类型',
    `description` VARCHAR(500) COMMENT '描述',
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI评分配置表';

-- ============================================
-- 29. AI评分明细表
-- ============================================
CREATE TABLE IF NOT EXISTS `ai_score_detail` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `score_record_id` BIGINT COMMENT '评查记录ID',
    `case_id` BIGINT COMMENT '案件ID',
    `dimension` VARCHAR(50) COMMENT '维度',
    `indicator_code` VARCHAR(50) COMMENT '指标编码',
    `indicator_name` VARCHAR(100) COMMENT '指标名称',
    `score` DECIMAL(10,2) COMMENT '得分',
    `max_score` DECIMAL(10,2) COMMENT '最高分',
    `weight` DECIMAL(5,2) COMMENT '权重',
    `calculation_detail` TEXT COMMENT '计算详情',
    `issues_found` TEXT COMMENT '发现问题',
    `suggestions` TEXT COMMENT '建议',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_score_record_id` (`score_record_id`),
    INDEX `idx_case_id` (`case_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI评分明细表';

-- ============================================
-- 30. 常用问题表
-- ============================================
CREATE TABLE IF NOT EXISTS `frequent_issue` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `issue_code` VARCHAR(50) COMMENT '问题编码',
    `issue_title` VARCHAR(200) COMMENT '问题标题',
    `issue_type` VARCHAR(50) COMMENT '问题类型',
    `category` VARCHAR(50) COMMENT '分类',
    `description` TEXT COMMENT '问题描述',
    `legal_basis` TEXT COMMENT '法律依据',
    `solution` TEXT COMMENT '解决方案',
    `case_examples` TEXT COMMENT '案例示例',
    `frequency` INT DEFAULT 0 COMMENT '出现频率',
    `keywords` VARCHAR(500) COMMENT '关键词',
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    `view_count` INT DEFAULT 0 COMMENT '查看次数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_issue_type` (`issue_type`),
    INDEX `idx_keywords` (`keywords`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='常用问题表';

-- ============================================
-- 初始化数据
-- ============================================

-- 插入值字典初始数据
INSERT INTO `value_dictionary` (`dict_type`, `dict_value`, `dict_label`, `sort_order`, `is_active`, `description`) VALUES
-- 案件状态
('case_status', 'PENDING', '待处理', 1, 1, '案件待处理'),
('case_status', 'IN_PROGRESS', '办理中', 2, 1, '案件办理中'),
('case_status', 'CLOSED', '已结案', 3, 1, '案件已结案'),
('case_status', 'ARCHIVED', '已归档', 4, 1, '案件已归档'),
-- 财物类型
('asset_type', 'money', '资金', 1, 1, '货币资金'),
('asset_type', 'property', '房产', 2, 1, '不动产'),
('asset_type', 'vehicle', '车辆', 3, 1, '机动车辆'),
('asset_type', 'evidence', '证据物品', 4, 1, '涉案证据物品'),
('asset_type', 'other', '其他', 5, 1, '其他财物'),
-- 财物状态
('asset_status', 'frozen', '冻结', 1, 1, '已冻结'),
('asset_status', 'seized', '扣押', 2, 1, '已扣押'),
('asset_status', 'forfeited', '没收', 3, 1, '已没收'),
('asset_status', 'returned', '已返还', 4, 1, '已返还当事人'),
('asset_status', 'destroyed', '已销毁', 5, 1, '已销毁处理'),
-- 评查等级
('score_level', 'EXCELLENT', '优秀', 1, 1, '90分以上'),
('score_level', 'GOOD', '良好', 2, 1, '80-89分'),
('score_level', 'QUALIFIED', '合格', 3, 1, '70-79分'),
('score_level', 'UNQUALIFIED', '不合格', 4, 1, '70分以下'),
-- 预警级别
('warning_level', 'LOW', '低风险', 1, 1, '低风险'),
('warning_level', 'MEDIUM', '中风险', 2, 1, '中风险'),
('warning_level', 'HIGH', '高风险', 3, 1, '高风险');

SELECT 'All tables created successfully!' AS result;
