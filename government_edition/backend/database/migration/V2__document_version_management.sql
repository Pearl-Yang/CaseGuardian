-- 案件文档管理表
CREATE TABLE IF NOT EXISTS `case_document` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '文档ID',
    `case_id` BIGINT NOT NULL COMMENT '所属案件ID',
    `document_type` VARCHAR(50) NOT NULL COMMENT '文档类型：起诉状/答辩状/证据/判决书等',
    `document_name` VARCHAR(200) NOT NULL COMMENT '文档名称',
    `current_version` INT DEFAULT 1 COMMENT '当前版本号',
    `status` VARCHAR(20) DEFAULT 'draft' COMMENT '状态：draft/pending/approved',
    `create_user_id` BIGINT COMMENT '创建用户ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX `idx_case_id` (`case_id`),
    INDEX `idx_document_type` (`document_type`),
    INDEX `idx_case_document` (`case_id`, `document_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案件文档主表';

-- 案件文档版本历史表
CREATE TABLE IF NOT EXISTS `case_document_version` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '版本ID',
    `document_id` BIGINT NOT NULL COMMENT '所属文档ID',
    `version_number` INT NOT NULL COMMENT '版本号',
    `content` LONGTEXT COMMENT '文档内容',
    `content_hash` VARCHAR(64) COMMENT '内容哈希值，用于快速判断是否变化',
    `change_summary` TEXT COMMENT '变更摘要说明',
    `change_type` VARCHAR(20) COMMENT '变更类型：create/update/amend/supplement',
    `submit_time` DATETIME NOT NULL COMMENT '提交时间',
    `submit_user_id` BIGINT COMMENT '提交用户ID',
    `submit_user_name` VARCHAR(100) COMMENT '提交用户名',
    `previous_version_id` BIGINT COMMENT '前一个版本ID，用于形成版本链',
    `approve_status` VARCHAR(20) DEFAULT 'approved' COMMENT '审批状态：pending/approved/rejected',
    `approve_comment` TEXT COMMENT '审批意见',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX `idx_document_id` (`document_id`),
    INDEX `idx_version_number` (`version_number`),
    INDEX `idx_submit_time` (`submit_time`),
    UNIQUE KEY `uk_document_version` (`document_id`, `version_number`),
    FOREIGN KEY (`document_id`) REFERENCES `case_document`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案件文档版本历史表';

-- 文档矛盾检测记录表
CREATE TABLE IF NOT EXISTS `document_contradiction` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    `case_id` BIGINT NOT NULL COMMENT '所属案件ID',
    `document_id_1` BIGINT NOT NULL COMMENT '文档1ID',
    `version_id_1` BIGINT NOT NULL COMMENT '文档1版本ID',
    `document_id_2` BIGINT NOT NULL COMMENT '文档2ID',
    `version_id_2` BIGINT NOT NULL COMMENT '文档2版本ID',
    `contradiction_type` VARCHAR(50) COMMENT '矛盾类型：fact/amount/date/party/other',
    `contradiction_content` TEXT COMMENT '矛盾内容描述',
    `contradiction_location_1` VARCHAR(500) COMMENT '矛盾位置1（文档1中的位置）',
    `contradiction_location_2` VARCHAR(500) COMMENT '矛盾位置2（文档2中的位置）',
    `severity` VARCHAR(20) DEFAULT 'warning' COMMENT '严重程度：info/warning/error',
    `status` VARCHAR(20) DEFAULT 'detected' COMMENT '状态：detected/reviewed/resolved/ignored',
    `review_comment` TEXT COMMENT '审核意见',
    `detected_by` VARCHAR(50) COMMENT '检测方式：auto/manual',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '检测时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX `idx_case_id` (`case_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_severity` (`severity`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档矛盾检测记录表';

-- 文档对比历史记录表（保存用户的对比操作）
CREATE TABLE IF NOT EXISTS `document_comparison_history` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    `case_id` BIGINT NOT NULL COMMENT '所属案件ID',
    `document_id` BIGINT NOT NULL COMMENT '文档ID',
    `version_from` INT NOT NULL COMMENT '对比起始版本',
    `version_to` INT NOT NULL COMMENT '对比目标版本',
    `comparison_type` VARCHAR(20) DEFAULT 'sequential' COMMENT '对比类型：sequential（连续版本）/arbitrary（任意版本）',
    `user_id` BIGINT COMMENT '操作用户ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '对比时间',
    INDEX `idx_case_document` (`case_id`, `document_id`),
    INDEX `idx_user_time` (`user_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档对比历史记录表';

-- 案件文档表结构说明：
-- 1. case_document: 主表，记录文档的基本信息和当前版本
-- 2. case_document_version: 版本表，每次修改/提交都创建新版本，保留完整历史
-- 3. document_contradiction: 矛盾记录表，存储自动或手动检测到的文档矛盾
-- 4. document_comparison_history: 对比历史，记录用户的对比操作，便于追溯

-- 示例查询：获取某个案件某个文档的所有版本
-- SELECT * FROM case_document_version 
-- WHERE document_id = ? 
-- ORDER BY version_number DESC, submit_time DESC;

-- 示例查询：检测某个案件中的所有矛盾
-- SELECT dc.*, 
--        cdv1.content AS content_1, 
--        cdv2.content AS content_2
-- FROM document_contradiction dc
-- LEFT JOIN case_document_version cdv1 ON dc.version_id_1 = cdv1.id
-- LEFT JOIN case_document_version cdv2 ON dc.version_id_2 = cdv2.id
-- WHERE dc.case_id = ? AND dc.deleted = 0
-- ORDER BY dc.create_time DESC;
