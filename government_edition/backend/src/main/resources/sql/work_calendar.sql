-- =============================================
-- 工作日历提醒表
-- 支持承办人自主设定在截止日期前若干自然日触发提醒
-- 满足个性化需求，提升案件办理规范化水平
-- =============================================

-- 创建工作日历提醒表
CREATE TABLE IF NOT EXISTS `work_calendar_reminder` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `title` VARCHAR(100) NOT NULL COMMENT '提醒标题',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '提醒描述/备注',
    `reminder_type` VARCHAR(32) NOT NULL DEFAULT 'other' COMMENT '提醒类型: meeting-工作会议, document-文书提交, meeting_client-客户沟通, case_follow-案件跟进, other-其他',
    `event_date` DATE NOT NULL COMMENT '事件日期',
    `event_time` VARCHAR(10) DEFAULT NULL COMMENT '事件时间，格式HH:mm',
    `case_id` BIGINT DEFAULT NULL COMMENT '关联案件ID',
    `case_no` VARCHAR(50) DEFAULT NULL COMMENT '案件编号',
    `case_name` VARCHAR(200) DEFAULT NULL COMMENT '案件名称',
    `reminder_enabled` TINYINT(1) DEFAULT TRUE COMMENT '是否启用提醒',
    `reminder_before_minutes` INT DEFAULT 30 COMMENT '提前提醒分钟数',
    `reminder_ahead_days` INT DEFAULT 0 COMMENT '提前多少个自然日提醒',
    `status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE-活跃, COMPLETED-已完成, CANCELLED-已取消',
    `user_id` BIGINT DEFAULT NULL COMMENT '所属用户ID（提醒将显示在此用户的日历上）',
    `user_name` VARCHAR(100) DEFAULT NULL COMMENT '所属用户名称',
    `creator_id` BIGINT DEFAULT NULL COMMENT '创建人ID',
    `creator_name` VARCHAR(100) DEFAULT NULL COMMENT '创建人名称',
    `is_reminded` TINYINT(1) DEFAULT FALSE COMMENT '是否已发送提醒',
    `reminded_time` DATETIME DEFAULT NULL COMMENT '提醒发送时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除: 0-未删除, 1-已删除',
    
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_case_id` (`case_id`),
    INDEX `idx_event_date` (`event_date`),
    INDEX `idx_status` (`status`),
    INDEX `idx_reminder_enabled` (`reminder_enabled`, `is_reminded`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工作日历提醒表';

-- =============================================
-- 案件文书提交期限表
-- 用于记录案件文书提交的法定/约定期限
-- =============================================

CREATE TABLE IF NOT EXISTS `case_document_deadline` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `case_id` BIGINT NOT NULL COMMENT '案件ID',
    `case_no` VARCHAR(50) DEFAULT NULL COMMENT '案件编号',
    `case_name` VARCHAR(200) DEFAULT NULL COMMENT '案件名称',
    `document_type` VARCHAR(50) NOT NULL COMMENT '文书类型: prosecution-起诉书, evidence-证据目录, defense-答辩状, appeal-上诉状, etc.',
    `document_name` VARCHAR(200) NOT NULL COMMENT '文书名称',
    `legal_deadline_days` INT DEFAULT NULL COMMENT '法定期限天数（从某节点开始计算）',
    `legal_deadline_start` VARCHAR(50) DEFAULT NULL COMMENT '法定期限起始节点: filing-立案, notice-受理通知, etc.',
    `deadline_date` DATE NOT NULL COMMENT '截止日期',
    `remind_ahead_days` INT DEFAULT 3 COMMENT '提前提醒天数',
    `first_remind_sent` TINYINT(1) DEFAULT FALSE COMMENT '首次提醒是否已发送',
    `first_remind_time` DATETIME DEFAULT NULL COMMENT '首次提醒发送时间',
    `second_remind_sent` TINYINT(1) DEFAULT FALSE COMMENT '二次提醒是否已发送',
    `second_remind_time` DATETIME DEFAULT NULL COMMENT '二次提醒发送时间',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING-待提交, COMPLETED-已完成, OVERDUE-已超期',
    `submit_time` DATETIME DEFAULT NULL COMMENT '实际提交时间',
    `handler_id` BIGINT DEFAULT NULL COMMENT '承办人ID',
    `handler_name` VARCHAR(100) DEFAULT NULL COMMENT '承办人名称',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除: 0-未删除, 1-已删除',
    
    INDEX `idx_case_id` (`case_id`),
    INDEX `idx_deadline_date` (`deadline_date`),
    INDEX `idx_status` (`status`),
    INDEX `idx_handler_id` (`handler_id`),
    INDEX `idx_document_type` (`document_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='案件文书提交期限表';

-- =============================================
-- 插入示例数据
-- =============================================

-- 插入示例提醒数据
INSERT INTO `work_calendar_reminder` (`title`, `description`, `reminder_type`, `event_date`, `event_time`, `case_id`, `case_name`, `reminder_enabled`, `reminder_before_minutes`, `reminder_ahead_days`, `status`, `user_id`, `user_name`, `creator_id`, `creator_name`, `create_time`) VALUES
('部门周会', '讨论本周案件进展', 'meeting', DATE_ADD(CURDATE(), INTERVAL 1 DAY), '10:00', NULL, NULL, TRUE, 30, 0, 'ACTIVE', 1, '张三', 1, '张三', NOW()),
('客户电话会议', '与当事人沟通案件细节', 'meeting_client', DATE_ADD(CURDATE(), INTERVAL 3 DAY), '14:00', 1, '张三盗窃案', TRUE, 15, 0, 'ACTIVE', 1, '张三', 1, '张三', NOW()),
('案件归档检查', '检查张三案归档情况', 'case_follow', DATE_ADD(CURDATE(), INTERVAL 7 DAY), '16:00', 1, '张三盗窃案', TRUE, 60, 0, 'ACTIVE', 1, '张三', 1, '张三', NOW());

-- 插入示例文书期限数据
INSERT INTO `case_document_deadline` (`case_id`, `case_no`, `case_name`, `document_type`, `document_name`, `deadline_date`, `remind_ahead_days`, `status`, `handler_id`, `handler_name`, `create_time`) VALUES
(1, '〔2026〕J15号', '张三盗窃案', 'prosecution', '起诉书', DATE_ADD(CURDATE(), INTERVAL 2 DAY), 3, 'PENDING', 1, '张三', NOW()),
(2, '〔2026〕J14号', '李四故意伤害案', 'evidence', '证据目录', DATE_ADD(CURDATE(), INTERVAL 5 DAY), 3, 'PENDING', 1, '张三', NOW()),
(3, '〔2026〕J13号', '王五诈骗案', 'defense', '答辩状', DATE_ADD(CURDATE(), INTERVAL 10 DAY), 3, 'PENDING', 1, '张三', NOW()),
(4, '〔2026〕J12号', '赵六合同纠纷案', 'execution', '执行申请', DATE_SUB(CURDATE(), INTERVAL 1 DAY), 3, 'OVERDUE', 1, '张三', NOW()),
(5, '〔2026〕J11号', '周七行政处罚案', 'review', '文书审核', DATE_ADD(CURDATE(), INTERVAL 15 DAY), 3, 'PENDING', 1, '张三', NOW());

-- =============================================
-- 创建定时任务存储过程（用于自动发送提醒）
-- 需要创建事件调度器来执行
-- =============================================

DELIMITER //

-- 自动发送即将到期的提醒
CREATE PROCEDURE IF NOT EXISTS `sp_send_calendar_reminders`()
BEGIN
    DECLARE done INT DEFAULT FALSE;
    DECLARE v_id BIGINT;
    DECLARE v_reminder_enabled BOOLEAN;
    DECLARE v_is_reminded BOOLEAN;
    DECLARE v_reminder_ahead_days INT;
    DECLARE v_event_date DATE;
    DECLARE v_title VARCHAR(100);
    DECLARE v_user_id BIGINT;
    DECLARE v_user_name VARCHAR(100);
    
    DECLARE cur CURSOR FOR 
        SELECT id, reminder_enabled, is_reminded, reminder_ahead_days, event_date, title, user_id, user_name
        FROM work_calendar_reminder
        WHERE status = 'ACTIVE' 
          AND reminder_enabled = TRUE
          AND is_reminded = FALSE
          AND deleted = 0;
    
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;
    
    OPEN cur;
    
    read_loop: LOOP
        FETCH cur INTO v_id, v_reminder_enabled, v_is_reminded, v_reminder_ahead_days, v_event_date, v_title, v_user_id, v_user_name;
        IF done THEN
            LEAVE read_loop;
        END IF;
        
        -- 判断是否应该发送提醒
        IF v_reminder_enabled AND NOT v_is_reminded THEN
            IF v_event_date <= DATE_ADD(CURDATE(), INTERVAL v_reminder_ahead_days DAY) THEN
                -- 标记为已发送（实际发送逻辑需要结合消息推送系统）
                UPDATE work_calendar_reminder 
                SET is_reminded = TRUE, reminded_time = NOW(), update_time = NOW()
                WHERE id = v_id;
                
                -- 这里可以添加消息推送逻辑
                -- INSERT INTO message_push (...) VALUES (...);
            END IF;
        END IF;
    END LOOP;
    
    CLOSE cur;
END //

DELIMITER ;

-- 创建事件调度器（每小时执行一次）
-- 需要确保 MySQL 的 event_scheduler 参数已开启
-- SET GLOBAL event_scheduler = ON;

CREATE EVENT IF NOT EXISTS `evt_send_calendar_reminders`
ON SCHEDULE EVERY 1 HOUR
DO CALL sp_send_calendar_reminders();

-- =============================================
-- 查询示例
-- =============================================

-- 查询某用户的所有活跃提醒
-- SELECT * FROM work_calendar_reminder 
-- WHERE user_id = 1 AND status = 'ACTIVE' AND deleted = 0
-- ORDER BY event_date ASC, event_time ASC;

-- 查询即将到期的提醒（未来3天内）
-- SELECT * FROM work_calendar_reminder 
-- WHERE status = 'ACTIVE' 
--   AND reminder_enabled = TRUE
--   AND event_date <= DATE_ADD(CURDATE(), INTERVAL 3 DAY)
--   AND deleted = 0
-- ORDER BY event_date ASC;

-- 查询案件的文书提交期限
-- SELECT * FROM case_document_deadline 
-- WHERE case_id = 1 AND deleted = 0
-- ORDER BY deadline_date ASC;

-- 查询超期的文书提交期限
-- SELECT * FROM case_document_deadline 
-- WHERE status = 'OVERDUE' AND deleted = 0
-- ORDER BY deadline_date ASC;
