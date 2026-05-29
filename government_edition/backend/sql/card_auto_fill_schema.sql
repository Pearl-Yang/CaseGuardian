-- =====================================================
-- 案卡自动回填系统 - 数据库表设计
-- 基于上海数字检察"数智办案"实践
-- 目标：178项案卡自动回填173项，准确率>97%
-- =====================================================

-- ----------------------------
-- 1. 案卡配置表（核心元数据）
-- ----------------------------
CREATE TABLE IF NOT EXISTS case_card_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '案卡ID',
    card_code VARCHAR(50) NOT NULL UNIQUE COMMENT '案卡编码（如：basic_001）',
    card_name VARCHAR(100) NOT NULL COMMENT '案卡名称',
    card_type VARCHAR(50) COMMENT '案卡分类（基础信息/当事人/犯罪事实/证据/强制措施等）',

    -- 映射配置
    extraction_source VARCHAR(200) COMMENT '提取来源（文书类型.章节.字段，如：起诉书.当事人.姓名）',
    extraction_rule JSON COMMENT '提取规则（正则表达式/NLP模板/LLM prompt引用）',

    -- 字段属性
    data_type ENUM('string','number','date','enum','boolean','json') DEFAULT 'string' COMMENT '数据类型',
    max_length INT DEFAULT 200 COMMENT '最大长度',
    is_required BOOLEAN DEFAULT FALSE COMMENT '是否必填项',

    -- 值域控制
    value_range JSON COMMENT '值域限制（枚举数组/最小最大值/正则校验）',
    reference_table VARCHAR(100) COMMENT '关联字典表名',

    -- 映射策略
    mapping_strategy ENUM('direct','transform','inference','composite') DEFAULT 'direct' COMMENT '映射策略：直接/转换/推理/复合',
    transform_rule JSON COMMENT '转换规则（如：性别映射 男->male, 女->female）',

    -- 优先级与冲突解决
    priority INT DEFAULT 10 COMMENT '优先级（数字越小优先级越高）',
    conflict_strategy ENUM('latest','highest_confidence','manual_review') DEFAULT 'manual_review' COMMENT '冲突解决策略',

    -- 版本管理
    version VARCHAR(20) DEFAULT '1.0' COMMENT '配置版本',
    is_active BOOLEAN DEFAULT TRUE COMMENT '是否启用',

    -- 审计字段
    created_by VARCHAR(50) COMMENT '创建人',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_card_code(card_code),
    INDEX idx_card_type(card_type),
    INDEX idx_active_version(is_active, version)
) COMMENT = '案卡配置表：定义178项案卡的映射规则、数据类型、提取策略';

-- 示例数据INSERT
INSERT INTO case_card_config (card_code, card_name, card_type, extraction_source, data_type, is_required, mapping_strategy, priority) VALUES
('basic_001', '案件名称', '基础信息', '起诉书.标题.案件名称', 'string', TRUE, 'direct', 1),
('basic_002', '案由', '基础信息', '起诉书.案件概况.案由', 'string', TRUE, 'transform', 2),
('basic_003', '案号', '基础信息', '起诉书.标题.案号', 'string', TRUE, 'direct', 3),
('basic_004', '案件来源', '基础信息', '起诉书.案件来源', 'string', FALSE, 'direct', 10),
('person_001', '犯罪嫌疑人姓名', '当事人信息', '起诉书.当事人.姓名', 'string', TRUE, 'direct', 1),
('person_002', '性别', '当事人信息', '起诉书.当事人.性别', 'enum', TRUE, 'transform', 2),
('person_003', '出生日期', '当事人信息', '起诉书.当事人.出生日期', 'date', TRUE, 'inference', 3),
('person_004', '身份证号', '当事人信息', '起诉书.当事人.身份证号', 'string', TRUE, 'direct', 4),
('person_005', '户籍地', '当事人信息', '起诉书.当事人.户籍地', 'string', FALSE, 'direct', 5),
('person_006', '经常居住地', '当事人信息', '起诉书.当事人.经常居住地', 'string', FALSE, 'direct', 6),
('crime_001', '指控罪名', '犯罪事实', '起诉书.指控.罪名', 'string', TRUE, 'direct', 1),
('crime_002', '犯罪时间', '犯罪事实', '起诉书.指控.案发时间', 'date', TRUE, 'direct', 2),
('crime_003', '犯罪地点', '犯罪事实', '起诉书.指控.犯罪地点', 'string', TRUE, 'direct', 3),
('evidence_001', '主要证据', '证据部分', '起诉书.证据.证据列表', 'json', FALSE, 'composite', 20),
('measure_001', '强制措施', '强制措施', '起诉书.强制措施.类型', 'string', FALSE, 'direct', 15),
('measure_002', '提请逮捕时间', '强制措施', '起诉书.强制措施.提请逮捕时间', 'date', FALSE, 'direct', 16),
('measure_003', '批准逮捕时间', '强制措施', '起诉书.强制措施.批准逮捕时间', 'date', FALSE, 'direct', 17);

