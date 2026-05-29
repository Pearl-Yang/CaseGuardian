-- 检察院官网数据爬取存储表
-- 创建时间：2026-04-17
-- 说明：存储从最高人民检察院官网爬取的法律法规、典型案例、案件流程等信息

-- ==============================
-- 1. 法律法规专题表
-- ==============================
CREATE TABLE IF NOT EXISTS `legal_regulation` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `regulation_type` VARCHAR(50) NOT NULL COMMENT '法规类型：law-法律/regulation-行政法规/rules-部门规章/interpretation-司法解释/normative-规范性文件',
    `title` VARCHAR(500) NOT NULL COMMENT '标题',
    `document_no` VARCHAR(100) COMMENT '文号',
    `issue_dept` VARCHAR(200) COMMENT '发布部门',
    `issue_date` DATE COMMENT '发布日期',
    `effective_date` DATE COMMENT '生效日期',
    `content` LONGTEXT COMMENT '全文内容',
    `content_summary` TEXT COMMENT '内容摘要',
    `category` VARCHAR(100) COMMENT '分类（如：刑事诉讼、民事诉讼、行政法等）',
    `keywords` VARCHAR(1000) COMMENT '关键词，JSON数组',
    `source_url` VARCHAR(500) COMMENT '来源URL',
    `crawl_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '爬取时间',
    `status` VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE-有效/INACTIVE-失效/UPDATED-已更新',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    INDEX `idx_type_status` (`regulation_type`, `status`),
    INDEX `idx_category` (`category`),
    INDEX `idx_issue_date` (`issue_date`),
    INDEX `idx_crawl_time` (`crawl_time`),
    FULLTEXT INDEX `ft_title_content` (`title`, `content_summary`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='法律法规专题表';

-- ==============================
-- 2. 典型案例表
-- ==============================
CREATE TABLE IF NOT EXISTS `typical_case` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `case_no` VARCHAR(100) NOT NULL COMMENT '案件编号',
    `case_title` VARCHAR(500) NOT NULL COMMENT '案件标题',
    `case_type` VARCHAR(50) NOT NULL COMMENT '案件类型：criminal-刑事/civil-民事/administrative-行政/procuratorial-检察监督',
    `case_category` VARCHAR(100) COMMENT '案件分类（细分）',
    `court` VARCHAR(200) COMMENT '审理法院/检察院',
    `trial_court` VARCHAR(200) COMMENT '审判法院',
    `judge_name` VARCHAR(50) COMMENT '审判长/承办检察官',
    `prosecutor_name` VARCHAR(100) COMMENT '公诉人/检察官',
    `defendant` VARCHAR(200) COMMENT '被告人',
    `accept_date` DATE COMMENT '受理日期',
    `filing_date` DATE COMMENT '立案日期',
    `trial_date` DATE COMMENT '开庭日期',
    `closed_date` DATE COMMENT '结案日期',
    `case_cause` VARCHAR(500) COMMENT '案由',
    `facts` LONGTEXT COMMENT '案件事实',
    `trial_process` LONGTEXT COMMENT '审理过程',
    `judgment_result` LONGTEXT COMMENT '裁判结果/处理结果',
    `legal_basis` LONGTEXT COMMENT '法律依据',
    `case_highlight` TEXT COMMENT '案例亮点',
    `case_significance` TEXT COMMENT '典型意义',
    `source_url` VARCHAR(500) COMMENT '来源URL',
    `source_dept` VARCHAR(200) COMMENT '发布部门（检察院/法院）',
    `publish_date` DATE COMMENT '发布日期',
    `crawl_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '爬取时间',
    `tags` VARCHAR(500) COMMENT '标签，JSON数组',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    INDEX `idx_case_no` (`case_no`),
    INDEX `idx_case_type` (`case_type`),
    INDEX `idx_court` (`court`),
    INDEX `idx_publish_date` (`publish_date`),
    INDEX `idx_crawl_time` (`crawl_time`),
    FULLTEXT INDEX `ft_case_info` (`case_title`, `facts`, `case_cause`, `judgment_result`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='典型案例表';

-- ==============================
-- 3. 案件流程节点规范表
-- ==============================
CREATE TABLE IF NOT EXISTS `case_procedure_spec` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `procedure_code` VARCHAR(50) NOT NULL COMMENT '流程节点编码',
    `procedure_name` VARCHAR(200) NOT NULL COMMENT '节点名称',
    `category` VARCHAR(50) COMMENT '类别：criminal-刑事/civil-民事/administrative-行政/procuratorial-检察',
    `stage` VARCHAR(50) COMMENT '所属阶段',
    `order_index` INT COMMENT '排序序号',
    `description` TEXT COMMENT '节点描述',
    `legal_basis` TEXT COMMENT '法律依据（JSON数组，引用相关法条）',
    `required_documents` JSON COMMENT '必需文书列表',
    `time_limit_days` INT COMMENT '法定时限（天）',
    `time_limit_basis` VARCHAR(500) COMMENT '时限依据',
    `responsible_role` VARCHAR(100) COMMENT '责任主体',
    `key_points` JSON COMMENT '关键要点（JSON数组）',
    `common_problems` JSON COMMENT '常见问题（JSON数组）',
    `quality_requirements` JSON COMMENT '质量要求',
    `source_url` VARCHAR(500) COMMENT '来源URL',
    `crawl_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    UNIQUE KEY `uk_procedure_code` (`procedure_code`),
    INDEX `idx_category_stage` (`category`, `stage`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='案件流程节点规范表';

-- ==============================
-- 4. 案件生命周期文档规范表
-- ==============================
CREATE TABLE IF NOT EXISTS `case_document_spec` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `document_code` VARCHAR(50) NOT NULL COMMENT '文书编码',
    `document_name` VARCHAR(200) NOT NULL COMMENT '文书名称',
    `category` VARCHAR(50) COMMENT '文书类别：procuratorial-检察文书/judicial-司法文书/administrative-行政文书',
    `sub_category` VARCHAR(100) COMMENT '子类别',
    `order_index` INT COMMENT '排序',
    `applicable_stage` VARCHAR(200) COMMENT '适用阶段（JSON数组）',
    `description` TEXT COMMENT '文书描述',
    `legal_basis` TEXT COMMENT '法律依据',
    `required_fields` JSON COMMENT '必需字段（JSON数组）',
    `format_spec` JSON COMMENT '格式规范（JSON对象）',
    `template_url` VARCHAR(500) COMMENT '模板文档URL',
    `sample_url` VARCHAR(500) COMMENT '样例文档URL',
    `key_points` TEXT COMMENT '撰写要点',
    `common_errors` JSON COMMENT '常见错误',
    `quality_checklist` JSON COMMENT '质量检查清单',
    `source_url` VARCHAR(500) COMMENT '来源URL',
    `crawl_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    UNIQUE KEY `uk_document_code` (`document_code`),
    INDEX `idx_category` (`category`),
    FULLTEXT INDEX `ft_document_info` (`document_name`, `description`, `legal_basis`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='案件生命周期文档规范表';

-- ==============================
-- 5. 检察院工作规范表
-- ==============================
CREATE TABLE IF NOT EXISTS `procuratorial_work_spec` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `spec_code` VARCHAR(50) NOT NULL COMMENT '规范编码',
    `spec_title` VARCHAR(500) NOT NULL COMMENT '规范标题',
    `spec_type` VARCHAR(50) COMMENT '规范类型：workflow-工作流程/quality-质量标准/regulation-规章制度/guide-操作指南',
    `category` VARCHAR(100) COMMENT '业务类别',
    `department` VARCHAR(200) COMMENT '适用部门',
    `content` LONGTEXT COMMENT '规范内容',
    `key_provisions` JSON COMMENT '核心条款（JSON数组）',
    `effective_date` DATE COMMENT '生效日期',
    `publish_dept` VARCHAR(200) COMMENT '发布部门',
    `document_no` VARCHAR(100) COMMENT '文号',
    `attachment_url` VARCHAR(500) COMMENT '附件URL',
    `source_url` VARCHAR(500) COMMENT '来源URL',
    `crawl_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    UNIQUE KEY `uk_spec_code` (`spec_code`),
    INDEX `idx_spec_type` (`spec_type`),
    INDEX `idx_category` (`category`),
    FULLTEXT INDEX `ft_spec_info` (`spec_title`, `content`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='检察院工作规范表';

-- ==============================
-- 6. 爬取任务日志表
-- ==============================
CREATE TABLE IF NOT EXISTS `crawl_task_log` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `task_name` VARCHAR(200) NOT NULL COMMENT '任务名称',
    `task_type` VARCHAR(50) COMMENT '任务类型：regulation-法规/case-案例/spec-规范/complete-综合',
    `target_url` VARCHAR(1000) COMMENT '目标URL',
    `status` VARCHAR(20) COMMENT '状态：RUNNING-运行中/SUCCESS-成功/FAILED-失败/PARTIAL-部分成功',
    `start_time` DATETIME COMMENT '开始时间',
    `end_time` DATETIME COMMENT '结束时间',
    `total_count` INT COMMENT '计划爬取总数',
    `success_count` INT COMMENT '成功数量',
    `fail_count` INT COMMENT '失败数量',
    `error_message` TEXT COMMENT '错误信息',
    `crawler_version` VARCHAR(50) COMMENT '爬虫版本',
    `create_by` VARCHAR(50) COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='爬取任务日志表';

-- ==============================
-- 7. 数据源配置表（用于管理和配置爬取目标）
-- ==============================
CREATE TABLE IF NOT EXISTS `crawl_source_config` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `source_name` VARCHAR(200) NOT NULL COMMENT '数据源名称',
    `base_url` VARCHAR(500) NOT NULL COMMENT '基础URL',
    `source_type` VARCHAR(50) COMMENT '类型：regulation-法规/case-案例/spec-规范/notice-公告',
    `crawl_strategy` VARCHAR(50) COMMENT '爬取策略：single-单页/list-列表页/pagination-分页/dynamic-动态加载',
    `page_pattern` VARCHAR(500) COMMENT '页面匹配规则（正则）',
    `list_selector` VARCHAR(500) COMMENT '列表选择器（CSS/XPATH）',
    `detail_selectors` JSON COMMENT '详情页选择器配置',
    `encoding` VARCHAR(20) DEFAULT 'UTF-8' COMMENT '网页编码',
    `crawl_interval_hours` INT DEFAULT 24 COMMENT '爬取间隔（小时）',
    `last_crawl_time` DATETIME COMMENT '上次爬取时间',
    `next_crawl_time` DATETIME COMMENT '下次爬取时间',
    `is_active` TINYINT DEFAULT 1 COMMENT '是否启用',
    `max_pages` INT DEFAULT 1 COMMENT '最大爬取页数',
    `timeout_ms` INT DEFAULT 30000 COMMENT '超时时间',
    `retry_times` INT DEFAULT 3 COMMENT '重试次数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_source_name` (`source_name`),
    INDEX `idx_source_type` (`source_type`),
    INDEX `idx_active_next` (`is_active`, `next_crawl_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='爬虫数据源配置表';

-- ==============================
-- 8. 初始化数据源配置（检察院官网主要栏目）
-- ==============================
INSERT INTO `crawl_source_config` (`source_name`, `base_url`, `source_type`, `crawl_strategy`, `page_pattern`, `list_selector`, `detail_selectors`, `crawl_interval_hours`, `max_pages`, `is_active`) VALUES
('最高检法律法规', 'https://www.spp.gov.cn/spp/law/index.html', 'regulation', 'pagination', '/spp/law/index_\\d+\\.html', '.law-list li a', '{"title":"h1.title","content":".content-body","date":".publish-date","dept":".publish-dept","no":".doc-no"}', 48, 10, 1),
('典型案例发布', 'https://www.spp.gov.cn/spp/ajxx/index.html', 'case', 'pagination', '/spp/ajxx/index_\\d+\\.html', '.case-list li a', '{"title":"h1.case-title","type":".case-type","court":".court","facts":".case-facts","result":".case-result","basis":".legal-basis"}', 72, 5, 1),
('工作规范', 'https://www.spp.gov.cn/spp/ggfw/gzgf/index.html', 'spec', 'pagination', '/spp/ggfw/gzgf/index_\\d+\\.html', '.spec-list li a', '{"title":"h1.spec-title","content":".spec-content","dept":".publish-dept","date":".publish-date"}', 168, 3, 1),
('司法解释', 'https://www.spp.gov.cn/spp/law/jieshi/index.html', 'regulation', 'pagination', '/spp/law/jieshi/index_\\d+\\.html', '.law-list li a', '{}', 72, 5, 1),
('部门规章', 'https://www.spp.gov.cn/spp/law/guizhang/index.html', 'regulation', 'pagination', '/spp/law/guizhang/index_\\d+\\.html', '.law-list li a', '{}', 72, 5, 1),
('公诉案例', 'https://www.spp.gov.cn/spp/ajxx/gongsu/index.html', 'case', 'pagination', '/spp/ajxx/gongsu/index_\\d+\\.html', '.case-list li a', '{}', 72, 5, 1),
('公益诉讼案例', 'https://www.spp.gov.cn/spp/ajxx/gyss/index.html', 'case', 'pagination', '/spp/ajxx/gyss/index_\\d+\\.html', '.case-list li a', '{}', 72, 5, 1),
('未成年人案例', 'https://www.spp.gov.cn/spp/ajxx/wcn/index.html', 'case', 'pagination', '/spp/ajxx/wcn/index_\\d+\\.html', '.case-list li a', '{}', 72, 5, 1);

-- ==============================
-- 9. 实体类映射视图（方便MyBatis Plus查询）
-- ==============================
-- 法律法规视图
CREATE OR REPLACE VIEW v_legal_regulation_summary AS
SELECT
    id, regulation_type, title, document_no, issue_dept,
    DATE_FORMAT(issue_date, '%Y-%m-%d') as issue_date_str,
    content_summary, category, keywords, source_url,
    crawl_time, status
FROM legal_regulation
WHERE deleted = 0;

-- 典型案例视图
CREATE OR REPLACE VIEW v_typical_case_summary AS
SELECT
    id, case_no, case_title, case_type, case_category,
    court, trial_court, judge_name, prosecutor_name,
    accept_date, filing_date, trial_date, closed_date,
    case_cause, facts, trial_process, judgment_result,
    legal_basis, case_highlight, case_significance,
    source_url, source_dept, publish_date, tags, crawl_time
FROM typical_case
WHERE deleted = 0;

-- 案件流程规范视图
CREATE OR REPLACE VIEW v_procedure_spec_tree AS
SELECT
    id, procedure_code, procedure_name, category, stage,
    order_index, description, legal_basis,
    required_documents, time_limit_days, responsible_role,
    key_points, common_problems
FROM case_procedure_spec
WHERE deleted = 0
ORDER BY category, stage, order_index;

-- 文档规范视图
CREATE OR REPLACE VIEW v_document_spec_tree AS
SELECT
    id, document_code, document_name, category, sub_category,
    applicable_stage, description, legal_basis,
    required_fields, format_spec, key_points, common_errors
FROM case_document_spec
WHERE deleted = 0
ORDER BY category, sub_category;

-- 工作规范视图
CREATE OR REPLACE VIEW v_work_spec_tree AS
SELECT
    id, spec_code, spec_title, spec_type, category,
    department, content, key_provisions,
    effective_date, publish_dept, document_no
FROM procuratorial_work_spec
WHERE deleted = 0
ORDER BY spec_type, category;
