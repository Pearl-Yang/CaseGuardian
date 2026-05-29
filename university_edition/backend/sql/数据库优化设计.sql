-- 青朗法治平台 - 数据采集存储表结构
-- 优化版本：包含文件具体内容字段

USE legal_uni;

-- 1. 数据采集任务表
CREATE TABLE IF NOT EXISTS crawl_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '任务ID',
    task_name VARCHAR(100) NOT NULL COMMENT '任务名称',
    source_type VARCHAR(50) NOT NULL COMMENT '数据源类型：spp/court/lawyer/template',
    source_url TEXT COMMENT '数据源URL',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending/running/completed/failed',
    total_records INT DEFAULT 0 COMMENT '计划采集总数',
    crawled_records INT DEFAULT 0 COMMENT '实际采集数',
    failed_records INT DEFAULT 0 COMMENT '失败数量',
    start_time TIMESTAMP NULL COMMENT '开始时间',
    end_time TIMESTAMP NULL COMMENT '结束时间',
    error_message TEXT COMMENT '错误信息',
    created_by BIGINT COMMENT '创建人ID',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_source_type(source_type),
    INDEX idx_status(status),
    INDEX idx_create_time(create_time)
) COMMENT='数据采集任务表';

-- 2. 采集数据明细表（核心表：包含文件具体内容）
CREATE TABLE IF NOT EXISTS collected_data (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    task_id BIGINT COMMENT '关联任务ID',
    source_site VARCHAR(50) NOT NULL COMMENT '数据来源网站',
    source_page VARCHAR(100) COMMENT '来源页面',
    category VARCHAR(50) NOT NULL COMMENT '数据类型：规范文件/司法解释/法律法规/典型案例/裁判文书等',
    sub_category VARCHAR(50) COMMENT '子分类',
    title VARCHAR(500) NOT NULL COMMENT '标题',
    content LONGTEXT COMMENT '文件具体内容（全文）',
    summary TEXT COMMENT '内容摘要',
    publish_date DATE COMMENT '发布日期',
    effective_date DATE COMMENT '生效日期',
    doc_no VARCHAR(100) COMMENT '文号',
    issuing_body VARCHAR(200) COMMENT '发布机关',
    url VARCHAR(1000) COMMENT '原文链接',
    file_path VARCHAR(500) COMMENT '本地存储路径',
    file_size INT DEFAULT 0 COMMENT '文件大小（字节）',
    file_format VARCHAR(20) COMMENT '文件格式：html/pdf/doc/txt',
    metadata JSON COMMENT '元数据（额外信息）',
    tags JSON COMMENT '标签',
    importance INT DEFAULT 3 COMMENT '重要性：1-5级',
    view_count INT DEFAULT 0 COMMENT '查看次数',
    is_verified BOOLEAN DEFAULT FALSE COMMENT '是否已验证',
    crawl_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '采集时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT COMMENT '创建人ID',
    INDEX idx_source_category(source_site, category),
    INDEX idx_publish_date(publish_date),
    INDEX idx_title(title(100)),
    INDEX idx_crawl_time(crawl_time),
    FULLTEXT idx_fulltext_search(title, content, summary)
) COMMENT='采集数据明细表（包含文件具体内容）';

-- 3. 法律文书模板表
CREATE TABLE IF NOT EXISTS document_templates (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '模板ID',
    template_name VARCHAR(100) NOT NULL COMMENT '模板名称',
    template_type VARCHAR(50) NOT NULL COMMENT '模板类型：起诉状/答辩状/代理词/申请书等',
    category VARCHAR(50) COMMENT '分类：民事/刑事/行政/非诉',
    jurisdiction VARCHAR(50) COMMENT '适用法院层级：基层/中级/高级/最高',
    required_fields JSON COMMENT '必填字段列��',
    optional_fields JSON COMMENT '可选字段列表',
    format_requirements JSON COMMENT '格式规范要求',
    legal_provisions JSON COMMENT '相关法条',
    template_content LONGTEXT COMMENT '模板内容（完整文本）',
    example_content TEXT COMMENT '示例内容',
    placeholders JSON COMMENT '占位符说明',
    version VARCHAR(20) DEFAULT '1.0' COMMENT '版本号',
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    is_active BOOLEAN DEFAULT TRUE COMMENT '是否启用',
    usage_count INT DEFAULT 0 COMMENT '使用次数',
    rating DECIMAL(3,2) DEFAULT 0.00 COMMENT '评分',
    INDEX idx_type_category(template_type, category),
    INDEX idx_jurisdiction(jurisdiction),
    FULLTEXT idx_fulltext_search(template_name, template_content, example_content)
) COMMENT='法律文书模板表';