-- ----------------------------
-- 2. 文书类型配置表
-- ----------------------------
CREATE TABLE IF NOT EXISTS document_type_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    doc_code VARCHAR(50) NOT NULL UNIQUE COMMENT '文书编码（PROSECUTION/JUDGMENT/OPINION）',
    doc_name VARCHAR(100) NOT NULL COMMENT '文书名称（起诉书/判决书/起诉意见书）',
    doc_category ENUM('起诉书','起诉意见书','判决书','不起诉决定书','其他') DEFAULT '其他',

    -- 结构模板：定义文书章节结构
    structure_template JSON COMMENT '文书结构模板，包含章节、段落、表格定义',

    -- 章节映射：章节→案卡字段映射
    section_mapping JSON COMMENT '章节与案卡字段的映射关系树',

    -- 提取策略
    extraction_strategy JSON COMMENT '整体提取策略配置',
    nlp_prompt_template LONGTEXT COMMENT 'NLP提取Prompt模板（支持变量插值）',

    -- 置信度阈值
    confidence_threshold DECIMAL(3,2) DEFAULT 0.85 COMMENT '该文书类型的置信度阈值',

    -- 优先级（多文书冲突时）
    priority INT DEFAULT 10 COMMENT '文书优先级（判决书最高=1）',

    version VARCHAR(20) DEFAULT '1.0',
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_doc_code(doc_code),
    INDEX idx_category(doc_category)
) COMMENT = '文书类型配置表：定义每类文书的结构、提取策略和映射规则';

-- 示例数据
INSERT INTO document_type_config (doc_code, doc_name, doc_category, structure_template, section_mapping, confidence_threshold, priority) VALUES
('PROSECUTION', '刑事起诉书', '起诉书',
 '{"sections":[{"name":"标题","patterns":["^\\s*\\S{2,}起诉书\\s*$"]},{"name":"案件来源","patterns":["案件来源","由.*公安机关移送"]},{"name":"当事人","patterns":["被告人.*?，","犯罪嫌疑人.*?，"]},{"name":"案件事实","patterns":["经依法审查查明","指控如下"]},{"name":"证据","patterns":["以上事实","证据确实、充分"]},{"name":"起诉意见","patterns":["本院认为","提起公诉"]}]}',
 '{"标题":{"案件名称":"basic_001","案号":"basic_003"},"案件来源":{"案件来源":"basic_004"},"当事人":{"姓名":"person_001","性别":"person_002","出生日期":"person_003","身份证号":"person_004","户籍地":"person_005","经常居住地":"person_006"},"案件事实":{"罪名":"crime_001","案发时间":"crime_002","犯罪地点":"crime_003"},"强制措施":{"强制措施类型":"measure_001","提请逮捕时���":"measure_002"}}',
 0.88, 2),

('JUDGMENT', '刑事判决书', '判决书',
 '{"sections":[{"name":"标题","patterns":["^\\s*\\S{2,}刑事判决书\\s*$"]},{"name":"当事人","patterns":["公诉机关.*?，","被告人.*?，"]},{"name":"指控","patterns":["指控.*?，","经审理查明"]},{"name":"证据","patterns":["上述事实","有.*?等证据"]},{"name":"判决","patterns":["判决如下","依照.*?规定"]}]}',
 '{"标题":{"案号":"basic_003"},"当事人":{"姓名":"person_001","性别":"person_002"},"指控":{"罪名":"crime_001","犯罪事实":"crime_004"},"判决":{"刑期":"sentence_001","罚金":"sentence_002"}}',
 0.92, 1),

