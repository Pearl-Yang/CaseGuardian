""" 完整创建 legal_card_fill 数据库的所有表 """
import pymysql

conn = pymysql.connect(
    host='localhost', port=3306, user='root', password='123456',
    charset='utf8mb4', db='legal_card_fill', autocommit=True
)
cursor = conn.cursor()

# 创建所有表
tables = [
    # 1. case_card_config
    """
    CREATE TABLE IF NOT EXISTS case_card_config (
        id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '案卡ID',
        card_code VARCHAR(50) NOT NULL UNIQUE COMMENT '案卡编码',
        card_name VARCHAR(100) NOT NULL COMMENT '案卡名称',
        card_type VARCHAR(50) COMMENT '案卡分类',
        extraction_source VARCHAR(200) COMMENT '提取来源',
        extraction_rule JSON COMMENT '提取规则',
        data_type ENUM('string','number','date','enum','boolean','json') DEFAULT 'string',
        max_length INT DEFAULT 200,
        is_required BOOLEAN DEFAULT FALSE,
        value_range JSON COMMENT '值域限制',
        reference_table VARCHAR(100) COMMENT '关联字典表名',
        mapping_strategy ENUM('direct','transform','inference','composite') DEFAULT 'direct',
        transform_rule JSON COMMENT '转换规则',
        priority INT DEFAULT 10,
        conflict_strategy ENUM('latest','highest_confidence','manual_review') DEFAULT 'manual_review',
        version VARCHAR(20) DEFAULT '1.0',
        is_active BOOLEAN DEFAULT TRUE,
        created_by VARCHAR(50),
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
        INDEX idx_card_code(card_code),
        INDEX idx_card_type(card_type),
        INDEX idx_active_version(is_active, version)
    ) COMMENT='案卡配置表';
    """,
    # 2. document_type_config
    """
    CREATE TABLE IF NOT EXISTS document_type_config (
        id BIGINT PRIMARY KEY AUTO_INCREMENT,
        doc_code VARCHAR(50) NOT NULL UNIQUE COMMENT '文书编码',
        doc_name VARCHAR(100) NOT NULL COMMENT '文书名称',
        doc_category ENUM('起诉书','起诉意见书','判决书','不起诉决定书','其他') DEFAULT '其他',
        structure_template JSON COMMENT '文书结构模板',
        section_mapping JSON COMMENT '章节与案卡字段映射',
        extraction_strategy JSON COMMENT '提取策略配置',
        nlp_prompt_template LONGTEXT COMMENT 'NLP提取Prompt模板',
        confidence_threshold DECIMAL(3,2) DEFAULT 0.85,
        priority INT DEFAULT 10,
        version VARCHAR(20) DEFAULT '1.0',
        is_active BOOLEAN DEFAULT TRUE,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
        INDEX idx_doc_code(doc_code),
        INDEX idx_category(doc_category)
    ) COMMENT='文书类型配置表';
    """,
    # 3. card_fill_record
    """
    CREATE TABLE IF NOT EXISTS card_fill_record (
        id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '回填记录ID',
        case_id VARCHAR(100) NOT NULL COMMENT '案件编号',
        case_name VARCHAR(200) COMMENT '案件名称',
        document_id BIGINT NOT NULL COMMENT '文书ID',
        document_type VARCHAR(50) COMMENT '文书类型',
        filled_data JSON COMMENT '回填数据',
        filled_data_formatted JSON COMMENT '格式化回填数据',
        confidence_scores JSON COMMENT '各项置信度评估',
        total_cards INT DEFAULT 178 COMMENT '总案卡项数',
        auto_fill_count INT DEFAULT 0 COMMENT '自动回填成功项数',
        manual_fill_count INT DEFAULT 0 COMMENT '需人工填写的项数',
        auto_fill_rate DECIMAL(5,2) COMMENT '自动回填率',
        avg_confidence DECIMAL(5,4) COMMENT '平均置信度',
        status ENUM('pending','auto_filled','reviewing','confirmed','rejected','expired') DEFAULT 'pending',
        status_remark VARCHAR(500) COMMENT '状态变更说明',
        reviewed_by VARCHAR(50) COMMENT '审核人',
        reviewed_at TIMESTAMP NULL COMMENT '审核时间',
        review_comment TEXT COMMENT '审核意见',
        version INT DEFAULT 1 COMMENT '版本号',
        previous_version INT COMMENT '上一版本号',
        change_log JSON COMMENT '差异日志',
        has_low_confidence BOOLEAN DEFAULT FALSE COMMENT '存在低置信度字段',
        low_confidence_fields JSON COMMENT '低置信度字段列表',
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
        INDEX idx_case_id(case_id),
        INDEX idx_document_id(document_id),
        INDEX idx_status_created(status, created_at DESC),
        INDEX idx_reviewer(reviewed_by, reviewed_at),
        INDEX idx_confidence(has_low_confidence)
    ) COMMENT='案卡回填记录表';
    """,
    # 4. ai_extraction_log
    """
    CREATE TABLE IF NOT EXISTS ai_extraction_log (
        id BIGINT PRIMARY KEY AUTO_INCREMENT,
        task_id VARCHAR(100) NOT NULL UNIQUE COMMENT '异步任务ID',
        document_id BIGINT NOT NULL COMMENT '文书ID',
        case_id VARCHAR(100) COMMENT '案件ID',
        llm_model VARCHAR(50) COMMENT '使用的模型',
        llm_provider VARCHAR(50) COMMENT '服务商',
        prompt_tokens INT DEFAULT 0,
        completion_tokens INT DEFAULT 0,
        total_tokens INT DEFAULT 0,
        llm_cost DECIMAL(10,4) DEFAULT 0.00 COMMENT 'API调用成本',
        extraction_mode ENUM('regex','ner','llm','hybrid') COMMENT '提取模式',
        extracted_entities JSON COMMENT '提取的实体列表',
        extraction_details JSON COMMENT '详细提取过程',
        quality_score DECIMAL(3,2) COMMENT '质量评分',
        quality_level ENUM('excellent','good','fair','poor') COMMENT '质量等级',
        error_details JSON COMMENT '错误详情',
        parse_duration_ms INT COMMENT '文档解析耗时',
        extract_duration_ms INT COMMENT 'AI提取耗时',
        total_duration_ms INT COMMENT '总耗时',
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        INDEX idx_task_id(task_id),
        INDEX idx_document_id(document_id),
        INDEX idx_case_id(case_id),
        INDEX idx_created(created_at),
        INDEX idx_quality(quality_score)
    ) COMMENT='AI提取日志表';
    """,
    # 5. card_correction_feedback
    """
    CREATE TABLE IF NOT EXISTS card_correction_feedback (
        id BIGINT PRIMARY KEY AUTO_INCREMENT,
        fill_record_id BIGINT NOT NULL COMMENT '回填记录ID',
        document_id BIGINT NOT NULL COMMENT '文书ID',
        case_id VARCHAR(100) NOT NULL COMMENT '案件ID',
        card_code VARCHAR(50) NOT NULL COMMENT '案卡编码',
        card_name VARCHAR(100) COMMENT '案卡名称',
        original_value TEXT COMMENT 'AI提取原值',
        corrected_value TEXT COMMENT '人工修正值',
        original_confidence DECIMAL(3,2) COMMENT '原置信度',
        correction_reason VARCHAR(500) COMMENT '修正原因分类',
        correction_type ENUM('wrong_extraction','missing_field','format_error','logic_error','other') DEFAULT 'wrong_extraction',
        correction_detail TEXT COMMENT '详细修正说明',
        corrected_by VARCHAR(50) NOT NULL COMMENT '修正人',
        corrected_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        is_used_for_training BOOLEAN DEFAULT FALSE COMMENT '是否已用于模型训练',
        training_status ENUM('pending','trained','failed','skipped') DEFAULT 'pending',
        trained_at TIMESTAMP NULL COMMENT '训练时间',
        training_batch VARCHAR(50) COMMENT '所属训练批次',
        post_training_accuracy DECIMAL(3,2) COMMENT '训练后准确率提升',
        INDEX idx_fill_record(fill_record_id),
        INDEX idx_card_code(card_code),
        INDEX idx_correction_type(correction_type),
        INDEX idx_training_status(is_used_for_training, training_status),
        INDEX idx_correction_time(corrected_at)
    ) COMMENT='案卡修正反馈表';
    """,
    # 6. legal_document
    """
    CREATE TABLE IF NOT EXISTS legal_document (
        id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '文书ID',
        case_id VARCHAR(100) NOT NULL COMMENT '关联案件ID',
        case_name VARCHAR(200) COMMENT '案件名称',
        document_no VARCHAR(100) COMMENT '文书编号',
        document_type VARCHAR(50) NOT NULL COMMENT '文书类型',
        document_category ENUM('起诉书','起诉意见书','判决书','不起诉决定书','裁定书','其他') DEFAULT '其他',
        file_name VARCHAR(255) NOT NULL COMMENT '原始文件名',
        file_path VARCHAR(500) NOT NULL COMMENT '存储路径',
        file_size BIGINT COMMENT '文件大小',
        file_md5 VARCHAR(32) UNIQUE COMMENT '文件MD5',
        file_extension VARCHAR(10) COMMENT '扩展名',
        page_count INT COMMENT '页数',
        parse_status ENUM('pending','parsing','parsed','failed') DEFAULT 'pending',
        parsed_at TIMESTAMP NULL COMMENT '解析完成时间',
        parse_error TEXT COMMENT '解析失败原因',
        is_scanned BOOLEAN DEFAULT FALSE COMMENT '是否扫描件',
        ocr_confidence DECIMAL(3,2) COMMENT 'OCR识别置信度',
        extracted_data JSON COMMENT '提取的完整数据',
        extraction_summary JSON COMMENT '提取摘要',
        version INT DEFAULT 1 COMMENT '文书版本',
        previous_version INT COMMENT '上一版本',
        uploaded_by VARCHAR(50) NOT NULL COMMENT '上传人',
        uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
        INDEX idx_case_id(case_id),
        INDEX idx_document_type(document_type),
        INDEX idx_parse_status(parse_status),
        INDEX idx_uploaded(uploaded_at DESC),
        INDEX idx_file_md5(file_md5)
    ) COMMENT='文书表';
    """,
    # 7. value_dictionary
    """
    CREATE TABLE IF NOT EXISTS value_dictionary (
        id BIGINT PRIMARY KEY AUTO_INCREMENT,
        dict_type VARCHAR(50) NOT NULL COMMENT '字典类型',
        dict_value VARCHAR(100) NOT NULL COMMENT '字典值',
        dict_label VARCHAR(200) COMMENT '显示标签',
        sort_order INT DEFAULT 0 COMMENT '排序',
        is_active BOOLEAN DEFAULT TRUE COMMENT '是否启用',
        description VARCHAR(500) COMMENT '描述',
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        UNIQUE KEY uk_type_value(dict_type, dict_value),
        INDEX idx_type(dict_type, is_active)
    ) COMMENT='值域字典表';
    """,
    # 8. card_fill_statistics
    """
    CREATE TABLE IF NOT EXISTS card_fill_statistics (
        id BIGINT PRIMARY KEY AUTO_INCREMENT,
        stat_date DATE NOT NULL COMMENT '统计日期',
        stat_type ENUM('daily','weekly','monthly') DEFAULT 'daily',
        total_tasks INT DEFAULT 0 COMMENT '总回填任务数',
        successful_tasks INT DEFAULT 0 COMMENT '成功任务数',
        failed_tasks INT DEFAULT 0 COMMENT '失败任务数',
        avg_auto_fill_rate DECIMAL(5,2) COMMENT '平均自动回填率',
        avg_confidence DECIMAL(5,4) COMMENT '平均置信度',
        avg_processing_time_ms INT COMMENT '平均处理耗时',
        manual_review_rate DECIMAL(5,2) COMMENT '需要人工审核的比例',
        correction_rate DECIMAL(5,2) COMMENT '人工修正率',
        top_correction_fields JSON COMMENT 'Top10修正字段',
        total_llm_cost DECIMAL(10,2) COMMENT '总LLM成本',
        avg_cost_per_task DECIMAL(8,4) COMMENT '单任务平均成本',
        document_type_distribution JSON COMMENT '文书类型分布',
        card_fill_distribution JSON COMMENT '案卡回填成功率分布',
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        UNIQUE KEY uk_date_type(stat_date, stat_type),
        INDEX idx_stat_date(stat_date DESC)
    ) COMMENT='回填质量统计表';
    """,
    # 9. system_config
    """
    CREATE TABLE IF NOT EXISTS system_config (
        id BIGINT PRIMARY KEY AUTO_INCREMENT,
        config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
        config_value TEXT COMMENT '配置值',
        config_type ENUM('string','number','boolean','json') DEFAULT 'string',
        description VARCHAR(500) COMMENT '配置描述',
        is_system BOOLEAN DEFAULT FALSE COMMENT '是否系统配置',
        created_by VARCHAR(50),
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
        INDEX idx_config_key(config_key)
    ) COMMENT='系统配置表';
    """,
    # 10. operation_log
    """
    CREATE TABLE IF NOT EXISTS operation_log (
        id BIGINT PRIMARY KEY AUTO_INCREMENT,
        operator_id VARCHAR(50) NOT NULL COMMENT '操作人ID',
        operator_name VARCHAR(50) COMMENT '操作人姓名',
        operator_type ENUM('user','system','admin') DEFAULT 'user',
        operation_type VARCHAR(50) COMMENT '操作类型',
        operation_desc VARCHAR(200) COMMENT '操作描述',
        resource_type ENUM('case','document','fill_record','config') COMMENT '资源类型',
        resource_id VARCHAR(100) COMMENT '资源ID',
        old_value JSON COMMENT '操作前数据',
        new_value JSON COMMENT '操作后数据',
        request_ip VARCHAR(50) COMMENT '请求IP',
        request_method VARCHAR(10) COMMENT '请求方法',
        user_agent TEXT COMMENT '用户代理',
        status ENUM('success','failed') DEFAULT 'success' COMMENT '操作状态',
        error_message TEXT COMMENT '错误信息',
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        INDEX idx_operator(operator_id, created_at DESC),
        INDEX idx_resource(resource_type, resource_id),
        INDEX idx_operation(operation_type, created_at DESC),
        INDEX idx_created(created_at DESC)
    ) COMMENT='操作日志表';
    """,
    # 11. v_card_fill_summary (view)
    """
    CREATE OR REPLACE VIEW v_card_fill_summary AS
    SELECT DATE(created_at) as fill_date, COUNT(*) as total_records,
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
    """,
]

for i, sql in enumerate(tables, 1):
    try:
        cursor.execute(sql)
        print(f"[OK] Table/View {i} created")
    except Exception as e:
        if 'already exists' in str(e) or 'Duplicate' in str(e):
            print(f"[SKIP] Table/View {i} already exists")
        else:
            print(f"[ERR] Table/View {i}: {e}")

# 插入字典数据
dict_data = """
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
('evidence_type', 'victim_statement', '被害人陈述', 4),
('evidence_type', 'suspect_interrogation', '嫌疑人供述', 5),
('evidence_type', 'expertise', '鉴定意见', 6),
('evidence_type', 'inspection', '勘验检查笔录', 7),
('evidence_type', 'audio_video', '视听资料', 8)
ON DUPLICATE KEY UPDATE dict_label=VALUES(dict_label);
"""
try:
    cursor.execute(dict_data)
    print("[OK] Dictionary data inserted")
except Exception as e:
    print(f"[ERR] Dictionary data: {e}")

conn.commit()
cursor.close()
conn.close()
print("\nlegal_card_fill 数据库初始化完成！")
