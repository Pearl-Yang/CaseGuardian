-- ============================================
-- 检察院文书校验与管理系统 - 数据库初始化脚本
-- Database: PostgreSQL 15+
-- ============================================

-- 1. 创建表空间（可选）
-- CREATE TABLESPACE lawyer_assistant OWNER postgres LOCATION '/data/postgres/lawyer_assistant';

-- 2. 创建数据库（需要超级用户权限）
-- CREATE DATABASE lawyer_assistant WITH OWNER = postgres ENCODING = 'UTF8';

-- ============================================
-- 2.1 案件信息表
-- ============================================
CREATE TABLE IF NOT EXISTS case_info (
    id              VARCHAR(36) PRIMARY KEY,
    case_number     VARCHAR(50) NOT NULL UNIQUE COMMENT '案件编号',
    case_type       VARCHAR(50) COMMENT '案件类型',
    case_type_name  VARCHAR(100) COMMENT '案件类型名称',
    case_name       VARCHAR(200) COMMENT '案件名称',
    case_status     VARCHAR(20) COMMENT '案件状态',
    case_status_name VARCHAR(50) COMMENT '案件状态名称',
    filing_date     DATE COMMENT '立案日期',
    occurred_date   DATE COMMENT '案发日期',
    closed_date     DATE COMMENT '结案日期',
    handled_by      VARCHAR(36) COMMENT '承办人ID',
    handler_name    VARCHAR(100) COMMENT '承办人姓名',
    prosecutor_id   VARCHAR(36) COMMENT '检察官ID',
    prosecutor_name VARCHAR(100) COMMENT '检察官姓名',
    court_id        VARCHAR(36) COMMENT '法院ID',
    court_name      VARCHAR(200) COMMENT '法院名称',
    case_amount     DECIMAL(15,2) COMMENT '涉案金额',
    case_summary    TEXT COMMENT '案件摘要',
    create_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted      TINYINT DEFAULT 0 COMMENT '是否删除 0-否 1-是',
    tenant_id       VARCHAR(36) COMMENT '租户ID',
    CONSTRAINT uk_case_number UNIQUE (case_number)
);

COMMENT ON TABLE case_info IS '案件信息表';
CREATE INDEX idx_case_number ON case_info(case_number);
CREATE INDEX idx_case_status ON case_info(case_status);
CREATE INDEX idx_handled_by ON case_info(handled_by);
CREATE INDEX idx_create_time ON case_info(create_time);
CREATE INDEX idx_tenant_id ON case_info(tenant_id);

-- ============================================
-- 2.2 当事人信息表
-- ============================================
CREATE TABLE IF NOT EXISTS party_info (
    id                  VARCHAR(36) PRIMARY KEY,
    case_id             VARCHAR(36) NOT NULL COMMENT '案件ID',
    party_type          VARCHAR(20) NOT NULL COMMENT '当事人类型 defendant-被告 plaintiff-原告 victim-被害人 witness-证人 other-其他',
    party_name          VARCHAR(100) NOT NULL COMMENT '当事人姓名/名称',
    id_card             VARCHAR(18) COMMENT '身份证号',
    phone               VARCHAR(20) COMMENT '联系电话',
    address             VARCHAR(500) COMMENT '地址',
    company_name        VARCHAR(200) COMMENT '单位名称',
    company_address     VARCHAR(500) COMMENT '单位地址',
    legal_represent     VARCHAR(100) COMMENT '法定代表人',
    party_role          VARCHAR(50) COMMENT '角色类型',
    gender              VARCHAR(10) COMMENT '性别',
    birth_date          DATE COMMENT '出生日期',
    nationality         VARCHAR(50) COMMENT '国籍',
    education           VARCHAR(50) COMMENT '学历',
    occupation          VARCHAR(100) COMMENT '职业',
    create_time         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time         DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted          TINYINT DEFAULT 0,
    CONSTRAINT fk_party_case FOREIGN KEY (case_id) REFERENCES case_info(id) ON DELETE CASCADE
);

COMMENT ON TABLE party_info IS '当事人信息表';
CREATE INDEX idx_party_case_id ON party_info(case_id);
CREATE INDEX idx_party_name ON party_info(party_name);
CREATE INDEX idx_party_type ON party_info(party_type);

