-- =====================================================
-- 案件承办人考核系统 - 数据库表结构设计
-- =====================================================
-- 版本: v1.0
-- 创建时间: 2024-06-10
-- 说明: 用于案件承办人年度/季度能力考核
-- =====================================================

-- ----------------------------
-- 1. 考核主表 (performance_assessment)
-- 用途: 记录每次考核的基本信息
-- ----------------------------
CREATE TABLE `performance_assessment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `assessor_id` BIGINT NOT NULL COMMENT '考核人ID（部门负责人或管理员）',
  `assessor_name` VARCHAR(50) DEFAULT NULL COMMENT '考核人姓名',
  `handler_id` BIGINT NOT NULL COMMENT '被考核承办人ID',
  `handler_name` VARCHAR(50) NOT NULL COMMENT '被考核承办人姓名',
  `department_id` BIGINT DEFAULT NULL COMMENT '部门ID',
  `department_name` VARCHAR(100) DEFAULT NULL COMMENT '部门名称',
  
  -- 考核周期
  `assessment_type` VARCHAR(20) NOT NULL COMMENT '考核类型：ANNUAL-年度，QUARTERLY-季度，MONTHLY-月度',
  `year` INT NOT NULL COMMENT '考核年份',
  `quarter` INT DEFAULT NULL COMMENT '考核季度(1-4)，仅季度考核使用',
  `month` INT DEFAULT NULL COMMENT '考核月份(1-12)，仅月度考核使用',
  `start_date` DATE DEFAULT NULL COMMENT '考核开始日期',
  `end_date` DATE DEFAULT NULL COMMENT '考核结束日期',
  
  -- 考核结果
  `total_score` DECIMAL(5,2) DEFAULT NULL COMMENT '考核总分',
  `level` VARCHAR(20) DEFAULT NULL COMMENT '考核等级：EXCELLENT-优秀，GOOD-良好，QUALIFIED-合格，NEED_IMPROVEMENT-待改进',
  `ranking` INT DEFAULT NULL COMMENT '部门内排名',
  `comment` TEXT DEFAULT NULL COMMENT '考核评语',
  
  -- 统计信息
  `total_cases` INT DEFAULT 0 COMMENT '承办案件总数',
  `completed_cases` INT DEFAULT 0 COMMENT '已结案数量',
  `pending_cases` INT DEFAULT 0 COMMENT '未结案数量',
  `avg_efficiency_score` DECIMAL(5,2) DEFAULT NULL COMMENT '平均效率分',
  `avg_quality_score` DECIMAL(5,2) DEFAULT NULL COMMENT '平均质量分',
  `avg_compliance_score` DECIMAL(5,2) DEFAULT NULL COMMENT '平均合规分',
  
  -- 状态与时间
  `status` VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态：DRAFT-草稿，SUBMITTED-已提交，CONFIRMED-已确认，ARCHIVED-已归档',
  `created_by` BIGINT DEFAULT NULL COMMENT '创建人ID',
  `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  
  PRIMARY KEY (`id`),
  KEY `idx_handler_year` (`handler_id`,`year`),
  KEY `idx_assessment_period` (`assessment_type`,`year`,`quarter`,`month`),
  KEY `idx_department` (`department_id`,`year`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考核主表';

-- ----------------------------
-- 2. 考核指标表 (assessment_indicator)
-- 用途: 定义考核指标、权重、计算方式
-- ----------------------------
CREATE TABLE `assessment_indicator` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `indicator_code` VARCHAR(50) NOT NULL COMMENT '指标代码',
  `indicator_name` VARCHAR(100) NOT NULL COMMENT '指标名称',
  `indicator_type` VARCHAR(20) NOT NULL COMMENT '指标类型：QUANTITY-数量型，QUALITY-质量型，EFFICIENCY-效率型，COMPLIANCE-合规型',
  `description` TEXT DEFAULT NULL COMMENT '指标描述',
  `max_score` DECIMAL(5,2) NOT NULL COMMENT '满分分值',
  `weight` DECIMAL(5,4) DEFAULT '0.2000' COMMENT '权重（0-1之间）',
  `calculation_formula` TEXT DEFAULT NULL COMMENT '计算公式',
  `scoring_rule` JSON DEFAULT NULL COMMENT '评分规则（JSON格式）',
  `sort_order` INT DEFAULT 0 COMMENT '排序号',
  `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
  `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_indicator_code` (`indicator_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考核指标表';

-- 初始化考核指标数据
INSERT INTO `assessment_indicator` (`indicator_code`, `indicator_name`, `indicator_type`, `description`, `max_score`, `weight`, `calculation_formula`, `sort_order`) VALUES
('CASE_COUNT', '案件数量', 'QUANTITY', '统计考核周期内承办的案件总数（含在办和已结）', 20.00, 0.20, '(实际承办案件数 / 同岗位平均案件数) * 满分', 1),
('CASE_COMPLETION', '案件办结率', 'EFFICIENCY', '已结案件数占总承办案件的比例', 15.00, 0.15, '(已结案件数 / 总承办案件数) * 满分', 2),
('TIME_LIMIT_COMPLIANCE', '审限合规率', 'COMPLIANCE', '按时完成法定审限的案件比例（对比法定审限和实际结案日期）', 20.00, 0.20, '(按时结案数 / 总结案数) * 满分', 3),
('DOCUMENT_QUALITY', '文书质量', 'QUALITY', '法律文书编写的规范性和准确性', 15.00, 0.15, '根据文书评审得分计算', 4),
('PROCESS_COMPLIANCE', '流程合规性', 'COMPLIANCE', '案件流程节点完整性和规范性（是否遗漏关键节点）', 15.00, 0.15, '(完整流程数 / 总案件数) * 满分', 5),
('ARCHIVE_TIMELINESS', '归档及时性', 'EFFICIENCY', '案件结案后是否按时归档（结案后1个月内）', 10.00, 0.10, '(按时归档数 / 应归档数) * 满分', 6),
('COMPREHENSIVE_SCORE', '综合评分', 'QUANTITY', '综合各维度计算的最终得分', 5.00, 0.05, '加权平均分', 7);

-- ----------------------------
-- 3. 考核明细表 (assessment_detail)
-- 用途: 记录每个案件在每个考核指标上的得分情况
-- ----------------------------
CREATE TABLE `assessment_detail` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `assessment_id` BIGINT NOT NULL COMMENT '关联的考核主表ID',
  `case_id` BIGINT NOT NULL COMMENT '案件ID',
  `case_no` VARCHAR(50) DEFAULT NULL COMMENT '案件编号',
  `case_name` VARCHAR(200) DEFAULT NULL COMMENT '案件名称',
  `case_type` VARCHAR(50) DEFAULT NULL COMMENT '案件类型（民事、刑事、行政）',
  
  -- 指标得分
  `case_count_score` DECIMAL(5,2) DEFAULT 0 COMMENT '案件数量得分',
  `completion_score` DECIMAL(5,2) DEFAULT 0 COMMENT '办结率得分',
  `time_limit_score` DECIMAL(5,2) DEFAULT 0 COMMENT '审限合规得分',
  `document_score` DECIMAL(5,2) DEFAULT 0 COMMENT '文书质量得分',
  `process_score` DECIMAL(5,2) DEFAULT 0 COMMENT '流程合规得分',
  `archive_score` DECIMAL(5,2) DEFAULT 0 COMMENT '归档及时性得分',
  
  -- 案件统计信息
  `case_start_date` DATE DEFAULT NULL COMMENT '案件开始日期（立案日期）',
  `case_end_date` DATE DEFAULT NULL COMMENT '案件结束日期（结案日期）',
  `statutory_deadline_days` INT DEFAULT NULL COMMENT '法定审限（天）',
  `actual_deadline_days` INT DEFAULT NULL COMMENT '实际用时（天）',
  `is_overdue` TINYINT(1) DEFAULT 0 COMMENT '是否超期：0-否，1-是',
  `is_archived` TINYINT(1) DEFAULT 0 COMMENT '是否已归档：0-否，1-是',
  `archive_days` INT DEFAULT NULL COMMENT '归档用时（结案后天数）',
  `is_archive_overdue` TINYINT(1) DEFAULT 0 COMMENT '归档是否超期：0-否，1-是',
  
  -- 流程节点信息
  `missing_nodes` TEXT DEFAULT NULL COMMENT '缺失的流程节点（JSON数组）',
  `missing_nodes_count` INT DEFAULT 0 COMMENT '缺失节点数量',
  `all_nodes_complete` TINYINT(1) DEFAULT 0 COMMENT '流程是否完整：0-否，1-是',
  
  -- 文书信息
  `document_count` INT DEFAULT 0 COMMENT '关联文书数量',
  `document_quality_score` DECIMAL(5,2) DEFAULT NULL COMMENT '文书质量评分',
  
  -- 备注
  `remark` TEXT DEFAULT NULL COMMENT '备注说明',
  
  -- 创建时间
  `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  
  PRIMARY KEY (`id`),
  KEY `idx_assessment` (`assessment_id`),
  KEY `idx_case` (`case_id`),
  KEY `idx_handler` (`assessment_id`,`case_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考核明细表';

-- ----------------------------
-- 4. 案件时效表 (case_time_limit)
-- 用途: 记录案件各流程节点的实际完成时间，用于合规性考核
-- ----------------------------
CREATE TABLE `case_time_limit` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `case_id` BIGINT NOT NULL COMMENT '案件ID',
  `case_no` VARCHAR(50) DEFAULT NULL COMMENT '案件编号',
  
  -- 关键时间节点
  `filing_date` DATE DEFAULT NULL COMMENT '立案日期',
  `acceptance_notice_date` DATE DEFAULT NULL COMMENT '受理通知书送达日期',
  `defense_period_end` DATE DEFAULT NULL COMMENT '答辩期截止日期',
  `evidence_deadline` DATE DEFAULT NULL COMMENT '举证期限截止日期',
  `pretrial_meeting_date` DATE DEFAULT NULL COMMENT '庭前会议日期',
  `hearing_date` DATE DEFAULT NULL COMMENT '开庭日期',
  `judgment_date` DATE DEFAULT NULL COMMENT '判决日期',
  `judgment_delivery_date` DATE DEFAULT NULL COMMENT '判决书送达日期',
  `appeal_period_end` DATE DEFAULT NULL COMMENT '上诉期截止日期',
  `case_closure_date` DATE DEFAULT NULL COMMENT '结案日期',
  `archive_date` DATE DEFAULT NULL COMMENT '归档日期',
  
  -- 法定期限
  `statutory_defense_days` INT DEFAULT 15 COMMENT '法定答辩期（天）',
  `statutory_evidence_days` INT DEFAULT 15 COMMENT '法定举证期（天）',
  `statutory_hearing_notice_days` INT DEFAULT 3 COMMENT '开庭提前通知期（天）',
  `statutory_judgment_delivery_days` INT DEFAULT 10 COMMENT '判决书送达期限（天）',
  `statutory_appeal_days` INT DEFAULT 15 COMMENT '上诉期（判决，天）',
  `statutory_archive_days` INT DEFAULT 30 COMMENT '归档期限（结案后天数）',
  
  -- 实际用时
  `actual_defense_days` INT DEFAULT NULL COMMENT '实际答辩期（天）',
  `actual_evidence_days` INT DEFAULT NULL COMMENT '实际举证期（天）',
  `actual_hearing_notice_days` INT DEFAULT NULL COMMENT '实际开庭通知期（天）',
  `actual_judgment_delivery_days` INT DEFAULT NULL COMMENT '实际判决送达天数',
  `actual_archive_days` INT DEFAULT NULL COMMENT '实际归档天数',
  
  -- 合规性
  `is_defense_overdue` TINYINT(1) DEFAULT 0 COMMENT '答辩是否超期',
  `is_evidence_overdue` TINYINT(1) DEFAULT 0 COMMENT '举证是否超期',
  `is_hearing_notice_overdue` TINYINT(1) DEFAULT 0 COMMENT '开庭通知是否超期',
  `is_judgment_delivery_overdue` TINYINT(1) DEFAULT 0 COMMENT '判决送达是否超期',
  `is_archive_overdue` TINYINT(1) DEFAULT 0 COMMENT '归档是否超期',
  
  -- 合规得分
  `compliance_score` DECIMAL(5,2) DEFAULT NULL COMMENT '时效合规得分',
  
  `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_case_id` (`case_id`),
  KEY `idx_case_no` (`case_no`),
  KEY `idx_dates` (`filing_date`,`case_closure_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案件时效表';

-- ----------------------------
-- 5. 考核结果汇总表 (assessment_summary)
-- 用途: 存储承办人历史考核汇总，支持快速查询
-- ----------------------------
CREATE TABLE `assessment_summary` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `handler_id` BIGINT NOT NULL COMMENT '承办人ID',
  `handler_name` VARCHAR(50) NOT NULL COMMENT '承办人姓名',
  `department_id` BIGINT DEFAULT NULL COMMENT '部门ID',
  `department_name` VARCHAR(100) DEFAULT NULL COMMENT '部门名称',
  
  -- 考核周期
  `assessment_type` VARCHAR(20) NOT NULL COMMENT '考核类型',
  `year` INT NOT NULL COMMENT '年份',
  `quarter` INT DEFAULT NULL COMMENT '季度',
  `month` INT DEFAULT NULL COMMENT '月份',
  
  -- 汇总数据
  `total_assessments` INT DEFAULT 0 COMMENT '考核次数',
  `avg_total_score` DECIMAL(5,2) DEFAULT NULL COMMENT '平均总分',
  `best_score` DECIMAL(5,2) DEFAULT NULL COMMENT '最高分',
  `worst_score` DECIMAL(5,2) DEFAULT NULL COMMENT '最低分',
  `avg_case_count` DECIMAL(5,2) DEFAULT NULL COMMENT '平均承办案件数',
  `avg_completion_rate` DECIMAL(5,2) DEFAULT NULL COMMENT '平均办结率',
  `avg_compliance_rate` DECIMAL(5,2) DEFAULT NULL COMMENT '平均合规率',
  
  -- 等级分布
  `excellent_count` INT DEFAULT 0 COMMENT '优秀次数',
  `good_count` INT DEFAULT 0 COMMENT '良好次数',
  `qualified_count` INT DEFAULT 0 COMMENT '合格次数',
  `need_improvement_count` INT DEFAULT 0 COMMENT '待改进次数',
  
  -- 趋势分析
  `score_trend` JSON DEFAULT NULL COMMENT '得分趋势（各月/季度得分数组）',
  `case_count_trend` JSON DEFAULT NULL COMMENT '案件数量趋势',
  
  `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_handler_period` (`handler_id`,`assessment_type`,`year`,`quarter`,`month`),
  KEY `idx_department` (`department_id`,`year`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考核结果汇总表';

-- =====================================================
-- 索引说明
-- =====================================================
-- 1. performance_assessment表：
--    - idx_handler_year: 快速查询某人某年的考核记录
--    - idx_assessment_period: 按考核周期快速检索
--    - idx_department: 部门考核统计
-- 
-- 2. assessment_detail表：
--    - idx_assessment: 查询某次考核的所有案件明细
--    - idx_case: 查询某案件的所有考核记录
-- 
-- 3. case_time_limit表：
--    - idx_case_id: 案件时效查询
--    - idx_dates: 按时间段统计
-- 
-- 4. assessment_summary表：
--    - uk_handler_period: 唯一约束，防止重复记录
--    - idx_department: 部门统计

-- =====================================================
-- 数据示例（供测试用）
-- =====================================================
-- 示例考核主表数据
INSERT INTO `performance_assessment` 
(`assessor_id`, `assessor_name`, `handler_id`, `handler_name`, `department_name`, 
 `assessment_type`, `year`, `quarter`, `start_date`, `end_date`,
 `total_score`, `level`, `total_cases`, `completed_cases`, `pending_cases`,
 `avg_efficiency_score`, `avg_quality_score`, `avg_compliance_score`, `status`)
VALUES 
(1, '张主任', 101, '李法官', '民事审判庭',
 'QUARTERLY', 2024, 1, '2024-01-01', '2024-03-31',
 92.50, 'EXCELLENT', 45, 40, 5,
 90.00, 95.00, 93.00, 'CONFIRMED'),
(1, '张主任', 102, '王法官', '刑事审判庭',
 'QUARTERLY', 2024, 1, '2024-01-01', '2024-03-31',
 88.00, 'GOOD', 38, 35, 3,
 85.00, 90.00, 89.00, 'CONFIRMED');

-- 示例考核明细数据
INSERT INTO `assessment_detail`
(`assessment_id`, `case_id`, `case_no`, `case_name`, `case_type`,
 `case_count_score`, `completion_score`, `time_limit_score`,
 `document_score`, `process_score`, `archive_score`,
 `case_start_date`, `case_end_date`, `is_overdue`, `is_archived`,
 `all_nodes_complete`, `document_count`)
VALUES
(1, 1001, '2024民初001号', '张三诉李四合同纠纷', '民事',
 20.00, 14.00, 18.50, 14.50, 14.00, 9.00,
 '2024-01-15', '2024-03-10', 0, 1, 1, 5),
(1, 1002, '2024民初002号', '王五诉赵六侵权纠纷', '民事',
 20.00, 13.50, 17.00, 13.00, 13.50, 8.50,
 '2024-02-01', NULL, 0, 0, 0, 3);
