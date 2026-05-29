-- V5: 涉案财物期限预警功能
-- 创建涉案财物期限预警表

-- =============================================
-- 表1: asset_deadline_warning (涉案财物期限预警表)
-- =============================================
CREATE TABLE IF NOT EXISTS `asset_deadline_warning` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `asset_id` BIGINT COMMENT '关联涉案财物ID',
    `case_id` BIGINT COMMENT '关联案件ID',
    `case_no` VARCHAR(50) COMMENT '案件编号',
    `case_name` VARCHAR(200) COMMENT '案件名称',
    `asset_name` VARCHAR(200) COMMENT '财物名称',
    `asset_type` VARCHAR(50) COMMENT '财物类型：money-资金, property-房产, vehicle-车辆, evidence-证据, other-其他',
    
    -- 流程阶段信息
    `current_stage` VARCHAR(50) COMMENT '当前流程阶段：SEIZURE-查封, DETAIN-扣押, FREEZE-冻结, FORFEIT-没收, RETURN-返还, DESTROY-销毁',
    `stage_start_date` DATE COMMENT '阶段开始日期',
    `stage_deadline_date` DATE COMMENT '阶段截止日期',
    `legal_deadline_days` INT COMMENT '法定时限天数',
    `custom_remind_days` INT DEFAULT 3 COMMENT '承办人自定义提前提醒天数',
    
    -- 下一步操作信息
    `next_stage` VARCHAR(50) COMMENT '下一步流程阶段',
    `next_operation` VARCHAR(500) COMMENT '下一步操作描述',
    `legal_basis` VARCHAR(500) COMMENT '法律依据',
    
    -- 预警信息
    `warning_type` VARCHAR(50) COMMENT '预警类型：DEADLINE_REMINDER-期限提醒, PROCEDURE_NEXT-下一步操作提示, LEGAL_REQUIREMENT-法律要求, CUSTODY_EXPIRE-保管期限届满, THIRD_PARTY_RIGHTS-第三方权益保护',
    `warning_description` VARCHAR(500) COMMENT '预警描述',
    `warning_level` VARCHAR(20) COMMENT '预警级别：LOW-低风险, MEDIUM-中风险, HIGH-高风险',
    `warning_status` VARCHAR(20) DEFAULT 'NORMAL' COMMENT '预警状态：NORMAL-正常, WARNING-预警中, URGENT-紧急, OVERDUE-已超期',
    
    -- 处理信息
    `handle_status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '处理状态：PENDING-待处理, PROCESSING-处理中, COMPLETED-已处理, DISMISSED-已忽略',
    `handle_time` DATETIME COMMENT '处理时间',
    `handler_id` BIGINT COMMENT '处理人ID',
    `handle_remark` VARCHAR(500) COMMENT '处理备注',
    
    -- 提醒时间
    `first_remind_time` DATETIME COMMENT '首次提醒时间',
    `second_remind_time` DATETIME COMMENT '二次提醒时间',
    `remaining_days` INT COMMENT '剩余天数',
    
    -- 预警详情
    `warning_time` DATETIME COMMENT '预警生成时间',
    `warning_reason` VARCHAR(500) COMMENT '预警原因',
    `suggestion` VARCHAR(500) COMMENT '处理建议',
    `confidence` INT DEFAULT 80 COMMENT 'AI置信度(0-100)',
    
    -- 审计字段
    `create_user_id` BIGINT COMMENT '创建人ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标记：0-未删除, 1-已删除',
    
    -- 索引
    INDEX `idx_asset_id` (`asset_id`),
    INDEX `idx_case_id` (`case_id`),
    INDEX `idx_warning_level` (`warning_level`),
    INDEX `idx_handle_status` (`handle_status`),
    INDEX `idx_current_stage` (`current_stage`),
    INDEX `idx_stage_deadline_date` (`stage_deadline_date`),
    INDEX `idx_create_user_id` (`create_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='涉案财物期限预警表';

-- =============================================
-- 表2: 为case_asset表添加期限相关字段
-- =============================================
-- 注意：此SQL用于在已有case_asset表的情况下添加新字段
-- 如果是新项目，可以直接使用完整的建表语句

