-- 用户管理表扩展和财物管理表
-- V3__user_management_and_asset.sql

-- ================================
-- 扩展 sys_user 表
-- ================================
ALTER TABLE sys_user
ADD COLUMN IF NOT EXISTS department_id BIGINT COMMENT '部门ID',
ADD COLUMN IF NOT EXISTS position VARCHAR(100) COMMENT '职位',
ADD COLUMN IF NOT EXISTS is_department_head TINYINT(1) DEFAULT 0 COMMENT '是否部门负责人',
ADD COLUMN IF NOT EXISTS last_login_time DATETIME COMMENT '最后登录时间';

-- 添加索引
CREATE INDEX idx_sys_user_department ON sys_user(department);
CREATE INDEX idx_sys_user_role ON sys_user(role);
CREATE INDEX idx_sys_user_department_head ON sys_user(is_department_head);

-- ================================
-- 案件财物信息表
-- ================================
CREATE TABLE IF NOT EXISTS case_asset (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '财物ID',
    case_id BIGINT NOT NULL COMMENT '关联案件ID',
    asset_name VARCHAR(255) NOT NULL COMMENT '财物名称',
    asset_type VARCHAR(50) NOT NULL COMMENT '财物类型：money-资金/property-房产/vehicle-车辆/evidence-证据/other-其他',
    description TEXT COMMENT '财物描述',
    quantity INT DEFAULT 1 COMMENT '数量',
    unit VARCHAR(50) COMMENT '单位',
    estimated_value DECIMAL(15,2) DEFAULT 0 COMMENT '评估价值（元）',
    actual_value DECIMAL(15,2) DEFAULT 0 COMMENT '实际价值（元）',
    status VARCHAR(50) NOT NULL DEFAULT 'frozen' COMMENT '状态：frozen-冻结/seized-扣押/forfeited-没收/returned-返还/other-其他',
    custodian VARCHAR(100) COMMENT '保管人',
    storage_location VARCHAR(255) COMMENT '保管地点',
    seizure_date DATETIME COMMENT '查封/扣押日期',
    release_date DATETIME COMMENT '解封/返还日期',
    remarks TEXT COMMENT '备注',
    create_user_id BIGINT COMMENT '创建用户ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_case_asset_case_id (case_id),
    INDEX idx_case_asset_type (asset_type),
    INDEX idx_case_asset_status (status),
    INDEX idx_case_asset_custodian (custodian),
    INDEX idx_case_asset_release_date (release_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='案件财物信息表';

-- ================================
-- 文书管理表
-- ================================
CREATE TABLE IF NOT EXISTS case_document (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '文档ID',
    case_id BIGINT NOT NULL COMMENT '所属案件ID',
    document_type VARCHAR(50) NOT NULL COMMENT '文档类型：petition-起诉状/response-答辩状/evidence-证据/evidence_list-证据清单/judgment-判决书/trial_record-庭审笔录/mediation-调解协议/appeal-上诉状/other-其他',
    document_name VARCHAR(255) NOT NULL COMMENT '文档名称',
    current_version INT DEFAULT 1 COMMENT '当前版本号',
    status VARCHAR(50) NOT NULL DEFAULT 'draft' COMMENT '状态：draft-草稿/pending-待审批/approved-已审批',
    create_user_id BIGINT COMMENT '创建用户ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_document_case_id (case_id),
    INDEX idx_document_type (document_type),
    INDEX idx_document_status (status),
    INDEX idx_document_create_user (create_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='案件文书表';

-- ================================
-- 文书版本历史表
-- ================================
CREATE TABLE IF NOT EXISTS case_document_version (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '版本ID',
    document_id BIGINT NOT NULL COMMENT '文档ID',
    version INT NOT NULL COMMENT '版本号',
    content TEXT COMMENT '版本内容',
    change_summary VARCHAR(500) COMMENT '变更摘要',
    operator_id BIGINT COMMENT '操作人ID',
    operator_name VARCHAR(100) COMMENT '操作人姓名',
    operation VARCHAR(50) COMMENT '操作类型：create/update/delete/restore',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_version_document_id (document_id),
    INDEX idx_version_number (version)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文书版本历史表';

-- ================================
-- 插入初始用户数据
-- ================================
INSERT INTO sys_user (username, password, real_name, email, phone, role, department, is_department_head, status) VALUES
('admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU8V1qPC.1G', '系统管理员', 'admin@legal.com', '13800138000', 'ADMIN', '技术部', 0, 1),
('dept_head1', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU8V1qPC.1G', '张主任', 'zhang@legal.com', '13800138001', 'DEPT_HEAD', '刑侦部', 1, 1),
('dept_head2', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU8V1qPC.1G', '李主任', 'li@legal.com', '13800138002', 'DEPT_HEAD', '民事部', 1, 1),
('handler1', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU8V1qPC.1G', '王法官', 'wang@legal.com', '13800138003', 'CASE_HANDLER', '刑侦部', 0, 1),
('handler2', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU8V1qPC.1G', '赵法官', 'zhao@legal.com', '13800138004', 'CASE_HANDLER', '民事部', 0, 1),
('handler3', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU8V1qPC.1G', '刘法官', 'liu@legal.com', '13800138005', 'CASE_HANDLER', '行政部', 0, 1),
('supervisor', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU8V1qPC.1G', '周监管', 'zhou@legal.com', '13800138006', 'SUPERVISOR', '监察部', 0, 1);
-- 默认密码均为：123456（BCrypt加密后）

-- ================================
-- 插入测试案件数据
-- ================================
INSERT INTO case_info (case_no, case_name, case_type, parties, facts, status, handler_id) VALUES
('2024-01-001', '张三诉李四合同纠纷', 'civil', '原告：张三，被告：李四', '合同履行争议', 'processing', 4),
('2024-01-002', '王五交通事故案', 'civil', '原告：王五，被告：赵六', '交通事故责任纠纷', 'processing', 5),
('2024-02-001', '陈八诈骗案', 'criminal', '嫌疑人：陈八，受害人：多人', '涉嫌诈骗罪', 'processing', 4),
('2024-02-002', '刘七劳动争议案', 'civil', '申请人：刘七，被申请人：某公司', '劳动争议仲裁', 'pending', 5);