('OPINION', '起诉意见书', '起诉意见书',
 '{"sections":[{"name":"标题","patterns":["^\\s*\\S{2,}起诉意见书\\s*$"]},{"name":"案件概况","patterns":["犯罪嫌疑人.*?，","案由"]},{"name":"发案","patterns":["发案","案发"]},{"name":"侦查","patterns":["侦查终结","移送审查"]}]}',
 '{"案件概况":{"姓名":"person_001","案由":"basic_002"},"发案":{"案发时间":"crime_002","犯罪地点":"crime_003"}}',
 0.80, 3);

-- ----------------------------
-- 3. 案卡回填记录表（核心业务表）
-- ----------------------------
CREATE TABLE IF NOT EXISTS card_fill_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '回填记录ID',

    -- 关联信息
    case_id VARCHAR(100) NOT NULL COMMENT '案件编号（外键关联案件）',
    case_name VARCHAR(200) COMMENT '案件名称（冗余，便于查询）',
    document_id BIGINT NOT NULL COMMENT '文书ID（外键关联文书表）',
    document_type VARCHAR(50) COMMENT '文书类型（起诉书/判决书）',

    -- 回填结果（JSON结构：{"card_code": "value", ...}）
    filled_data JSON COMMENT '回填数据（案卡编码→提取值）',
    filled_data_formatted JSON COMMENT '格式化后的回填数据（用于前端展示）',

    -- 置信度映射（JSON结构：{"card_code": 0.95, ...}）
    confidence_scores JSON COMMENT '各项置信度评估',

    -- 回填统计
    total_cards INT DEFAULT 178 COMMENT '总案卡项数（不同案件类型可能不同）',
    auto_fill_count INT DEFAULT 0 COMMENT '自动回填成功项数',
    manual_fill_count INT DEFAULT 0 COMMENT '需要人工填写的项数',
    auto_fill_rate DECIMAL(5,2) COMMENT '自动回填率（百分比）',
    avg_confidence DECIMAL(5,4) COMMENT '平均置信度',

    -- 状态追踪
    status ENUM('pending','auto_filled','reviewing','confirmed','rejected','expired') DEFAULT 'pending' COMMENT '状态：待处理/已回填/审核中/已确认/已驳回/已过期',
    status_remark VARCHAR(500) COMMENT '状态变更说明',

    -- 审核信息
    reviewed_by VARCHAR(50) COMMENT '审核人（检察官）',
    reviewed_at TIMESTAMP NULL COMMENT '审核时间',
    review_comment TEXT COMMENT '审核意见',

    -- 版本控制（支持多次回填对比）
    version INT DEFAULT 1 COMMENT '版本号（每次回填递增）',
    previous_version INT COMMENT '上一版本号',
    change_log JSON COMMENT '与上一版本的差异日志（变更字段列表）',

    -- 低置信度预警
    has_low_confidence BOOLEAN DEFAULT FALSE COMMENT '是否存在低置信度字段',
    low_confidence_fields JSON COMMENT '低置信度字段列表及原因',

    -- 时间戳
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    -- 索引设计
    INDEX idx_case_id(case_id),
    INDEX idx_document_id(document_id),
    INDEX idx_status_created(status, created_at DESC),
    INDEX idx_reviewer(reviewed_by, reviewed_at),
    INDEX idx_confidence(has_low_confidence)
) COMMENT = '案卡回填记录表：保存每次回填的完整结果，支持版本追溯和对比';