-- ============================================
-- 2.3 文书主表
-- ============================================
CREATE TABLE IF NOT EXISTS document_info (
    id                  VARCHAR(36) PRIMARY KEY,
    case_id             VARCHAR(36) NOT NULL COMMENT '案件ID',
    case_number         VARCHAR(50) COMMENT '案件编号',
    document_type       VARCHAR(50) NOT NULL COMMENT '文书类型编码',
    document_type_name  VARCHAR(100) COMMENT '文书类型名称',
    document_name       VARCHAR(200) NOT NULL COMMENT '文书名称',
    document_content    LONGTEXT COMMENT '文书内容(富文本/HTML)',
    content_hash        VARCHAR(64) COMMENT '内容哈希值(用于版本对比)',
    version             INTEGER DEFAULT 1 COMMENT '当前版本号',
    status              VARCHAR(20) NOT NULL COMMENT '文书状态',
    status_name         VARCHAR(50) COMMENT '状态名称',
    creator_id          VARCHAR(36) NOT NULL COMMENT '创建人ID',
    creator_name        VARCHAR(100) COMMENT '创建人姓名',
    create_time         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time         DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    submitter_id        VARCHAR(36) COMMENT '提交人ID',
    submit_time         DATETIME COMMENT '提交时间',
    approver_id         VARCHAR(36) COMMENT '审批人ID',
    approver_name       VARCHAR(100) COMMENT '审批人姓名',
    approve_time        DATETIME COMMENT '审批时间',
    approve_status      VARCHAR(20) COMMENT '审批结果',
    approve_comment     VARCHAR(500) COMMENT '审批意见',
    rejection_reason    VARCHAR(500) COMMENT '驳回原因',
    effective_date      DATE COMMENT '生效日期',
    expiry_date         DATE COMMENT '到期日期',
    is_latest           TINYINT DEFAULT 1 COMMENT '是否最新版本',
    is_deleted          TINYINT DEFAULT 0 COMMENT '是否删除',
    tenant_id           VARCHAR(36) COMMENT '租户ID',
    CONSTRAINT fk_document_case FOREIGN KEY (case_id) REFERENCES case_info(id) ON DELETE RESTRICT
);

COMMENT ON TABLE document_info IS '文书主表';
CREATE INDEX idx_doc_case_id ON document_info(case_id);
CREATE INDEX idx_doc_status ON document_info(status);
CREATE INDEX idx_doc_type ON document_info(document_type);
CREATE INDEX idx_doc_creator ON document_info(creator_id);
CREATE INDEX idx_doc_create_time ON document_info(create_time);
CREATE INDEX idx_doc_tenant_id ON document_info(tenant_id);

-- ============================================
-- 2.4 文书版本表
-- ============================================
CREATE TABLE IF NOT EXISTS document_version (
    id                  VARCHAR(36) PRIMARY KEY,
    document_id         VARCHAR(36) NOT NULL COMMENT '文书ID',
    version             INTEGER NOT NULL COMMENT '版本号',
    document_content    LONGTEXT COMMENT '文书内容快照',
    content_hash        VARCHAR(64) COMMENT '内容哈希值',
    change_summary      VARCHAR(500) COMMENT '变更摘要',
    operator_id         VARCHAR(36) NOT NULL COMMENT '操作人ID',
    operator_name       VARCHAR(100) COMMENT '操作人姓名',
    operate_type        VARCHAR(20) COMMENT '操作类型 create-创建 update-修改 approve-审批',
    operate_time        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    operate_ip          VARCHAR(50) COMMENT '操作IP',
    operate_device      VARCHAR(100) COMMENT '操作设备',
    is_archived         TINYINT DEFAULT 0 COMMENT '是否已归档',
    CONSTRAINT fk_version_document FOREIGN KEY (document_id) REFERENCES document_info(id) ON DELETE CASCADE,
    CONSTRAINT uk_doc_version UNIQUE (document_id, version)
);

COMMENT ON TABLE document_version IS '文书版本表';
CREATE INDEX idx_version_doc_id ON document_version(document_id);
CREATE INDEX idx_version_num ON document_version(version);
CREATE INDEX idx_version_time ON document_version(operate_time);