-- 4. 检察院职能与流程表
CREATE TABLE IF NOT EXISTS procuratorate_functions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '职能ID',
    function_category VARCHAR(50) NOT NULL COMMENT '职能类别：刑事/民事/行政/公益诉讼等',
    function_name VARCHAR(100) NOT NULL COMMENT '职能名称',
    description TEXT COMMENT '职能描述',
    applicable_stage VARCHAR(100) COMMENT '适用阶段',
    legal_basis JSON COMMENT '法律依据',
    time_limit VARCHAR(100) COMMENT '法定期限',
    platform_application TEXT COMMENT '平台应用建议',
    difficulty_level INT DEFAULT 1 COMMENT '难度等级：1-5',
    importance INT DEFAULT 3 COMMENT '重要性：1-5',
    is_core BOOLEAN DEFAULT FALSE COMMENT '是否为核心职能',
    INDEX idx_category(category)
) COMMENT='检察院职能与办案流程表';

-- 5. 案件分类体系表
CREATE TABLE IF NOT EXISTS case_classification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    major_category VARCHAR(50) NOT NULL COMMENT '案件大类',
    sub_category VARCHAR(100) NOT NULL COMMENT '案件子类',
    parent_id BIGINT DEFAULT 0 COMMENT '父级分类ID',
    description TEXT COMMENT '分类描述',
    case_count_estimate VARCHAR(20) COMMENT '估算占比',
    platform_priority VARCHAR(20) COMMENT '平台优先级：高/中/低',
    applicable_laws JSON COMMENT '适用法律法规',
    typical_cases JSON COMMENT '典型案例ID列表',
    sort_order INT DEFAULT 0 COMMENT '排序',
    INDEX idx_major_category(major_category),
    INDEX idx_priority(platform_priority)
) COMMENT='案件分类体系表';

-- 6. 律师业务分类表
CREATE TABLE IF NOT EXISTS lawyer_services (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    service_category VARCHAR(50) NOT NULL COMMENT '业务大类',
    service_name VARCHAR(100) NOT NULL COMMENT '具体业务名称',
    market_share VARCHAR(20) COMMENT '市场占比',
    demand_level VARCHAR(20) COMMENT '需求量：高/中/低',
    platform_value VARCHAR(20) COMMENT '平台价值：核心/重要/一般',
    difficulty INT DEFAULT 1 COMMENT '复杂度：1-5',
    required_skills JSON COMMENT '所需技能',
    related_templates JSON COMMENT '关联模板ID',
    description TEXT COMMENT '业务描述',
    INDEX idx_category(service_category)
) COMMENT='律师业务分类表';

-- 7. 律师执业规范表
CREATE TABLE IF NOT EXISTS lawyer_standards (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '规范ID',
    standard_name VARCHAR(100) NOT NULL COMMENT '规范名称',
    standard_type VARCHAR(50) COMMENT '规范类型',
    issuing_organization VARCHAR(100) COMMENT '发布机构',
    publish_date DATE COMMENT '发布日期',
    effective_date DATE COMMENT '生效日期',
    requirements TEXT COMMENT '具体要求',
    violation_consequences TEXT COMMENT '违规后果',
    content LONGTEXT COMMENT '完整内容',
    related_cases JSON COMMENT '关联案例',
    tags JSON COMMENT '标签',
    INDEX idx_type(standard_type),
    INDEX idx_organization(issuing_organization)
) COMMENT='律师执业规范表';