-- ----------------------------
-- 4. AI提取日志表
-- ----------------------------
CREATE TABLE IF NOT EXISTS ai_extraction_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_id VARCHAR(100) NOT NULL UNIQUE COMMENT '异步任务ID',

    -- 关联信息
    document_id BIGINT NOT NULL COMMENT '文书ID',
    case_id VARCHAR(100) COMMENT '案件ID',

    -- LLM调用记录
    llm_model VARCHAR(50) COMMENT '使用的模型（GPT-4/文心一言/本地ChatGLM）',
    llm_provider VARCHAR(50) COMMENT '服务商（openai/baidu/local）',
    prompt_tokens INT DEFAULT 0 COMMENT '提示词token数',
    completion_tokens INT DEFAULT 0 COMMENT '回复token数',
    total_tokens INT DEFAULT 0 COMMENT '总token数',
    llm_cost DECIMAL(10,4) DEFAULT 0.00 COMMENT 'API调用成本（元）',

    -- 提取详情
    extraction_mode ENUM('regex','ner','llm','hybrid') COMMENT '提取模式',
    extracted_entities JSON COMMENT '提取的实体列表',
    extraction_details JSON COMMENT '详细提取过程（每字段的来源、方法、原始值）',

    -- 质量评估
    quality_score DECIMAL(3,2) COMMENT '质量评分（0-1）',
    quality_level ENUM('excellent','good','fair','poor') COMMENT '质量等级',
    error_details JSON COMMENT '错误详情（缺失字段、冲突字段）',

    -- 耗时统计
    parse_duration_ms INT COMMENT '文档解析耗时（ms）',
    extract_duration_ms INT COMMENT 'AI提取耗时（ms）',
    total_duration_ms INT COMMENT '总耗时（ms）',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_task_id(task_id),
    INDEX idx_document_id(document_id),
    INDEX idx_case_id(case_id),
    INDEX idx_created(created_at),
    INDEX idx_quality(quality_score)
) COMMENT = 'AI提取日志表：记录每次AI调用的详细数据，用于成本分析和模型优化';

-- ----------------------------
-- 5. 案卡修正反馈表（用于模型训练）
-- ----------------------------
CREATE TABLE IF NOT EXISTS card_correction_feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,

    -- 关联记录
    fill_record_id BIGINT NOT NULL COMMENT '回填记录ID',
    document_id BIGINT NOT NULL COMMENT '文书ID',
    case_id VARCHAR(100) NOT NULL COMMENT '案件ID',

    -- 字段信息
    card_code VARCHAR(50) NOT NULL COMMENT '案卡编码',
    card_name VARCHAR(100) COMMENT '案卡名称',

    -- 修正对比
    original_value TEXT COMMENT 'AI提取原值',
    corrected_value TEXT COMMENT '人工修正值',
    original_confidence DECIMAL(3,2) COMMENT '原置信度',
    correction_reason VARCHAR(500) COMMENT '修正原因分类（提取错误/格式错误/缺失字段/其他）',
    correction_type ENUM('wrong_extraction','missing_field','format_error','logic_error','other') DEFAULT 'wrong_extraction' COMMENT '修正类型',
    correction_detail TEXT COMMENT '详细修正说明',

    -- 反馈者
    corrected_by VARCHAR(50) NOT NULL COMMENT '修正人（检察官）',
    corrected_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    -- 用于模型训练
    is_used_for_training BOOLEAN DEFAULT FALSE COMMENT '是否已用于模型训练',
    training_status ENUM('pending','trained','failed','skipped') DEFAULT 'pending' COMMENT '训练状态',
    trained_at TIMESTAMP NULL COMMENT '训练时间',
    training_batch VARCHAR(50) COMMENT '所属训练批次',

    -- 质量评估（训练后反馈）
    post_training_accuracy DECIMAL(3,2) COMMENT '训练后该字段准确率提升',

    FOREIGN KEY (fill_record_id) REFERENCES card_fill_record(id) ON DELETE CASCADE,
    INDEX idx_fill_record(fill_record_id),
    INDEX idx_card_code(card_code),
    INDEX idx_correction_type(correction_type),
    INDEX idx_training_status(is_used_for_training, training_status),
    INDEX idx_correction_time(corrected_at)
) COMMENT = '案卡修正反馈表：收集人工修正数据，用于持续优化AI模型';