-- ============================================
-- 2.5 文书校验记录表
-- ============================================
CREATE TABLE IF NOT EXISTS validation_record (
    id                  VARCHAR(36) PRIMARY KEY,
    document_id         VARCHAR(36) NOT NULL COMMENT '文书ID',
    document_version    INTEGER COMMENT '校验时的文书版本',
    validation_type     VARCHAR(50) NOT NULL COMMENT '校验类型',
    validation_type_name VARCHAR(100) COMMENT '校验类型名称',
    validation_rule     VARCHAR(100) COMMENT '触发校验规则编码',
    rule_level          VARCHAR(20) NOT NULL COMMENT '规则级别 MUST_FIX-强制校验 WARNING-提示校验',
    is_passed           TINYINT NOT NULL COMMENT '是否通过 0-否 1-是',
    error_code          VARCHAR(50) COMMENT '错误代码',
    error_message       VARCHAR(500) COMMENT '错误信息',
    error_location      VARCHAR(200) COMMENT '错误位置',
    error_line_start    INTEGER COMMENT '错误起始行',
    error_line_end      INTEGER COMMENT '错误结束行',
    error_column_start  INTEGER COMMENT '错误起始列',
    error_column_end    INTEGER COMMENT '错误结束列',
    suggestion           VARCHAR(1000) COMMENT '修正建议',
    original_text       VARCHAR(500) COMMENT '原文',
    suggested_text      VARCHAR(500) COMMENT '建议修改文本',
    validated_by         VARCHAR(36) COMMENT '校验人ID',
    validated_by_name   VARCHAR(100) COMMENT '校验人姓名',
    validated_at        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '校验时间',
    is_auto_fixed       TINYINT DEFAULT 0 COMMENT '是否已自动修复',
    is_accepted         TINYINT COMMENT '是否接受提示 NULL-未处理 0-拒绝 1-接受',
    accept_user_id      VARCHAR(36) COMMENT '接受处理人ID',
    accept_user_name    VARCHAR(100) COMMENT '接受处理人姓名',
    accept_reason       VARCHAR(500) COMMENT '接受/拒绝原因',
    accept_time         DATETIME COMMENT '处理时间',
    fixed_content       LONGTEXT COMMENT '修复后的内容',
    fix_time            DATETIME COMMENT '修复时间',
    CONSTRAINT fk_validation_document FOREIGN KEY (document_id) REFERENCES document_info(id) ON DELETE CASCADE
);

COMMENT ON TABLE validation_record IS '文书校验记录表';
CREATE INDEX idx_val_doc_id ON validation_record(document_id);
CREATE INDEX idx_val_type ON validation_record(validation_type);
CREATE INDEX idx_val_level ON validation_record(rule_level);
CREATE INDEX idx_val_passed ON validation_record(is_passed);
CREATE INDEX idx_val_accepted ON validation_record(is_accepted);
CREATE INDEX idx_val_time ON validation_record(validated_at);

-- ============================================
-- 2.6 校验规则配置表
-- ============================================
CREATE TABLE IF NOT EXISTS validation_rule_config (
    id                  VARCHAR(36) PRIMARY KEY,
    rule_code           VARCHAR(100) NOT NULL UNIQUE COMMENT '规则编码',
    rule_name           VARCHAR(200) NOT NULL COMMENT '规则名称',
    rule_description   VARCHAR(500) COMMENT '规则描述',
    validation_type     VARCHAR(50) NOT NULL COMMENT '校验类型',
    validation_type_name VARCHAR(100) COMMENT '校验类型名称',
    rule_level          VARCHAR(20) NOT NULL COMMENT '规则级别 MUST_FIX/WARNING',
    rule_category       VARCHAR(50) COMMENT '规则分类',
    rule_expression     TEXT COMMENT '规则表达式/正则表达式',
    rule_script         TEXT COMMENT '规则脚本(Groovy/JavaScript)',
    rule_params         TEXT COMMENT '规则参数(JSON格式)',
    error_code          VARCHAR(50) COMMENT '错误代码',
    error_template      VARCHAR(500) COMMENT '错误信息模板',
    suggestion_template VARCHAR(1000) COMMENT '建议模板',
    priority            INTEGER DEFAULT 100 COMMENT '优先级 数字越小优先级越高',
    enabled             TINYINT DEFAULT 1 COMMENT '是否启用 0-禁用 1-启用',
    apply_to_types      TEXT COMMENT '适用的文书类型(JSON数组)',
    exclude_types       TEXT COMMENT '排除的文书类型(JSON数组)',
    min_version         INTEGER DEFAULT 1 COMMENT '最低版本要求',
    is_system           TINYINT DEFAULT 0 COMMENT '是否系统内置 0-否 1-是',
    create_time         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time         DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    create_by           VARCHAR(36) COMMENT '创建人',
    update_by           VARCHAR(36) COMMENT '更新人',
    remark              VARCHAR(500) COMMENT '备注',
    CONSTRAINT uk_rule_code UNIQUE (rule_code)
);

COMMENT ON TABLE validation_rule_config IS '校验规则配置表';
CREATE INDEX idx_rule_code ON validation_rule_config(rule_code);
CREATE INDEX idx_rule_type ON validation_rule_config(validation_type);
CREATE INDEX idx_rule_level ON validation_rule_config(rule_level);
CREATE INDEX idx_rule_enabled ON validation_rule_config(enabled);
CREATE INDEX idx_rule_priority ON validation_rule_config(priority);