-- 8. 法律法规库表
CREATE TABLE IF NOT EXISTS laws_regulations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '法条ID',
    law_name VARCHAR(200) NOT NULL COMMENT '法律法规名称',
    law_type VARCHAR(50) COMMENT '类型：法律/行政法规/部门规章/地方性法规',
    issuing_body VARCHAR(100) COMMENT '发布机关',
    publish_date DATE COMMENT '发布日期',
    effective_date DATE COMMENT '生效日期',
    last_amendment DATE COMMENT '最后修订日期',
    law_level VARCHAR(50) COMMENT '效力层级：基本法律/法律/行政法规等',
    category VARCHAR(50) COMMENT '分类：刑法/民法/行政法等',
    content LONGTEXT COMMENT '完整内容',
    total_articles INT COMMENT '总条数',
    summary TEXT COMMENT '摘要',
    keywords JSON COMMENT '关键词',
    is_active BOOLEAN DEFAULT TRUE COMMENT '是否现行有效',
    abolished_date DATE COMMENT '废止日期',
    INDEX idx_type_level(law_type, law_level),
    INDEX idx_category(category),
    INDEX idx_effective_date(effective_date),
    FULLTEXT idx_fulltext_search(law_name, content, summary)
) COMMENT='法律法规库表';

-- 9. 司法解释表
CREATE TABLE IF NOT EXISTS judicial_interpretations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '解释ID',
    interpretation_name VARCHAR(200) NOT NULL COMMENT '司法解释名称',
    joint_issuing BOOLEAN DEFAULT TRUE COMMENT '是否联合发布',
    issuing_bodies JSON COMMENT '发布机关列表',
    publish_date DATE COMMENT '发布日期',
    effective_date DATE COMMENT '生效日期',
    interpretation_type VARCHAR(50) COMMENT '解释类型：刑法/民法/诉讼法等',
    applicable_laws JSON COMMENT '适用的法律',
    content LONGTEXT COMMENT '完整内容',
    key_points JSON COMMENT '要点摘要',
    related_cases JSON COMMENT '关联案例',
    INDEX idx_type(interpretation_type),
    INDEX idx_publish_date(publish_date),
    FULLTEXT idx_fulltext_search(interpretation_name, content)
) COMMENT='司法解释表';

-- 10. 典型案例库表
CREATE TABLE IF NOT EXISTS typical_cases (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '案例ID',
    case_title VARCHAR(300) NOT NULL COMMENT '案例标题',
    case_type VARCHAR(50) COMMENT '案例类型',
    case_category VARCHAR(100) COMMENT '案例分类',
    issuing_authority VARCHAR(100) COMMENT '发布��关',
    publish_date DATE COMMENT '发布日期',
    case_number VARCHAR(100) COMMENT '案号',
    court VARCHAR(100) COMMENT '审理法院',
    parties TEXT COMMENT '当事人',
    facts LONGTEXT COMMENT '案件事实',
    evidence JSON COMMENT '证据',
    judgment_result JSON COMMENT '判决结果',
    legal_basis JSON COMMENT '法律依据',
    key_points LONGTEXT COMMENT '裁判要点',
    content LONGTEXT COMMENT '案例全文',
    tags JSON COMMENT '标签',
    importance INT DEFAULT 3 COMMENT '重要性：1-5',
    view_count INT DEFAULT 0 COMMENT '查看次数',
    INDEX idx_case_type_category(case_type, case_category),
    INDEX idx_issuing_authority(issuing_authority),
    INDEX idx_publish_date(publish_date),
    FULLTEXT idx_fulltext_search(case_title, facts, judgment_result, key_points)
) COMMENT='典型案例库表';

-- 11. 调研报告表
CREATE TABLE IF NOT EXISTS survey_reports (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '报告ID',
    report_name VARCHAR(200) NOT NULL COMMENT '报告名称',
    report_type VARCHAR(50) COMMENT '报告类型：最高检/法院/律师/综合',
    report_date DATE COMMENT '报告日期',
    report_period VARCHAR(100) COMMENT '统计周期',
    total_records INT DEFAULT 0 COMMENT '总记录数',
    data_sources JSON COMMENT '数据来源',
    statistics JSON COMMENT '统计数据',
    conclusions TEXT COMMENT '调研结论',
    suggestions TEXT COMMENT '平台建议',
    file_path VARCHAR(500) COMMENT '文件路径',
    file_size INT DEFAULT 0 COMMENT '文件大小',
    status VARCHAR(20) DEFAULT 'draft' COMMENT '状态：draft/published/archived',
    version VARCHAR(20) DEFAULT '1.0' COMMENT '版本',
    created_by BIGINT COMMENT '创建人',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_type_status(report_type, status),
    INDEX idx_create_time(create_time)
) COMMENT='调研报告表';