-- 添加冻结解冻相关字段
ALTER TABLE `case_asset` 
    ADD COLUMN IF NOT EXISTS `freeze_date` DATETIME COMMENT '冻结日期（冻结操作专用）' AFTER `seizure_date`,
    ADD COLUMN IF NOT EXISTS `unfreeze_date` DATETIME COMMENT '解冻日期' AFTER `freeze_date`;

-- 添加流程阶段相关字段
ALTER TABLE `case_asset`
    ADD COLUMN IF NOT EXISTS `current_stage` VARCHAR(50) COMMENT '流程阶段：SEIZURE-查封, DETAIN-扣押, FREEZE-冻结, FORFEIT-没收, RETURN-返还, DESTROY-销毁' AFTER `unfreeze_date`,
    ADD COLUMN IF NOT EXISTS `stage_start_date` DATE COMMENT '阶段开始日期' AFTER `current_stage`,
    ADD COLUMN IF NOT EXISTS `stage_deadline_date` DATE COMMENT '阶段截止日期' AFTER `stage_start_date`,
    ADD COLUMN IF NOT EXISTS `legal_deadline_days` INT COMMENT '法定时限天数' AFTER `stage_deadline_date`,
    ADD COLUMN IF NOT EXISTS `custom_remind_days` INT DEFAULT 3 COMMENT '承办人自定义提前提醒天数' AFTER `legal_deadline_days`,
    ADD COLUMN IF NOT EXISTS `next_stage` VARCHAR(50) COMMENT '下一步流程阶段' AFTER `custom_remind_days`,
    ADD COLUMN IF NOT EXISTS `next_operation` VARCHAR(500) COMMENT '下一步操作描述' AFTER `next_stage`,
    ADD COLUMN IF NOT EXISTS `has_warning` TINYINT(1) DEFAULT 0 COMMENT '是否已生成预警' AFTER `next_operation`,
    ADD COLUMN IF NOT EXISTS `warning_id` BIGINT COMMENT '预警ID（关联预警表）' AFTER `has_warning`,
    ADD COLUMN IF NOT EXISTS `case_no` VARCHAR(50) COMMENT '案件编号（冗余字段，方便查询）' AFTER `update_time`;

-- =============================================
-- 初始化数据：阶段法定时限配置（可存储在配置表或代码中）
-- =============================================
-- 查封阶段：30天
-- 扣押阶段：30天  
-- 冻结阶段：365天（冻结期限最长1年）
-- 没收阶段：60天
-- 返还阶段：30天
-- 销毁阶段：30天

-- =============================================
-- 初始测试数据（可选，用于测试）
-- =============================================
/*
INSERT INTO `asset_deadline_warning` 
(`asset_id`, `case_id`, `case_no`, `case_name`, `asset_name`, `asset_type`,
 `current_stage`, `stage_start_date`, `stage_deadline_date`, `legal_deadline_days`,
 `warning_type`, `warning_description`, `warning_level`, `warning_status`, 
 `handle_status`, `warning_reason`, `suggestion`, `confidence`, `create_time`)
VALUES 
(1, 100, '〔2026〕J15号', '张三涉嫌盗窃案', '涉案资金', 'money',
 'FREEZE', '2026-03-01', '2026-04-24', 365,
 'DEADLINE_REMINDER', '涉案资金冻结期限剩余7天，请及时处理', 'MEDIUM', 'WARNING',
 'PENDING', '冻结期限即将届满', '请根据案件判决结果，及时办理续冻或解冻手续', 88, NOW()),

(2, 100, '〔2026〕J15号', '张三涉嫌盗窃案', '作案车辆', 'vehicle',
 'DETAIN', '2026-03-15', '2026-04-14', 30,
 'DEADLINE_REMINDER', '扣押车辆期限已超期3天，请立即处理', 'HIGH', 'OVERDUE',
 'PENDING', '涉案财物已超期未处理', '该财物已超期，请立即查阅《刑事诉讼法》相关规定，尽快完成法定处理程序', 95, NOW());
*/
