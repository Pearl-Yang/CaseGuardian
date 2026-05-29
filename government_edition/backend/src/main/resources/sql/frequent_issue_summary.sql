-- 多发问题汇总表
-- 用于统计和展示高频出现的问题，方便办案人员查阅借鉴

CREATE TABLE IF NOT EXISTS `frequent_issue_summary` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `issue_code` varchar(100) DEFAULT NULL COMMENT '问题编码（来自质量规则）',
  `issue_description` varchar(500) DEFAULT NULL COMMENT '问题描述',
  `issue_category` varchar(100) DEFAULT NULL COMMENT '问题类别（程序违规、文书不规范、证据问题等）',
  `issue_level` varchar(20) DEFAULT NULL COMMENT '问题等级（critical/major/minor/info）',
  `occurrence_count` int DEFAULT 0 COMMENT '发生次数',
  `case_count` int DEFAULT 0 COMMENT '涉及案件数',
  `dept_id` bigint DEFAULT NULL COMMENT '涉及部门ID',
  `dept_name` varchar(100) DEFAULT NULL COMMENT '涉及部门名称',
  `case_type` varchar(50) DEFAULT NULL COMMENT '案件类型',
  `legal_basis` text COMMENT '法律依据',
  `suggestion` text COMMENT '整改建议',
  `typical_case_id` bigint DEFAULT NULL COMMENT '典型案例ID',
  `typical_case_name` varchar(200) DEFAULT NULL COMMENT '典型案例名称',
  `typical_case_score` decimal(5,2) DEFAULT NULL COMMENT '典型案例评分',
  `last_occurrence_time` datetime DEFAULT NULL COMMENT '最近发生时间',
  `first_occurrence_time` datetime DEFAULT NULL COMMENT '首次发生时间',
  `period_start` datetime DEFAULT NULL COMMENT '统计周期开始时间',
  `period_end` datetime DEFAULT NULL COMMENT '统计周期结束时间',
  `percentage` decimal(5,2) DEFAULT NULL COMMENT '占比（百分比）',
  `sort_weight` decimal(10,4) DEFAULT NULL COMMENT '排序权重',
  `status` varchar(20) DEFAULT 'ACTIVE' COMMENT '状态（ACTIVE/ARCHIVED）',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_issue_code` (`issue_code`),
  KEY `idx_issue_level` (`issue_level`),
  KEY `idx_dept_id` (`dept_id`),
  KEY `idx_case_type` (`case_type`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='多发问题汇总表';

-- 视图：用于快速查询质量问题汇总
-- 注意：如果已有 quality_issue 表，可以直接使用
/*
CREATE OR REPLACE VIEW v_quality_issue_summary AS
SELECT 
  qi.issue_code,
  qi.issue_description,
  qi.issue_category,
  qi.issue_level,
  COUNT(*) as occurrence_count,
  COUNT(DISTINCT qi.case_id) as case_count,
  qr.legal_basis,
  qr.suggestion,
  MAX(qi.create_time) as last_occurrence_time,
  MIN(qi.create_time) as first_occurrence_time
FROM quality_issue qi
LEFT JOIN quality_rule qr ON qi.rule_id = qr.id
WHERE qi.deleted = 0
GROUP BY qi.issue_code, qi.issue_description, qi.issue_category, qi.issue_level, qr.legal_basis, qr.suggestion
HAVING COUNT(*) >= 2
ORDER BY occurrence_count DESC;
*/

-- 示例数据（可选）
-- INSERT INTO `frequent_issue_summary` (...) VALUES (...);