-- 12. 爬取日志表
CREATE TABLE IF NOT EXISTS crawl_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    task_id BIGINT COMMENT '任务ID',
    source_url TEXT COMMENT '爬取URL',
    crawl_type VARCHAR(50) COMMENT '爬取类型',
    status VARCHAR(20) COMMENT '状态：success/failed/warning',
    records_processed INT DEFAULT 0 COMMENT '处理记录数',
    records_saved INT DEFAULT 0 COMMENT '保存记录数',
    records_failed INT DEFAULT 0 COMMENT '失败记录数',
    error_message TEXT COMMENT '错误信息',
    start_time TIMESTAMP COMMENT '开始时间',
    end_time TIMESTAMP COMMENT '结束时间',
    duration_seconds INT COMMENT '耗时（秒）',
    request_headers JSON COMMENT '请求头',
    response_code INT COMMENT '响应码',
    INDEX idx_task_id(task_id),
    INDEX idx_status_time(status, start_time),
    INDEX idx_type_time(crawl_type, start_time)
) COMMENT='爬取日志表';

-- 13. 文件存储表（用于存储下载的文件）
CREATE TABLE IF NOT EXISTS stored_files (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '文件ID',
    file_name VARCHAR(255) NOT NULL COMMENT '文件名',
    file_path VARCHAR(500) NOT NULL COMMENT '存储路径',
    file_type VARCHAR(50) COMMENT '文件类型',
    file_size INT COMMENT '文件大小（字节）',
    file_hash VARCHAR(64) COMMENT '文件哈希（MD5）',
    source_url TEXT COMMENT '来源URL',
    related_data_id BIGINT COMMENT '关联数据ID',
    upload_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    upload_by BIGINT COMMENT '上传人',
    is_public BOOLEAN DEFAULT FALSE COMMENT '是否公开',
    description TEXT COMMENT '文件描述',
    INDEX idx_file_type(file_type),
    INDEX idx_related(related_data_id),
    INDEX idx_hash(file_hash)
) COMMENT='文件存储表';

-- 创建用户（可选，用于权限管理）
CREATE USER IF NOT EXISTS 'legal_user'@'%' IDENTIFIED BY 'Legal@2026';
GRANT ALL PRIVILEGES ON legal_uni.* TO 'legal_user'@'%';
FLUSH PRIVILEGES;

-- 插入初始测试数据（可选）
INSERT INTO procuratorate_functions
(function_category, function_name, description, applicable_stage, time_limit, platform_application, importance, is_core)
VALUES
('刑事检察', '审查逮捕', '对犯罪嫌疑人是否逮捕进行审查并作出决定', '侦查阶段', '7日内（拘留后）', '案件状态跟踪、文书签收提醒', 5, TRUE),
('刑事检察', '审查起诉', '对侦查终结的案件进行审查，决定是否提起公诉', '侦查终结后', '1个月（可延长）', '案件进度监控、文书生成', 5, TRUE),
('公益诉讼', '生态环境和资源保护', '办理生态环境和资源保护领域的公益诉讼案件', '发现线索后', '公告后立案', '公益诉讼案件类型库', 4, FALSE),
('控告申诉检察', '受理控告申诉', '受理群众控告申诉，提供法律帮助', '任何阶段', '7日内答复', '信访指引功能', 3, FALSE);

INSERT INTO case_classification
(major_category, sub_category, description, case_count_estimate, platform_priority, sort_order)
VALUES
('刑事案件', '侵犯财产罪', '包括盗窃、诈骗、抢劫等案件', '25%', '高', 1),
('刑事案件', '侵犯公民人身权利罪', '包括故意伤害、强奸、杀人等案件', '20%', '高', 2),
('民事案件', '合同纠纷', '包括买卖、租赁、借款等合同纠纷', '40%', '高', 3),
('民事案件', '婚姻家庭纠纷', '包括离婚、抚养、继承等案件', '20%', '高', 4);