-- ============================================
-- 2.7 审批流程定义表
-- ============================================
CREATE TABLE IF NOT EXISTS approval_flow_def (
    id                  VARCHAR(36) PRIMARY KEY,
    flow_code           VARCHAR(100) NOT NULL UNIQUE COMMENT '流程编码',
    flow_name           VARCHAR(200) NOT NULL COMMENT '流程名称',
    flow_type           VARCHAR(50) COMMENT '流程类型',
    document_type       VARCHAR(50) COMMENT '适用的文书类型',
    description         VARCHAR(500) COMMENT '流程描述',
    is_active           TINYINT DEFAULT 1 COMMENT '是否激活',
    flow_config         TEXT COMMENT '流程配置(JSON)',
    create_time         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time         DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    create_by           VARCHAR(36),
    CONSTRAINT uk_flow_code UNIQUE (flow_code)
);

COMMENT ON TABLE approval_flow_def IS '审批流程定义表';

-- ============================================
-- 2.8 审批流程实例表
-- ============================================
CREATE TABLE IF NOT EXISTS approval_process (
    id                  VARCHAR(36) PRIMARY KEY,
    document_id         VARCHAR(36) NOT NULL COMMENT '文书ID',
    flow_def_id         VARCHAR(36) COMMENT '流程定义ID',
    process_instance    VARCHAR(100) COMMENT '流程实例ID(外部流程引擎)',
    current_node        VARCHAR(100) COMMENT '当前节点',
    current_node_name   VARCHAR(100) COMMENT '当前节点名称',
    current_approver_id VARCHAR(36) COMMENT '当前审批人ID',
    current_approver_name VARCHAR(100) COMMENT '当前审批人姓名',
    process_status      VARCHAR(20) NOT NULL COMMENT '流程状态',
    process_status_name VARCHAR(50) COMMENT '状态名称',
    submitter_id        VARCHAR(36) COMMENT '提交人ID',
    submitter_name      VARCHAR(100) COMMENT '提交人姓名',
    submit_time         DATETIME COMMENT '提交时间',
    submit_comment      VARCHAR(500) COMMENT '提交说明',
    complete_time       DATETIME COMMENT '完成时间',
    approval_result     VARCHAR(20) COMMENT '审批结果',
    approval_result_name VARCHAR(50) COMMENT '结果名称',
    is_terminated       TINYINT DEFAULT 0 COMMENT '是否终止',
    terminate_reason    VARCHAR(500) COMMENT '终止原因',
    terminate_time      DATETIME COMMENT '终止时间',
    CONSTRAINT fk_process_document FOREIGN KEY (document_id) REFERENCES document_info(id) ON DELETE CASCADE
);

COMMENT ON TABLE approval_process IS '审批流程实例表';
CREATE INDEX idx_proc_doc_id ON approval_process(document_id);
CREATE INDEX idx_proc_status ON approval_process(process_status);
CREATE INDEX idx_proc_submitter ON approval_process(submitter_id);

-- ============================================
-- 2.9 审批记录表
-- ============================================
CREATE TABLE IF NOT EXISTS approval_record (
    id                  VARCHAR(36) PRIMARY KEY,
    process_id          VARCHAR(36) NOT NULL COMMENT '流程实例ID',
    document_id         VARCHAR(36) NOT NULL COMMENT '文书ID',
    node_id             VARCHAR(100) COMMENT '节点ID',
    node_name           VARCHAR(100) NOT NULL COMMENT '节点名称',
    node_order          INTEGER DEFAULT 0 COMMENT '节点顺序',
    approver_id         VARCHAR(36) NOT NULL COMMENT '审批人ID',
    approver_name       VARCHAR(100) COMMENT '审批人姓名',
    approver_role       VARCHAR(50) COMMENT '审批人角色',
    approve_status      VARCHAR(20) NOT NULL COMMENT '审批状态',
    approve_status_name VARCHAR(50) COMMENT '状态名称',
    approve_comment     VARCHAR(500) COMMENT '审批意见',
    approve_time        DATETIME COMMENT '审批时间',
    delegate_from       VARCHAR(36) COMMENT '委托来源',
    delegate_reason     VARCHAR(200) COMMENT '委托原因',
    operate_ip          VARCHAR(50) COMMENT '操作IP',
    create_time         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_record_process FOREIGN KEY (process_id) REFERENCES approval_process(id) ON DELETE CASCADE,
    CONSTRAINT fk_record_document FOREIGN KEY (document_id) REFERENCES document_info(id) ON DELETE CASCADE
);