-- ----------------------------
-- 6. 文书上传与解析记录表
-- ----------------------------
CREATE TABLE IF NOT EXISTS legal_document (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '文书ID',

    -- 基础信息
    case_id VARCHAR(100) NOT NULL COMMENT '关联案件ID',
    case_name VARCHAR(200) COMMENT '案件名称',
    document_no VARCHAR(100) COMMENT '文书编号',
    document_type VARCHAR(50) NOT NULL COMMENT '文书类型（起诉书/判决书等）',
    document_category ENUM('起诉书','起诉意见书','判决书','不起诉决定书','裁定书','其他') DEFAULT '其他',

    -- 文件信息
    file_name VARCHAR(255) NOT NULL COMMENT '原始文件名',
    file_path VARCHAR(500) NOT NULL COMMENT '存储路径（MinIO/本地）',
    file_size BIGINT COMMENT '文件大小（字节）',
    file_md5 VARCHAR(32) UNIQUE COMMENT '文件MD5（去重）',
    file_extension VARCHAR(10) COMMENT '扩展名（pdf/docx/jpg）',
    page_count INT COMMENT '页数（PDF/图像）',

    -- 解析状态
    parse_status ENUM('pending','parsing','parsed','failed') DEFAULT 'pending' COMMENT '解析状态',
    parsed_at TIMESTAMP NULL COMMENT '解析完成时间',
    parse_error TEXT COMMENT '解析失败原因',

    -- OCR标识
    is_scanned BOOLEAN DEFAULT FALSE COMMENT '是否扫描件（需OCR）',
    ocr_confidence DECIMAL(3,2) COMMENT 'OCR识别置信度',

    -- 提取结果摘要
    extracted_data JSON COMMENT '提取的完整数据（临时存储）',
    extraction_summary JSON COMMENT '提取摘要（字段数量、缺失项）',

    -- 版本管理
    version INT DEFAULT 1 COMMENT '文书版本',
    previous_version INT COMMENT '上一版本',

    -- 审计
    uploaded_by VARCHAR(50) NOT NULL COMMENT '上传人',
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_case_id(case_id),
    INDEX idx_document_type(document_type),
    INDEX idx_parse_status(parse_status),
    INDEX idx_uploaded(uploaded_at DESC),
    INDEX idx_file_md5(file_md5)
) COMMENT = '文书表：存储上传的法律文书，记录解析状态和提取结果';

-- ----------------------------
-- 7. 值域字典表（案卡枚举值）
-- ----------------------------
CREATE TABLE IF NOT EXISTS value_dictionary (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    dict_type VARCHAR(50) NOT NULL COMMENT '字典类型（gender/nationality/measure_type等）',
    dict_value VARCHAR(100) NOT NULL COMMENT '字典值（存储值）',
    dict_label VARCHAR(200) COMMENT '显示标签',
    sort_order INT DEFAULT 0 COMMENT '排序',
    is_active BOOLEAN DEFAULT TRUE COMMENT '是否启用',
    description VARCHAR(500) COMMENT '描述',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    UNIQUE KEY uk_type_value(dict_type, dict_value),
    INDEX idx_type(dict_type, is_active)
) COMMENT = '值域字典表：案卡字段的枚举值定义';

-- 初始化常用字典数据
INSERT INTO value_dictionary (dict_type, dict_value, dict_label, sort_order) VALUES
('gender', 'male', '男', 1),
('gender', 'female', '女', 2),
('gender', 'unknown', '未知', 99),

('id_type', 'id_card', '身份证', 1),
('id_type', 'passport', '护照', 2),
('id_type', 'military_id', '军官证', 3),

('measure_type', 'bail', '取保候审', 1),
('measure_type', 'residential_surveillance', '监视居住', 2),
('measure_type', 'detention', '刑事拘留', 3),
('measure_type', 'arrest', '批准逮捕', 4),

('evidence_type', 'physical', '物证', 1),
('evidence_type', 'document', '书证', 2),
('evidence_type', 'witness', '证人证言', 3),
('evidence_type', 'victim_statement', '被���人陈述', 4),
('evidence_type', 'suspect_interrogation', '嫌疑人供述', 5),
('evidence_type', 'expertise', '鉴定意见', 6),
('evidence_type', 'inspection', '勘验检查笔录', 7),
('evidence_type', 'audio_video', '视听资料', 8);

