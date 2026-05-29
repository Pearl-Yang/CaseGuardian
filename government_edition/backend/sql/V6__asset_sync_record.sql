-- V6__asset_sync_record.sql
-- 财物同步记录表 - 用于记录承办人财物变更同步到部门负责人和全院的过程

CREATE TABLE IF NOT EXISTS `asset_sync_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `asset_id` BIGINT COMMENT '关联的财物ID',
    `case_id` BIGINT COMMENT '关联的案件ID',
    `case_no` VARCHAR(50) COMMENT '案件编号',
    `case_name` VARCHAR(200) COMMENT '案件名称',
    `department_id` BIGINT COMMENT '部门ID（承办人所在部门）',
    `department_name` VARCHAR(100) COMMENT '部门名称',
    `handler_id` BIGINT COMMENT '承办人ID',
    `handler_name` VARCHAR(50) COMMENT '承办人姓名',
    `sync_scope` VARCHAR(20) DEFAULT 'ALL' COMMENT '同步范围：DEPT-部门级, COURT-全院级, ALL-全部',
    `sync_status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '同步状态：PENDING-待同步, SYNCED-已同步, FAILED-失败',
    `operation_type` VARCHAR(20) COMMENT '操作类型：CREATE, UPDATE, DELETE, CONFIRM',
    `operator_id` BIGINT COMMENT '操作人ID',
    `operator_name` VARCHAR(50) COMMENT '操作人姓名',
    `sync_time` DATETIME COMMENT '同步时间',
    `sync_remarks` VARCHAR(500) COMMENT '同步备注（记录变更详情）',
    `asset_name` VARCHAR(200) COMMENT '财物名称（冗余存储便于查看）',
    `asset_type` VARCHAR(50) COMMENT '财物类型',
    `asset_value` DECIMAL(18,2) COMMENT '财物价值',
    `asset_status` VARCHAR(50) COMMENT '财物状态',
    `statistics_snapshot` TEXT COMMENT '统计数据快照（JSON格式，记录同步时的统计值）',
    `sync_version` INT DEFAULT 1 COMMENT '同步版本号（用于评审时核对）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_case_id` (`case_id`),
    INDEX `idx_department_id` (`department_id`),
    INDEX `idx_handler_id` (`handler_id`),
    INDEX `idx_sync_status` (`sync_status`),
    INDEX `idx_sync_time` (`sync_time`),
    INDEX `idx_asset_id` (`asset_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='财物同步记录表';

-- 添加备注说明
COMMENT ON TABLE `asset_sync_record` IS '财物同步记录表 - 记录财物变更同步到部门负责人和全院的过程，防止评审时信息不一致';

COMMENT ON COLUMN `asset_sync_record`.`sync_scope` IS '同步范围：DEPT-部门级, COURT-全院级, ALL-全部';
COMMENT ON COLUMN `asset_sync_record`.`sync_status` IS '同步状态：PENDING-待同步, SYNCED-已同步, FAILED-失败';
COMMENT ON COLUMN `asset_sync_record`.`operation_type` IS '操作类型：CREATE-创建, UPDATE-更新, DELETE-删除, CONFIRM-确认';
COMMENT ON COLUMN `asset_sync_record`.`sync_version` IS '同步版本号，每次变更递增，用于评审时核对';