COMMENT ON TABLE approval_record IS '审批记录表';
CREATE INDEX idx_record_process ON approval_record(process_id);
CREATE INDEX idx_record_doc_id ON approval_record(document_id);
CREATE INDEX idx_record_approver ON approval_record(approver_id);
CREATE INDEX idx_record_time ON approval_record(approve_time);

-- ============================================
-- 2.10 文书附件表
-- ============================================
CREATE TABLE IF NOT EXISTS document_file (
    id                  VARCHAR(36) PRIMARY KEY,
    document_id         VARCHAR(36) NOT NULL COMMENT '文书ID',
    file_name           VARCHAR(200) NOT NULL COMMENT '文件名称',
    file_type           VARCHAR(50) COMMENT '文件类型',
    file_size           BIGINT COMMENT '文件大小(字节)',
    file_path           VARCHAR(500) COMMENT '文件存储路径',
    file_url            VARCHAR(500) COMMENT '文件访问URL',
    storage_type        VARCHAR(20) COMMENT '存储类型 local/minio/oss',
    file_hash           VARCHAR(64) COMMENT '文件哈希',
    file_index          INTEGER COMMENT '文档中的位置索引',
    uploader_id         VARCHAR(36) NOT NULL COMMENT '上传人ID',
    uploader_name       VARCHAR(100) COMMENT '上传人姓名',
    upload_time         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    is_deleted          TINYINT DEFAULT 0 COMMENT '是否删除',
    CONSTRAINT fk_file_document FOREIGN KEY (document_id) REFERENCES document_info(id) ON DELETE CASCADE
);

COMMENT ON TABLE document_file IS '文书附件表';
CREATE INDEX idx_file_doc_id ON document_file(document_id);
CREATE INDEX idx_file_uploader ON document_file(uploader_id);