-- ----------------------------
-- 8. 回填质量统计表（日报/周报）
-- ----------------------------
CREATE TABLE IF NOT EXISTS card_fill_statistics (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    stat_date DATE NOT NULL COMMENT '统计日期',
    stat_type ENUM('daily','weekly','monthly') DEFAULT 'daily' COMMENT '统计周期',

    -- 使用量统计
    total_tasks INT DEFAULT 0 COMMENT '总回填任务数',
    successful_tasks INT DEFAULT 0 COMMENT '成功任务数',
    failed_tasks INT DEFAULT 0 COMMENT '失败任务数',

    -- 回填质量
    avg_auto_fill_rate DECIMAL(5,2) COMMENT '平均自动回填率',
    avg_confidence DECIMAL(5,4) COMMENT '平均置信度',
    avg_processing_time_ms INT COMMENT '平均处理耗时（ms）',

    -- 人工干预
    manual_review_rate DECIMAL(5,2) COMMENT '需要人工审核的比例',
    correction_rate DECIMAL(5,2) COMMENT '人工修正率',
    top_correction_fields JSON COMMENT 'Top10修正字段（字段名:修正次数）',

    -- 成本统计
    total_llm_cost DECIMAL(10,2) COMMENT '总LLM成本（元）',
    avg_cost_per_task DECIMAL(8,4) COMMENT '单任务平均成本',

    -- 文书类型分布
    document_type_distribution JSON COMMENT '文书类型分布：{"起诉书":120,"判决书":80}',

    -- 案卡回填分布
    card_fill_distribution JSON COMMENT '案卡回填成功率分布：{"basic_001":0.99,"person_001":0.98}',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    UNIQUE KEY uk_date_type(stat_date, stat_type),
    INDEX idx_stat_date(stat_date DESC)
) COMMENT = '回填质量统计表：监控系统运行效果，用于A/B测试和模型优化';

-- ----------------------------
-- 9. 系统配置表（动态规则管理）
-- ----------------------------
CREATE TABLE IF NOT EXISTS system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    config_value TEXT COMMENT '配置值（JSON字符串）',
    config_type ENUM('string','number','boolean','json') DEFAULT 'string',
    description VARCHAR(500) COMMENT '配置描述',
    is_system BOOLEAN DEFAULT FALSE COMMENT '是否系统配置',
    created_by VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_config_key(config_key)
) COMMENT = '系统配置表：动态管理回填策略、阈值等参数';

-- 初始配置数据
INSERT INTO system_config (config_key, config_value, config_type, description, is_system) VALUES
('auto_fill.confidence_threshold', '0.70', 'number', '自动回填置信度阈值，低于此值需人工审核', TRUE),
('auto_fill.enabled', 'true', 'boolean', '是否启用自动回填功能', TRUE),
('auto_fill.batch_size', '10', 'number', '批量处理时的单批大小', TRUE),
('llm.default_model', 'gpt-4', 'string', '默认LLM模型', TRUE),
('llm.max_retries', '3', 'number', 'LLM调用失败最大重试次数', TRUE),
('llm.timeout_ms', '30000', 'number', 'LLM调用超时时间（毫秒）', TRUE),
('ocr.enabled', 'true', 'boolean', '是否启用OCR识别扫描件', TRUE),
('correction.auto_train_enabled', 'true', 'boolean', '是否自动收集修正数据训练模型', TRUE),
('notification.review_required', 'true', 'boolean', '是否需要审核人确认', TRUE),
('notification.low_confidence_alert', 'true', 'boolean', '低置信度是否发送预警', TRUE);

-- ----------------------------
-- 10. 操作日志表（审计追溯）
-- ----------------------------
CREATE TABLE IF NOT EXISTS operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    operator_id VARCHAR(50) NOT NULL COMMENT '操作人ID',
    operator_name VARCHAR(50) COMMENT '操作人姓名',
    operator_type ENUM('user','system','admin') DEFAULT 'user' COMMENT '操作者类型',

    -- 操作信息
    operation_type VARCHAR(50) COMMENT '操作类型（upload/parse/fill/review/correct）',
    operation_desc VARCHAR(200) COMMENT '操作描述',
    resource_type ENUM('case','document','fill_record','config') COMMENT '资源类型',
    resource_id VARCHAR(100) COMMENT '资源ID',

    -- 操作前后数据快照
    old_value JSON COMMENT '操作前数据',
    new_value JSON COMMENT '操作后数据',

    -- 请求信息
    request_ip VARCHAR(50) COMMENT '请求IP',
    request_method VARCHAR(10) COMMENT '请求方法（GET/POST）',
    user_agent TEXT COMMENT '用户代理',

    -- 结果
    status ENUM('success','failed') DEFAULT 'success' COMMENT '操作状态',
    error_message TEXT COMMENT '错误信息',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_operator(operator_id, created_at DESC),
    INDEX idx_resource(resource_type, resource_id),
    INDEX idx_operation(operation_type, created_at DESC),
    INDEX idx_created(created_at DESC)
) COMMENT = '操作日志表：记录所有操作行为，支持审计追溯';

