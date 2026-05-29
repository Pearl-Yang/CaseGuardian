-- =============================================
-- AI评分记录表 - 存储三个维度的AI评分
-- 日期：2026-04-24
-- 描述：存储案件AI评分的三个维度（实体、程序、文书）及其计算过程
-- =============================================

USE legal_gov;

-- AI评分记录表
CREATE TABLE IF NOT EXISTS `ai_score_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `case_id` BIGINT NOT NULL COMMENT '案件ID',
    `case_no` VARCHAR(50) NOT NULL COMMENT '案件编号',
    `case_name` VARCHAR(255) DEFAULT NULL COMMENT '案件名称',
    
    -- 三个维度评分
    `entity_score` DECIMAL(5,2) NOT NULL DEFAULT 0 COMMENT '实体维度得分（满分100）',
    `entity_max_score` DECIMAL(5,2) NOT NULL DEFAULT 100 COMMENT '实体维度满分',
    `entity_weight` DECIMAL(5,2) NOT NULL DEFAULT 0 COMMENT '实体维度权重（%）',
    `entity_detail` TEXT COMMENT '实体维度评分详情JSON',
    
    `procedure_score` DECIMAL(5,2) NOT NULL DEFAULT 0 COMMENT '程序维度得分（满分100）',
    `procedure_max_score` DECIMAL(5,2) NOT NULL DEFAULT 100 COMMENT '程序维度满分',
    `procedure_weight` DECIMAL(5,2) NOT NULL DEFAULT 0 COMMENT '程序维度权重（%）',
    `procedure_detail` TEXT COMMENT '程序维度评分详情JSON',
    
    `document_score` DECIMAL(5,2) NOT NULL DEFAULT 0 COMMENT '文书维度得分（满分100）',
    `document_max_score` DECIMAL(5,2) NOT NULL DEFAULT 100 COMMENT '文书维度满分',
    `document_weight` DECIMAL(5,2) NOT NULL DEFAULT 0 COMMENT '文书维度权重（%）',
    `document_detail` TEXT COMMENT '文书维度评分详情JSON',
    
    -- 综合评分
    `total_score` DECIMAL(5,2) NOT NULL DEFAULT 0 COMMENT '综合评分（加权总分）',
    `total_max_score` DECIMAL(5,2) NOT NULL DEFAULT 100 COMMENT '综合评分满分',
    
    -- 评分等级
    `score_level` VARCHAR(20) DEFAULT NULL COMMENT '评分等级：EXCELLENT/GOOD/QUALIFIED/UNQUALIFIED',
    `level_text` VARCHAR(50) DEFAULT NULL COMMENT '等级文字：优秀/良好/合格/不合格',
    
    -- 评分过程（JSON格式存储计算过程）
    `calculation_process` TEXT COMMENT '评分计算过程JSON，包含每一步的计算详情',
    `scoring_criteria` TEXT COMMENT '评分依据说明',
    `ai_analysis` TEXT COMMENT 'AI分析结论',
    `suggestions` TEXT COMMENT '改进建议JSON',
    
    -- 问题清单
    `issues_found` TEXT COMMENT '发现问题JSON数组',
    `major_issues_count` INT DEFAULT 0 COMMENT '重大问题数量',
    `general_issues_count` INT DEFAULT 0 COMMENT '一般问题数量',
    `minor_issues_count` INT DEFAULT 0 COMMENT '轻微问题数量',
    
    -- 评查配置
    `assessment_type` VARCHAR(50) DEFAULT NULL COMMENT '评查类型：MANUAL/AUTO/SCHEDULED',
    `assessment_scope` VARCHAR(50) DEFAULT NULL COMMENT '评查范围：ALL/DEPT/CASE_TYPE',
    `assessment_intensity` INT DEFAULT 3 COMMENT '评查强度：1-5',
    
    -- 审核信息
    `assessor_id` BIGINT DEFAULT NULL COMMENT '评查人ID',
    `assessor_name` VARCHAR(50) DEFAULT NULL COMMENT '评查人姓名',
    `reviewer_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
    `reviewer_name` VARCHAR(50) DEFAULT NULL COMMENT '审核人姓名',
    `review_status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '审核状态：PENDING/APPROVED/REJECTED',
    `review_remark` TEXT COMMENT '审核备注',
    `review_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    
    -- 案件信息
    `handler_id` BIGINT DEFAULT NULL COMMENT '承办人ID',
    `handler_name` VARCHAR(50) DEFAULT NULL COMMENT '承办人姓名',
    `department_id` BIGINT DEFAULT NULL COMMENT '部门ID',
    `department_name` VARCHAR(100) DEFAULT NULL COMMENT '部门名称',
    `case_category` VARCHAR(50) DEFAULT NULL COMMENT '案件分类',
    `case_type` VARCHAR(50) DEFAULT NULL COMMENT '案件类型',
    
    -- 状态
    `status` VARCHAR(20) NOT NULL DEFAULT 'COMPLETED' COMMENT '状态：PROCESSING/COMPLETED/ARCHIVED',
    
    -- 时间戳
    `assessment_time` DATETIME DEFAULT NULL COMMENT '评查时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    
    PRIMARY KEY (`id`),
    KEY `idx_case_id` (`case_id`),
    KEY `idx_case_no` (`case_no`),
    KEY `idx_handler_id` (`handler_id`),
    KEY `idx_department_id` (`department_id`),
    KEY `idx_assessment_time` (`assessment_time`),
    KEY `idx_status` (`status`),
    KEY `idx_score_level` (`score_level`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI评分记录表';

-- =============================================
-- AI评分明细表（存储每个维度的详细评分项）
-- =============================================
CREATE TABLE IF NOT EXISTS `ai_score_detail` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `score_record_id` BIGINT NOT NULL COMMENT '评分记录ID',
    `case_id` BIGINT NOT NULL COMMENT '案件ID',
    
    -- 评分维度
    `dimension` VARCHAR(20) NOT NULL COMMENT '评分维度：ENTITY/PROCEDURE/DOCUMENT',
    `dimension_name` VARCHAR(50) DEFAULT NULL COMMENT '维度名称',
    
    -- 评分项信息
    `item_code` VARCHAR(50) NOT NULL COMMENT '评分项代码',
    `item_name` VARCHAR(100) NOT NULL COMMENT '评分项名称',
    `item_description` TEXT COMMENT '评分项描述',
    
    -- 评分结果
    `score` DECIMAL(5,2) NOT NULL DEFAULT 0 COMMENT '该项得分',
    `max_score` DECIMAL(5,2) NOT NULL DEFAULT 10 COMMENT '该项满分',
    `score_rate` DECIMAL(5,2) DEFAULT NULL COMMENT '得分率（%）',
    
    -- 评分依据
    `scoring_basis` TEXT COMMENT '评分依据',
    `evidence_references` TEXT COMMENT '证据引用JSON',
    `ai_reasoning` TEXT COMMENT 'AI推理过程',
    
    -- 问题信息
    `has_issue` TINYINT(1) DEFAULT 0 COMMENT '是否存在问题：0-否，1-是',
    `issue_level` VARCHAR(20) DEFAULT NULL COMMENT '问题等级：MINOR/GENERAL/SERIOUS',
    `issue_description` TEXT COMMENT '问题描述',
    `improvement_suggestion` TEXT COMMENT '改进建议',
    
    -- 排序
    `sort_order` INT DEFAULT 0 COMMENT '排序号',
    
    -- 时间戳
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    PRIMARY KEY (`id`),
    KEY `idx_score_record_id` (`score_record_id`),
    KEY `idx_case_id` (`case_id`),
    KEY `idx_dimension` (`dimension`),
    KEY `idx_item_code` (`item_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI评分明细表';

-- =============================================
-- AI评分类目配置表（定义评分维度、项目、权重等）
-- =============================================
CREATE TABLE IF NOT EXISTS `ai_score_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `config_type` VARCHAR(20) NOT NULL COMMENT '配置类型：DIMENSION/WEIGHT/ITEM',
    `config_code` VARCHAR(50) NOT NULL COMMENT '配置代码',
    `config_name` VARCHAR(100) NOT NULL COMMENT '配置名称',
    `parent_code` VARCHAR(50) DEFAULT NULL COMMENT '父级代码',
    
    -- 维度配置
    `dimension` VARCHAR(20) DEFAULT NULL COMMENT '所属维度：ENTITY/PROCEDURE/DOCUMENT',
    `weight` DECIMAL(5,2) DEFAULT NULL COMMENT '权重（%）',
    `max_score` DECIMAL(5,2) DEFAULT 100 COMMENT '最高分',
    
    -- 评分规则
    `scoring_rule` TEXT COMMENT '评分规则JSON',
    `calculation_formula` VARCHAR(500) DEFAULT NULL COMMENT '计算公式',
    `scoring_criteria` TEXT COMMENT '评分标准说明',
    
    -- 状态
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
    `sort_order` INT DEFAULT 0 COMMENT '排序号',
    
    -- 时间戳
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_code` (`config_code`),
    KEY `idx_config_type` (`config_type`),
    KEY `idx_dimension` (`dimension`),
    KEY `idx_parent_code` (`parent_code`),
    KEY `idx_is_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI评分类目配置表';

-- =============================================
-- 初始化评分配置数据
-- =============================================
INSERT INTO `ai_score_config` (`config_type`, `config_code`, `config_name`, `parent_code`, `dimension`, `weight`, `max_score`, `is_active`, `sort_order`, `scoring_criteria`) VALUES
-- 维度配置
('DIMENSION', 'ENTITY', '实体维度', NULL, 'ENTITY', 40.00, 100, 1, 1, '评查案件事实认定、法律适用、证据采信等方面'),
('DIMENSION', 'PROCEDURE', '程序维度', NULL, 'PROCEDURE', 35.00, 100, 1, 2, '评查办案程序是否合法、规范、及时'),
('DIMENSION', 'DOCUMENT', '文书维度', NULL, 'DOCUMENT', 25.00, 100, 1, 3, '评查法律文书质量、规范性、完整性'),

-- 实体维度评分项
('ITEM', 'ENTITY_001', '事实认定准确性', 'ENTITY', 'ENTITY', 25.00, 100, 1, 1, '评查案件事实是否清楚、证据是否充分'),
('ITEM', 'ENTITY_002', '法律适用正确性', 'ENTITY', 'ENTITY', 25.00, 100, 1, 2, '评查法律条款适用是否准确'),
('ITEM', 'ENTITY_003', '证据采信规范性', 'ENTITY', 'ENTITY', 25.00, 100, 1, 3, '评查证据收集、审查、判断是否规范'),
('ITEM', 'ENTITY_004', '裁判结果合理性', 'ENTITY', 'ENTITY', 25.00, 100, 1, 4, '评查裁判结果是否公正合理'),

-- 程序维度评分项
('ITEM', 'PROC_001', '程序合法性', 'PROCEDURE', 'PROCEDURE', 30.00, 100, 1, 1, '评查是否严格按照法定程序办案'),
('ITEM', 'PROC_002', '期限合规性', 'PROCEDURE', 'PROCEDURE', 25.00, 100, 1, 2, '评查各环节期限是否符合规定'),
('ITEM', 'PROC_003', '审批程序规范性', 'PROCEDURE', 'PROCEDURE', 25.00, 100, 1, 3, '评查各类审批程序是否规范'),
('ITEM', 'PROC_004', '文书送达及时性', 'PROCEDURE', 'PROCEDURE', 20.00, 100, 1, 4, '评查法律文书送达是否及时'),

-- 文书维度评分项
('ITEM', 'DOC_001', '文书格式规范性', 'DOCUMENT', 'DOCUMENT', 25.00, 100, 1, 1, '评查文书格式是否符合规范要求'),
('ITEM', 'DOC_002', '内容完整准确性', 'DOCUMENT', 'DOCUMENT', 30.00, 100, 1, 2, '评查文书内容是否完整准确'),
('ITEM', 'DOC_003', '法律用语规范性', 'DOCUMENT', 'DOCUMENT', 25.00, 100, 1, 3, '评查法律用语是否规范严谨'),
('ITEM', 'DOC_004', '文书归档完整性', 'DOCUMENT', 'DOCUMENT', 20.00, 100, 1, 4, '评查案卷归档是否完整规范');

-- =============================================
-- 初始化测试评分数据
-- =============================================
INSERT INTO `ai_score_record` (
    `case_id`, `case_no`, `case_name`,
    `entity_score`, `entity_max_score`, `entity_weight`,
    `procedure_score`, `procedure_max_score`, `procedure_weight`,
    `document_score`, `document_max_score`, `document_weight`,
    `total_score`, `total_max_score`,
    `score_level`, `level_text`,
    `calculation_process`, `scoring_criteria`, `ai_analysis`, `suggestions`,
    `issues_found`, `major_issues_count`, `general_issues_count`, `minor_issues_count`,
    `assessment_type`, `assessment_scope`, `assessment_intensity`,
    `handler_id`, `handler_name`, `department_id`, `department_name`,
    `case_category`, `case_type`, `status`, `assessment_time`
) VALUES 
-- 优秀案例
(1, 'CASE2026001', '王某与李某合同纠纷案',
 95.00, 100, 40.00,
 92.00, 100, 35.00,
 96.00, 100, 25.00,
 94.10, 100,
 'EXCELLENT', '优秀',
 '{"steps":[{"dimension":"实体","rawScore":95,"weight":0.4,"weightedScore":38},{"dimension":"程序","rawScore":92,"weight":0.35,"weightedScore":32.2},{"dimension":"文书","rawScore":96,"weight":0.25,"weightedScore":24}],"formula":"95×0.4 + 92×0.35 + 96×0.25 = 38 + 32.2 + 24 = 94.2≈94.1"}',
 '该案事实清楚，证据充分，法律适用准确，程序合法规范，文书质量优秀',
 '案件办理质量优秀，事实认定准确，证据采信规范，法律适用正确，程序合法合规，文书格式规范、内容完整',
 '[{"suggestion":"继续保持","dimension":"文书"}]',
 '[{"level":"minor","content":"起诉书格式略有瑕疵","category":"文书"}]', 0, 0, 1,
 'AUTO', 'DEPT', 3,
 3, '李法官', 2, '民事审判庭',
 'CIVIL', 'CONTRACT', 'COMPLETED', NOW()),

-- 良好案例
(2, 'CASE2026002', '张某与房地产公司房屋买卖合同纠纷',
 88.00, 100, 40.00,
 85.00, 100, 35.00,
 82.00, 100, 25.00,
 85.25, 100,
 'GOOD', '良好',
 '{"steps":[{"dimension":"实体","rawScore":88,"weight":0.4,"weightedScore":35.2},{"dimension":"程序","rawScore":85,"weight":0.35,"weightedScore":29.75},{"dimension":"文书","rawScore":82,"weight":0.25,"weightedScore":20.5}],"formula":"88×0.4 + 85×0.35 + 82×0.25 = 35.2 + 29.75 + 20.5 = 85.45≈85.25"}',
 '该案整体办理质量良好，事实认定较为准确，程序基本规范',
 '案件整体质量良好，建议加强文书撰写规范，减少格式瑕疵',
 '[{"suggestion":"加强文书格式规范","dimension":"文书"},{"suggestion":"完善证据目录编制","dimension":"实体"}]',
 '[{"level":"general","content":"涉案金额计算有误","category":"实体"},{"level":"minor","content":"证据目录编排序号不规范","category":"文书"}]', 0, 1, 1,
 'AUTO', 'DEPT', 3,
 3, '李法官', 2, '民事审判庭',
 'CIVIL', 'CONTRACT', 'COMPLETED', NOW()),

-- 合格案例
(3, 'CASE2026003', '刘某盗窃案',
 78.00, 100, 40.00,
 75.00, 100, 35.00,
 72.00, 100, 25.00,
 75.25, 100,
 'QUALIFIED', '合格',
 '{"steps":[{"dimension":"实体","rawScore":78,"weight":0.4,"weightedScore":31.2},{"dimension":"程序","rawScore":75,"weight":0.35,"weightedScore":26.25},{"dimension":"文书","rawScore":72,"weight":0.25,"weightedScore":18}],"formula":"78×0.4 + 75×0.35 + 72×0.25 = 31.2 + 26.25 + 18 = 75.45≈75.25"}',
 '该案存在一些问题需要改进，事实认定基本准确但证据链有待完善',
 '案件办理基本合格，建议加强证据收集规范性，完善程序审批流程，提升文书质量',
 '[{"suggestion":"补充关键证据","dimension":"实体"},{"suggestion":"完善审批手续","dimension":"程序"},{"suggestion":"规范文书格式","dimension":"文书"}]',
 '[{"level":"general","content":"部分证据收集不规范","category":"实体"},{"level":"general","content":"强制措施审批程序缺失","category":"程序"},{"level":"minor","content":"起诉书格式不规范","category":"文书"}]', 0, 2, 1,
 'AUTO', 'DEPT', 3,
 4, '王法官', 3, '刑事审判庭',
 'CRIMINAL', 'CRIMINAL_PUBLIC', 'COMPLETED', NOW());

-- =============================================
-- 初始化评分明细数据
-- =============================================
INSERT INTO `ai_score_detail` (
    `score_record_id`, `case_id`, `dimension`, `dimension_name`,
    `item_code`, `item_name`, `item_description`,
    `score`, `max_score`, `score_rate`,
    `scoring_basis`, `ai_reasoning`,
    `has_issue`, `issue_level`, `issue_description`, `improvement_suggestion`,
    `sort_order`
) VALUES
-- 案例1的评分明细
(1, 1, 'ENTITY', '实体维度', 'ENTITY_001', '事实认定准确性', '评查案件事实是否清楚、证据是否充分',
 24.00, 25.00, 96.00, '证据链完整，事实认定准确', '通过分析证据材料，事实认定准确无误', 0, NULL, NULL, NULL, 1),
(1, 1, 'ENTITY', '实体维度', 'ENTITY_002', '法律适用正确性', '评查法律条款适用是否准确',
 24.00, 25.00, 96.00, '适用《民法典》合同编相关条款准确', '法律适用分析正确', 0, NULL, NULL, NULL, 2),
(1, 1, 'ENTITY', '实体维度', 'ENTITY_003', '证据采信规范性', '评查证据收集、审查、判断是否规范',
 23.50, 25.00, 94.00, '证据收集程序合法，采信规范', '证据采信流程规范', 0, NULL, NULL, NULL, 3),
(1, 1, 'ENTITY', '实体维度', 'ENTITY_004', '裁判结果合理性', '评查裁判结果是否公正合理',
 23.50, 25.00, 94.00, '裁判结果公正合理，说理充分', '裁判结果符合法律规定', 0, NULL, NULL, NULL, 4),

(1, 1, 'PROCEDURE', '程序维度', 'PROC_001', '程序合法性', '评查是否严格按照法定程序办案',
 28.00, 30.00, 93.33, '程序完全合法合规', '程序检查全部通过', 0, NULL, NULL, NULL, 1),
(1, 1, 'PROCEDURE', '程序维度', 'PROC_002', '期限合规性', '评查各环节期限是否符合规定',
 23.00, 25.00, 92.00, '各环节均在法定期限内完成', '期限检查全部通过', 0, NULL, NULL, NULL, 2),
(1, 1, 'PROCEDURE', '程序维度', 'PROC_003', '审批程序规范性', '评查各类审批程序是否规范',
 23.00, 25.00, 92.00, '审批程序规范完整', '审批流程符合规定', 0, NULL, NULL, NULL, 3),
(1, 1, 'PROCEDURE', '程序维度', 'PROC_004', '文书送达及时性', '评查法律文书送达是否及时',
 18.00, 20.00, 90.00, '文书送达及时，手续齐全', '送达流程合规', 0, NULL, NULL, NULL, 4),

(1, 1, 'DOCUMENT', '文书维度', 'DOC_001', '文书格式规范性', '评查文书格式是否符合规范要求',
 24.50, 25.00, 98.00, '文书格式完全符合规范', '格式检查全部通过', 0, NULL, NULL, NULL, 1),
(1, 1, 'DOCUMENT', '文书维度', 'DOC_002', '内容完整准确性', '评查文书内容是否完整准确',
 28.50, 30.00, 95.00, '文书内容完整准确，无遗漏', '内容检查通过', 0, NULL, NULL, NULL, 2),
(1, 1, 'DOCUMENT', '文书维度', 'DOC_003', '法律用语规范性', '评查法律用语是否规范严谨',
 23.50, 25.00, 94.00, '法律用语规范严谨', '用语检查通过', 0, NULL, NULL, NULL, 3),
(1, 1, 'DOCUMENT', '文书维度', 'DOC_004', '文书归档完整性', '评查案卷归档是否完整规范',
 19.50, 20.00, 97.50, '归档材料完整，整理规范', '归档检查通过', 0, NULL, NULL, NULL, 4);

-- =============================================
-- 评分等级计算规则（可以作为视图或存储过程使用）
-- =============================================
/*
评分等级划分：
- EXCELLENT (优秀): 总分 >= 90
- GOOD (良好): 总分 >= 80 且 < 90
- QUALIFIED (合格): 总分 >= 70 且 < 80
- UNQUALIFIED (不合格): 总分 < 70

权重分配示例（总计100%）：
- 实体维度: 40%
- 程序维度: 35%
- 文书维度: 25%

计算公式：
总分 = 实体得分 × 0.40 + 程序得分 × 0.35 + 文书得分 × 0.25
*/

-- =============================================
SELECT 'AI评分表结构创建完成！' AS message;