-- ============================================
-- 2.11 校验规则分组表
-- ============================================
CREATE TABLE IF NOT EXISTS validation_rule_group (
    id                  VARCHAR(36) PRIMARY KEY,
    group_code          VARCHAR(100) NOT NULL UNIQUE COMMENT '分组编码',
    group_name          VARCHAR(200) NOT NULL COMMENT '分组名称',
    group_type          VARCHAR(50) COMMENT '分组类型 validation_type/document_type',
    parent_id           VARCHAR(36) COMMENT '父分组ID',
    sort_order          INTEGER DEFAULT 0 COMMENT '排序号',
    icon                VARCHAR(100) COMMENT '图标',
    color               VARCHAR(20) COMMENT '颜色',
    description         VARCHAR(500) COMMENT '描述',
    enabled             TINYINT DEFAULT 1,
    create_time         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time         DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

COMMENT ON TABLE validation_rule_group IS '校验规则分组表';

-- ============================================
-- 2.12 系统参数配置表
-- ============================================
CREATE TABLE IF NOT EXISTS system_config (
    id                  VARCHAR(36) PRIMARY KEY,
    config_key          VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    config_value        TEXT COMMENT '配置值',
    config_type         VARCHAR(50) COMMENT '配置类型',
    config_name         VARCHAR(200) COMMENT '配置名称',
    description         VARCHAR(500) COMMENT '描述',
    enabled             TINYINT DEFAULT 1,
    sort_order          INTEGER DEFAULT 0,
    create_time         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time         DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    create_by           VARCHAR(36),
    update_by           VARCHAR(36),
    CONSTRAINT uk_config_key UNIQUE (config_key)
);

COMMENT ON TABLE system_config IS '系统参数配置表';

-- ============================================
-- 3. 初始化数据
-- ============================================

-- 3.1 插入文书类型配置
INSERT INTO system_config (id, config_key, config_value, config_type, config_name, description, enabled, sort_order) VALUES
-- 文书类型
('type-001', 'DOC_TYPE_INDICTMENT', 'INDICTMENT', 'DOCUMENT_TYPE', '起诉书', '提起公诉的正式法律文书', 1, 1),
('type-002', 'DOC_TYPE_SUPPLEMENTARY', 'SUPPLEMENTARY_INDICTMENT', 'DOCUMENT_TYPE', '补充起诉书', '对已起诉案件的补充起诉', 1, 2),
('type-003', 'DOC_TYPE_REVIEW_REPORT', 'REVIEW_REPORT', 'DOCUMENT_TYPE', '审查报告', '案件审查过程中形成的报告', 1, 3),
('type-004', 'DOC_TYPE_ARREST_OPINION', 'ARREST_OPINION', 'DOCUMENT_TYPE', '批准逮捕意见书', '批准或决定逮捕的法律文书', 1, 4),
('type-005', 'DOC_TYPE_PROSECUTION_SUGGESTION', 'PROSECUTION_SUGGESTION', 'DOCUMENT_TYPE', '检察建议', '依法向有关部门提出的检察建议', 1, 5),
('type-006', 'DOC_TYPE_PROSECUTION_OPINION', 'PROSECUTION_OPINION', 'DOCUMENT_TYPE', '检察意见', '表达检察机关意见的法律文书', 1, 6),
('type-007', 'DOC_TYPE_LEGAL_OPINION', 'LEGAL_OPINION', 'DOCUMENT_TYPE', '法律意见书', '就案件法律问题出具的专业意见', 1, 7),
('type-008', 'DOC_TYPE_CASE_OPINION', 'CASE_OPINION', 'DOCUMENT_TYPE', '案件处理意见', '对案件处理的综合性意见', 1, 8),
-- 文书状态
('status-001', 'DOC_STATUS_DRAFT', 'DRAFT', 'DOCUMENT_STATUS', '草稿', '文书正在起草中', 1, 1),
('status-002', 'DOC_STATUS_PENDING', 'PENDING_APPROVAL', 'DOCUMENT_STATUS', '待审批', '等待审批', 1, 2),
('status-003', 'DOC_STATUS_APPROVING', 'APPROVING', 'DOCUMENT_STATUS', '审批中', '正在审批流程中', 1, 3),
('status-004', 'DOC_STATUS_APPROVED', 'APPROVED', 'DOCUMENT_STATUS', '已审批', '审批通过', 1, 4),
('status-005', 'DOC_STATUS_REJECTED', 'REJECTED', 'DOCUMENT_STATUS', '已驳回', '审批驳回', 1, 5),
('status-006', 'DOC_STATUS_ARCHIVED', 'ARCHIVED', 'DOCUMENT_STATUS', '已归档', '已归档保存', 1, 6);

-- 3.2 插入校验规则分组
INSERT INTO validation_rule_group (id, group_code, group_name, group_type, sort_order, icon, color, description, enabled) VALUES
('grp-001', 'CONSISTENCY', '内容一致性校验', 'validation_type', 1, 'icon-consistency', '#E6A23C', '检查文书内容的一致性', 1),
('grp-002', 'GRAMMAR_LAW', '语病与法条校验', 'validation_type', 2, 'icon-grammar', '#409EFF', '检查语病和法条引用', 1),
('grp-003', 'FORMAT_TEXT', '格式与文字校验', 'validation_type', 3, 'icon-format', '#67C23A', '检查格式和文字错误', 1),
('grp-004', 'ELEMENT_COMPLETE', '要素完整性校验', 'validation_type', 4, 'icon-element', '#F56C6C', '检查必填要素完整性', 1),
('grp-005', 'PROCEDURE', '程序性事项校验', 'validation_type', 5, 'icon-procedure', '#909399', '检查程序性合规', 1);

-- 3.3 插入校验规则配置
INSERT INTO validation_rule_config (id, rule_code, rule_name, rule_description, validation_type, validation_type_name, rule_level, rule_category, error_code, error_template, suggestion_template, priority, enabled, is_system, create_time) VALUES
-- 内容一致性校验规则
('rule-001', 'CONSIST_001', '案件编号一致性', '检查文书中的案件编号是否与关联案件一致', 'CONSISTENCY', '内容一致性校验', 'MUST_FIX', 'basic', 'E001', '文书中的案件编号[{0}]与关联案件[{1}]不一致', '请将案件编号修改为关联案件的编号: {0}', 10, 1, 1, NOW()),
('rule-002', 'CONSIST_002', '当事人信息一致性', '检查文书中的当事人信息是否与案件当事人一致', 'CONSISTENCY', '内容一致性校验', 'MUST_FIX', 'basic', 'E002', '当事人[{0}]的信息与案件记录不一致', '请核实并修正当事人信息', 20, 1, 1, NOW()),
('rule-003', 'CONSIST_003', '日期逻辑一致性', '检查文书中日期的逻辑关系是否正确', 'CONSISTENCY', '内容一致性校验', 'MUST_FIX', 'basic', 'E003', '日期逻辑错误: {0}', '请检查并修正日期', 30, 1, 1, NOW()),
('rule-004', 'CONSIST_004', '金额数字一致性', '检查文书中的金额数字是否一致', 'CONSISTENCY', '内容一致性校验', 'MUST_FIX', 'advanced', 'E004', '涉案金额[{0}]与案件记录[{1}]不一致', '请核实涉案金额', 40, 1, 1, NOW()),
('rule-005', 'CONSIST_005', '犯罪事实一致性', '检查多份文书中犯罪事实描述是否一致', 'CONSISTENCY', '内容一致性校验', 'MUST_FIX', 'advanced', 'E005', '犯罪事实描述与关联文书不一致', '请核对犯罪事实描述', 50, 1, 1, NOW()),

-- 语病与法条校验规则
('rule-006', 'GRAM_001', '法条引用准确性', '检查法律条文引用是否准确', 'GRAMMAR_LAW', '语病与法条校验', 'MUST_FIX', 'basic', 'E006', '法条引用错误: {0}', '请核实法条引用是否准确', 10, 1, 1, NOW()),
('rule-007', 'GRAM_002', '条文序号正确性', '检查法律条文序号是否正确', 'GRAMMAR_LAW', '语病与法条校验', 'MUST_FIX', 'basic', 'E007', '法条序号[{0}]不存在或已变更', '请使用最新的法条序号', 20, 1, 1, NOW()),
('rule-008', 'GRAM_003', '罪名表述规范性', '检查罪名表述是否符合规范', 'GRAMMAR_LAW', '语病与法条校验', 'MUST_FIX', 'basic', 'E008', '罪名[{0}]表述不规范', '建议使用标准罪名表述', 30, 1, 1, NOW()),
('rule-009', 'GRAM_004', '语句通顺性', '检查语句是否通顺', 'GRAMMAR_LAW', '语病与法条校验', 'WARNING', 'basic', 'W001', '语句不通顺: {0}', '建议修改为: {1}', 40, 1, 1, NOW()),
('rule-010', 'GRAM_005', '法律术语准确性', '检查法律术语使用是否准确', 'GRAMMAR_LAW', '语病与法条校验', 'WARNING', 'advanced', 'W002', '法律术语[{0}]使用不准确', '建议使用专业法律术语', 50, 1, 1, NOW()),

-- 格式与文字校验规则
('rule-011', 'FORMAT_001', '标题格式规范', '检查文书标题格式是否符合规范', 'FORMAT_TEXT', '格式与文字校验', 'MUST_FIX', 'basic', 'E009', '标题格式不符合规范', '请按照标准格式修改标题', 10, 1, 1, NOW()),
('rule-012', 'FORMAT_002', '落款格式规范', '检查落款格式是否正确', 'FORMAT_TEXT', '格式与文字校验', 'MUST_FIX', 'basic', 'E010', '落款格式不正确', '请按照标准格式添加落款', 20, 1, 1, NOW()),
('rule-013', 'FORMAT_003', '错别字检测', '检查是否存在错别字', 'FORMAT_TEXT', '格式与文字校验', 'WARNING', 'basic', 'W003', '疑似错别字: [{0}]', '建议修改为: [{1}]', 30, 1, 1, NOW()),
('rule-014', 'FORMAT_004', '标点符号规范', '检查标点符号使用是否规范', 'FORMAT_TEXT', '格式与文字校验', 'WARNING', 'basic', 'W004', '标点符号使用不规范', '请使用正确的标点符号', 40, 1, 1, NOW()),
('rule-015', 'FORMAT_005', '页码格式规范', '检查页码格式是否正确', 'FORMAT_TEXT', '格式与文字校验', 'WARNING', 'basic', 'W005', '页码格式不正确', '请按照规范格式添加页码', 50, 1, 1, NOW()),

-- 要素完整性校验规则
('rule-016', 'ELEM_001', '起诉书必备要素', '检查起诉书是否包含所有必备要素', 'ELEMENT_COMPLETE', '要素完整性校验', 'MUST_FIX', 'basic', 'E011', '起诉书缺少必要要素: {0}', '请补充完整的必要要素', 10, 1, 1, NOW()),
('rule-017', 'ELEM_002', '审查报告必备要素', '检查审查报告是否包含所有必备要素', 'ELEMENT_COMPLETE', '要素完整性校验', 'MUST_FIX', 'basic', 'E012', '审查报告缺少必要要素: {0}', '请补充完整的必要要素', 20, 1, 1, NOW()),
('rule-018', 'ELEM_003', '权利告知完整性', '检查是否包含必要的权利告知内容', 'ELEMENT_COMPLETE', '要素完整性校验', 'MUST_FIX', 'basic', 'E013', '缺少必要的权利告知内容', '请补充权利告知内容', 30, 1, 1, NOW()),
('rule-019', 'ELEM_004', '证据说明完整性', '检查证据说明是否完整', 'ELEMENT_COMPLETE', '要素完整性校验', 'MUST_FIX', 'advanced', 'E014', '证据说明不完整', '请补充完整的证据说明', 40, 1, 1, NOW()),
('rule-020', 'ELEM_005', '监督事项完整性', '检查监督事项是否完整', 'ELEMENT_COMPLETE', '要素完整性校验', 'MUST_FIX', 'advanced', 'E015', '监督事项不完整', '请补充完整的监督事项', 50, 1, 1, NOW()),

-- 程序性事项校验规则
('rule-021', 'PROC_001', '审批流程完整性', '检查审批流程是否完整', 'PROCEDURE', '程序性事项校验', 'MUST_FIX', 'basic', 'E016', '审批流程不完整', '请完成审批流程', 10, 1, 1, NOW()),
('rule-022', 'PROC_002', '签批权限校验', '检查签批人是否有相应权限', 'PROCEDURE', '程序性事项校验', 'MUST_FIX', 'basic', 'E017', '签批人[{0}]无相应权限', '请更换具有相应权限的签批人', 20, 1, 1, NOW()),
('rule-023', 'PROC_003', '送达时限校验', '检查送达是否在规定时限内', 'PROCEDURE', '程序性事项校验', 'MUST_FIX', 'basic', 'E018', '送达超时: {0}', '请在规定时限内完成送达', 30, 1, 1, NOW()),
('rule-024', 'PROC_004', '未审先发检查', '检查是否存在未审先发情况', 'PROCEDURE', '程序性事项校验', 'MUST_FIX', 'basic', 'E019', '存在未审先发的情况', '请在审批通过后再进行发送', 40, 1, 1, NOW()),
('rule-025', 'PROC_005', '文书编号唯一性', '检查文书编号是否唯一', 'PROCEDURE', '程序性事项校验', 'MUST_FIX', 'basic', 'E020', '文书编号[{0}]已被使用', '请使用新的文书编号', 50, 1, 1, NOW());

-- ============================================
-- 4. 创建视图
-- ============================================

-- 文书统计视图
CREATE OR REPLACE VIEW v_document_statistics AS
SELECT 
    d.document_type,
    d.document_type_name,
    d.status,
    d.status_name,
    COUNT(*) as document_count,
    SUM(CASE WHEN d.is_latest = 1 THEN 1 ELSE 0 END) as latest_count
FROM document_info d
WHERE d.is_deleted = 0
GROUP BY d.document_type, d.document_type_name, d.status, d.status_name;

-- 待处理校验问题视图
CREATE OR REPLACE VIEW v_pending_validation_issues AS
SELECT 
    v.document_id,
    d.document_name,
    d.document_type,
    d.case_id,
    v.validation_type,
    v.rule_level,
    v.error_message,
    v.suggestion,
    v.validated_at,
    COUNT(*) as issue_count
FROM validation_record v
JOIN document_info d ON v.document_id = d.id
WHERE v.is_accepted IS NULL
GROUP BY v.document_id, d.document_name, d.document_type, d.case_id, 
         v.validation_type, v.rule_level, v.error_message, v.suggestion, v.validated_at;

-- ============================================
-- 5. 创建函数和触发器
-- ============================================

-- 自动更新update_time函数
CREATE OR REPLACE FUNCTION update_modified_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.update_time = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- 为需要自动更新时间的表创建触发器
CREATE TRIGGER update_case_info_time BEFORE UPDATE ON case_info
    FOR EACH ROW EXECUTE FUNCTION update_modified_column();

CREATE TRIGGER update_document_info_time BEFORE UPDATE ON document_info
    FOR EACH ROW EXECUTE FUNCTION update_modified_column();

CREATE TRIGGER update_document_version_time BEFORE UPDATE ON document_version
    FOR EACH ROW EXECUTE FUNCTION update_modified_column();

-- 生成UUID的函数
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ============================================
-- 6. 权限设置（PostgreSQL）
-- ============================================
-- GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO lawyer_app;
-- GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO lawyer_app;

-- ============================================
-- 7. 索引优化建议
-- ============================================
-- 对于大数据量场景，建议创建以下组合索引：
-- CREATE INDEX idx_document_case_status ON document_info(case_id, status);
-- CREATE INDEX idx_document_type_status ON document_info(document_type, status);
-- CREATE INDEX idx_validation_doc_level ON validation_record(document_id, rule_level, is_accepted);
-- CREATE INDEX idx_approval_process_status ON approval_process(process_status, submit_time);

-- ============================================
-- 8. 数据清理策略
-- ============================================
-- 建议设置定时任务清理以下数据：
-- 1. 删除超过30天的临时文件
-- 2. 归档超过1年的历史文书版本
-- 3. 清理超过90天的操作日志