-- =====================================================
-- 外键关联说明（如需创建外键）
-- =====================================================
-- ALTER TABLE card_fill_record
--   ADD CONSTRAINT fk_fill_document
--   FOREIGN KEY (document_id) REFERENCES legal_document(id);

-- =====================================================
-- 视图：案卡回填统计视图（供报表使用）
-- =====================================================
CREATE OR REPLACE VIEW v_card_fill_summary AS
SELECT
    DATE(created_at) as fill_date,
    COUNT(*) as total_records,
    SUM(auto_fill_count) as total_auto_filled,
    AVG(auto_fill_rate) as avg_auto_fill_rate,
    AVG(avg_confidence) as avg_confidence,
    SUM(CASE WHEN status = 'confirmed' THEN 1 ELSE 0 END) as confirmed_count,
    SUM(CASE WHEN status = 'rejected' THEN 1 ELSE 0 END) as rejected_count,
    SUM(CASE WHEN has_low_confidence = TRUE THEN 1 ELSE 0 END) as low_confidence_count,
    COUNT(DISTINCT case_id) as distinct_cases,
    COUNT(DISTINCT reviewed_by) as distinct_reviewers
FROM card_fill_record
GROUP BY DATE(created_at)
ORDER BY fill_date DESC;

-- =====================================================
-- 存储过程：生成日统计（可定时任务调用）
-- =====================================================
DELIMITER $$

CREATE PROCEDURE IF NOT EXISTS sp_generate_daily_stats(IN stat_date DATE)
BEGIN
    DECLARE total INT DEFAULT 0;
    DECLARE success INT DEFAULT 0;
    DECLARE avg_rate DECIMAL(5,2);
    DECLARE avg_conf DECIMAL(5,4);
    DECLARE manual_rev DECIMAL(5,2);

    -- 计算统计数据
    SELECT
        COUNT(*),
        SUM(CASE WHEN status IN ('confirmed','reviewing') THEN 1 ELSE 0 END),
        AVG(auto_fill_rate),
        AVG(avg_confidence),
        AVG(manual_fill_count / total_cards) * 100
    INTO total, success, avg_rate, avg_conf, manual_rev
    FROM card_fill_record
    WHERE DATE(created_at) = stat_date;

    -- 插入或更新统计表
    INSERT INTO card_fill_statistics (
        stat_date, stat_type, total_tasks, successful_tasks,
        avg_auto_fill_rate, avg_confidence, manual_review_rate
    ) VALUES (
        stat_date, 'daily', total, success, avg_rate, avg_conf, manual_rev
    )
    ON DUPLICATE KEY UPDATE
        total_tasks = VALUES(total_tasks),
        successful_tasks = VALUES(successful_tasks),
        avg_auto_fill_rate = VALUES(avg_auto_fill_rate),
        avg_confidence = VALUES(avg_confidence),
        manual_review_rate = VALUES(manual_review_rate);

END$$

DELIMITER ;

-- =====================================================
-- 索引优化建议（大数据量时添加）
-- =====================================================
-- ALTER TABLE card_fill_record ADD INDEX idx_case_status(case_id, status);
-- ALTER TABLE card_fill_record ADD INDEX idx_created_status(created_at, status);
-- ALTER TABLE ai_extraction_log ADD INDEX idx_model_created(llm_model, created_at);
-- ALTER TABLE card_correction_feedback ADD INDEX idx_card_correction(card_code, correction_type);

-- =====================================================
-- 完成说明
-- =====================================================
-- 1. 表结构已创建，共9张核心表
-- 2. 包含案卡配置、文书管理、回填记录、AI日志、修正反馈等
-- 3. 支持版本管理、质量统计、成本控制
-- 4. 已初始化部分字典数据和配置项
-- 5. 创建了统计视图和存储过程辅助分析
--
-- 下一步：在Spring Boot中创建对应的Entity类
