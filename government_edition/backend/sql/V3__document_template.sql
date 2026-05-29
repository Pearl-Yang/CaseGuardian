-- 文书模板表
-- 用于存储可复用的文书模板，支持模板变量替换

CREATE TABLE IF NOT EXISTS `document_template` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `template_code` VARCHAR(100) NOT NULL COMMENT '模板代码（唯一标识）',
    `template_name` VARCHAR(200) NOT NULL COMMENT '模板名称',
    `template_type` VARCHAR(50) NOT NULL COMMENT '模板类型：INDICTMENT-起诉书，DECISION-不起诉决定书，OPINION-起诉意见书，RULING-裁定书，APPEAL-上诉状，RESPONSE-答辩状，REVIEW-审查报告，ARREST-批准逮捕决定书，OTHER-其他',
    `description` TEXT COMMENT '模板描述',
    `content` LONGTEXT COMMENT '模板内容（支持{{变量名}}占位符）',
    `variables` TEXT COMMENT '变量定义（JSON格式）',
    `category` VARCHAR(100) COMMENT '模板分类',
    `sort_order` INT DEFAULT 0 COMMENT '排序顺序',
    `status` VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE-启用，INACTIVE-停用，DRAFT-草稿',
    `version` INT DEFAULT 1 COMMENT '版本号',
    `is_default` TINYINT(1) DEFAULT 0 COMMENT '是否默认模板',
    `create_user_id` BIGINT COMMENT '创建用户ID',
    `create_user_name` VARCHAR(100) COMMENT '创建用户姓名',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_template_code` (`template_code`),
    KEY `idx_template_type` (`template_type`),
    KEY `idx_status` (`status`),
    KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文书模板表';

-- 模板类型说明：
-- INDICTMENT - 刑事起诉书（检察机关使用）
-- DECISION - 不起诉决定书
-- OPINION - 起诉意见书（公安机关使用）
-- RULING - 裁定书
-- APPEAL - 上诉状
-- RESPONSE - 答辩状
-- REVIEW - 审查报告
-- ARREST - 批准逮捕决定书
-- OTHER - 其他文书

-- ============================================
-- 文书矛盾表添加detail字段
-- ============================================
ALTER TABLE `document_contradiction` 
ADD COLUMN `detail` TEXT COMMENT '矛盾详情描述' AFTER `contradiction_content`;

-- ============================================
-- 证据矛盾表（新增）
-- ============================================
CREATE TABLE IF NOT EXISTS `evidence_contradiction` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `case_id` BIGINT NOT NULL COMMENT '案件ID',
    `document_id` BIGINT COMMENT '文书ID',
    `evidence_type` VARCHAR(50) COMMENT '证据类型',
    `evidence_description` TEXT COMMENT '证据描述',
    `contradiction_type` VARCHAR(50) COMMENT '矛盾类型：content-内容矛盾，logic-逻辑矛盾，fact-事实矛盾',
    `contradiction_content` TEXT COMMENT '矛盾内容',
    `severity` VARCHAR(20) DEFAULT 'warning' COMMENT '严重程度：info-提示，warning-警告，error-错误',
    `status` VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending-待处理，reviewed-已审查，resolved-已解决',
    `review_comment` TEXT COMMENT '审查意见',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_case_id` (`case_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='证据矛盾表';

-- ============================================
-- 文书版本对比历史表（增强版）
-- ============================================
CREATE TABLE IF NOT EXISTS `document_version_comparison` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `document_id` BIGINT NOT NULL COMMENT '文书ID',
    `version_from` INT NOT NULL COMMENT '源版本号',
    `version_to` INT NOT NULL COMMENT '目标版本号',
    `comparison_type` VARCHAR(20) COMMENT '对比类型：sequential-顺序对比，arbitrary-任意版本对比',
    `change_summary` TEXT COMMENT '变更摘要',
    `risk_level` INT DEFAULT 0 COMMENT '风险等级：0-低，1-中，2-高',
    `risk_warnings` TEXT COMMENT '风险警告（JSON格式）',
    `key_elements_changed` TEXT COMMENT '关键要素变更（JSON格式）',
    `statistics` TEXT COMMENT '对比统计（JSON格式）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_document_id` (`document_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文书版本对比历史表';

-- ============================================
-- 文书模板使用记录表
-- ============================================
CREATE TABLE IF NOT EXISTS `document_template_usage` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `template_id` BIGINT NOT NULL COMMENT '模板ID',
    `case_id` BIGINT COMMENT '关联案件ID',
    `document_id` BIGINT COMMENT '生成的文书ID',
    `used_by` BIGINT COMMENT '使用人ID',
    `used_by_name` VARCHAR(100) COMMENT '使用人姓名',
    `variables_snapshot` TEXT COMMENT '使用的变量快照（JSON格式）',
    `generate_status` VARCHAR(20) DEFAULT 'success' COMMENT '生成状态：success-成功，failed-失败',
    `error_message` TEXT COMMENT '错误信息',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '使用时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_template_id` (`template_id`),
    KEY `idx_case_id` (`case_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文书模板使用记录表';
