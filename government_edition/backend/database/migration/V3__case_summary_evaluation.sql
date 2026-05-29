-- 案件AI智能总结评价表
-- 用于存储案件结案时的AI分析结果和评价

CREATE TABLE IF NOT EXISTS `case_summary` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '总结ID',
    `case_id` BIGINT NOT NULL COMMENT '关联案件ID',
    `case_no` VARCHAR(50) COMMENT '案件编号',
    `case_name` VARCHAR(200) COMMENT '案件名称',
    `case_type` VARCHAR(50) COMMENT '案件类型：刑事/民事/行政',
    
    -- AI综合评价
    `overall_score` INT DEFAULT 0 COMMENT '综合评分 (0-100)',
    `evaluation_level` VARCHAR(20) COMMENT '评价等级：优秀/良好/合格/需改进',
    `ai_summary` TEXT COMMENT 'AI综合评价摘要',
    
    -- 办案质量分析
    `procedure_score` INT DEFAULT 0 COMMENT '程序合规评分',
    `fact_score` INT DEFAULT 0 COMMENT '事实认定评分',
    `law_score` INT DEFAULT 0 COMMENT '法律适用评分',
    `document_score` INT DEFAULT 0 COMMENT '文书质量评分',
    `efficiency_days` INT DEFAULT 0 COMMENT '办理天数',
    
    -- 案件特征分析
    `complexity` VARCHAR(20) COMMENT '案件复杂度：简单/一般/复杂/疑难',
    `dispute_focus` TEXT COMMENT '争议焦点 (JSON数组)',
    `key_evidence` TEXT COMMENT '关键证据清单 (JSON数组)',
    `applicable_laws` TEXT COMMENT '适用法条清单 (JSON数组)',
    
    -- 风险与亮点
    `risk_points` TEXT COMMENT '识别风险点 (JSON数组)',
    `highlights` TEXT COMMENT '办案亮点 (JSON数组)',
    `improvement_suggestions` TEXT COMMENT '改进建议 (JSON数组)',
    
    -- 对比分析与统计
    `comparison_with_peers` TEXT COMMENT '与同类案件对比 (JSON)',
    `time_statistics` TEXT COMMENT '案件耗时统计 (JSON)',
    
    -- 元数据
    `ai_model_version` VARCHAR(20) DEFAULT 'v2.0' COMMENT 'AI模型版本',
    `generated_time` DATETIME COMMENT '生成时间',
    `status` VARCHAR(20) DEFAULT 'pending' COMMENT '生成状态：pending/processing/completed/failed',
    `handler_id` BIGINT COMMENT '处理人ID',
    `handler_name` VARCHAR(100) COMMENT '处理人姓名',
    
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    
    INDEX `idx_case_id` (`case_id`),
    INDEX `idx_case_no` (`case_no`),
    INDEX `idx_case_type` (`case_type`),
    INDEX `idx_overall_score` (`overall_score`),
    INDEX `idx_evaluation_level` (`evaluation_level`),
    INDEX `idx_handler_id` (`handler_id`),
    INDEX `idx_generated_time` (`generated_time`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案件AI智能总结评价表';

-- 表结构说明：
-- 1. case_summary: 存储每个案件的AI智能评价结果
-- 2. 评价包含综合评分、分项评分、案件特征、风险亮点、改进建议等维度
-- 3. 支持与同类案件对比分析
-- 4. 保存完整的AI分析过程和结果，便于追溯和复审

-- 示例查询：获取案件综合评价
-- SELECT case_no, case_name, overall_score, evaluation_level, ai_summary
-- FROM case_summary
-- WHERE case_id = ? AND status = 'completed'
-- ORDER BY generated_time DESC LIMIT 1;

-- 示例查询：获取质量排行榜（近一个月）
-- SELECT cs.*, u.real_name as handler_name
-- FROM case_summary cs
-- LEFT JOIN sys_user u ON cs.handler_id = u.id
-- WHERE cs.generated_time >= DATE_SUB(NOW(), INTERVAL 1 MONTH)
--   AND cs.status = 'completed'
-- ORDER BY cs.overall_score DESC
-- LIMIT 10;

-- 示例查询：获取某类案件平均评分
-- SELECT case_type, AVG(overall_score) as avg_score, COUNT(*) as case_count
-- FROM case_summary
-- WHERE status = 'completed' AND deleted = 0
-- GROUP BY case_type;
