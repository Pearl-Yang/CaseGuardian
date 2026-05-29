-- ============================================================
-- 涉案财物清单数据库表结构
-- 适用于：民事查封/扣押/冻结、刑事涉案财物、行政罚没及执行保管
-- 版本：v1.0
-- 创建时间：2026-04-17
-- ============================================================

-- ----------------------------
-- 1. 涉案财物清单主表
-- ----------------------------
DROP TABLE IF EXISTS `property_inventory`;
CREATE TABLE `property_inventory` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '清单ID',
    `inventory_no` VARCHAR(50) NOT NULL COMMENT '清单编号（业务编号）',
    `type` TINYINT NOT NULL DEFAULT 1 COMMENT '清单类型：1-查封扣押清单 2-保管清单 3-处置清单',
    `case_no` VARCHAR(50) DEFAULT NULL COMMENT '案件编号',
    `case_type` VARCHAR(20) DEFAULT NULL COMMENT '案件类型：民事/刑事/行政/执行',
    `party_name` VARCHAR(100) DEFAULT NULL COMMENT '当事人/被告人/持有人',
    `right_holder` VARCHAR(100) DEFAULT NULL COMMENT '权利人/被害人或权利承受人',
    `case_cause` VARCHAR(200) DEFAULT NULL COMMENT '案由',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '清单状态：0-草稿 1-已确认 2-已归档 3-已作废',
    `remark` TEXT DEFAULT NULL COMMENT '备注',
    `create_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0-未删除 1-已删除',
    `version` INT NOT NULL DEFAULT 1 COMMENT '版本号（乐观锁）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_inventory_no` (`inventory_no`),
    KEY `idx_case_no` (`case_no`),
    KEY `idx_type_status` (`type`, `status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='涉案财物清单主表';

-- ----------------------------
-- 2. 涉案财物清单明细表
-- ----------------------------
DROP TABLE IF EXISTS `inventory_item`;
CREATE TABLE `inventory_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '明细ID',
    `inventory_id` BIGINT NOT NULL COMMENT '关联的清单ID',
    `item_no` INT NOT NULL COMMENT '序号（清单中的编号）',
    `property_name` VARCHAR(100) DEFAULT NULL COMMENT '财物名称',
    `specification` VARCHAR(200) DEFAULT NULL COMMENT '规格型号/特征描述',
    `quantity` VARCHAR(50) DEFAULT NULL COMMENT '数量/数额',
    `unit` VARCHAR(20) DEFAULT NULL COMMENT '单位',
    `owner` VARCHAR(100) DEFAULT NULL COMMENT '权属人/所有人',
    `acquire_method` VARCHAR(20) DEFAULT NULL COMMENT '取得方式：查封/扣押/冻结/追缴/提交/代管',
    `identifier` VARCHAR(100) DEFAULT NULL COMMENT '唯一识别码：SN/IMEI/证号/车架号/账号等',
    `status_remark` VARCHAR(500) DEFAULT NULL COMMENT '状态/瑕疵/权利负担等备注',
    
    -- 保管清单专用字段
    `keep_status` VARCHAR(20) DEFAULT NULL COMMENT '保管状态：扣押/封存/代管',
    `acquire_time` DATETIME DEFAULT NULL COMMENT '取得时间',
    `storage_location` VARCHAR(200) DEFAULT NULL COMMENT '保管地点',
    
    -- 处置清单专用字段
    `ownership_nature` VARCHAR(30) DEFAULT NULL COMMENT '权属性质：赃款/赃物/合法财产',
    `disposal_status` VARCHAR(20) DEFAULT NULL COMMENT '处置状态：追缴/罚没/发还/扣押/拍卖',
    `disposal_basis` VARCHAR(50) DEFAULT NULL COMMENT '处置依据文书编号',
    `disposal_result` VARCHAR(200) DEFAULT NULL COMMENT '处置结果：金额/去向/返还对象',
    `disposal_amount` DECIMAL(15,2) DEFAULT NULL COMMENT '处置金额',
    
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `version` INT NOT NULL DEFAULT 1 COMMENT '版本号',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_inventory_id` (`inventory_id`),
    KEY `idx_item_no` (`item_no`),
    KEY `idx_property_name` (`property_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='涉案财物清单明细表';

-- ----------------------------
-- 3. 初始化测试数据
-- ----------------------------

-- 测试清单1：查封扣押清单（民事）
INSERT INTO `property_inventory` (`id`, `inventory_no`, `type`, `case_no`, `case_type`, `party_name`, `right_holder`, `case_cause`, `status`, `create_time`, `deleted`, `version`)
VALUES (1, 'QWCW-202604-001ABC', 1, '(2024)沪民初1234号', '民事', '上海某某贸易公司', '李某某', '买卖合同纠纷', 0, NOW(), 0, 1);

INSERT INTO `inventory_item` (`inventory_id`, `item_no`, `property_name`, `specification`, `quantity`, `unit`, `owner`, `acquire_method`, `identifier`, `status_remark`, `create_time`, `deleted`, `version`)
VALUES
(1, 1, '奥迪A6轿车', '2022款 45 TFSI 豪华致雅型', '1', '辆', '上海某某贸易公司', '查封', 'LFV3A24G3N3123456', '车架号：LFV3A24G3N3123456，发动机号：123456', NOW(), 0, 1),
(1, 2, '苹果MacBook Pro', '14英寸 M2 Pro芯片 16+512G', '1', '台', '上海某某贸易公司', '查封', 'C02X1234ABCD', '序列号：C02X1234ABCD，轻微使用痕迹', NOW(), 0, 1),
(1, 3, '银行存款', '中国工商银行定期存款', '500000', '元', '上海某某贸易公司', '冻结', 'ICBC-6217****8888', '工商银行账户(尾号8888)，冻结期限至2024-12-31', NOW(), 0, 1);

-- 测试清单2：保管清单（刑事）
INSERT INTO `property_inventory` (`id`, `inventory_no`, `type`, `case_no`, `case_type`, `party_name`, `right_holder`, `case_cause`, `status`, `create_time`, `deleted`, `version`)
VALUES (2, 'QWCW-202604-002DEF', 2, '(2024)京刑初5678号', '刑事', '被告人张某某', '被害人王某某', '盗窃罪', 1, NOW(), 0, 1);

INSERT INTO `inventory_item` (`inventory_id`, `item_no`, `property_name`, `specification`, `quantity`, `unit`, `owner`, `acquire_method`, `identifier`, `keep_status`, `acquire_time`, `status_remark`, `create_time`, `deleted`, `version`)
VALUES
(2, 1, '居民身份证', '中华人民共和国居民身份证', '1', '张', '张某某', '扣押', '110101199001011234', '封存', '2024-03-15 10:30:00', '证件完好，已封存于证物柜A-01', NOW(), 0, 1),
(2, 2, '华为手机', 'Mate 50 Pro 256GB 曜金黑', '1', '部', '张某某', '扣押', '865123045678901', '代管', '2024-03-15 10:35:00', 'IMEI：865123045678901，功能正常', NOW(), 0, 1);

-- 测试清单3：处置清单（刑事追缴）
INSERT INTO `property_inventory` (`id`, `inventory_no`, `type`, `case_no`, `case_type`, `party_name`, `right_holder`, `case_cause`, `status`, `create_time`, `deleted`, `version`)
VALUES (3, 'QWCW-202604-003GHI', 3, '(2024)浙刑初9012号', '刑事', '被告人李某', '被害单位杭州某某公司', '诈骗罪', 1, NOW(), 0, 1);

INSERT INTO `inventory_item` (`inventory_id`, `item_no`, `property_name`, `specification`, `quantity`, `unit`, `owner`, `ownership_nature`, `disposal_status`, `disposal_basis`, `disposal_result`, `disposal_amount`, `create_time`, `deleted`, `version`)
VALUES
(3, 1, '涉案赃款', '人民币现金', '280000', '元', '李某', '赃款', '追缴', '(2024)浙刑初9012号判决书', '已全额追缴，上缴国库', 280000.00, NOW(), 0, 1),
(3, 2, '劳力士手表', '日志型系列 126333G 41mm', '1', '块', '李某', '赃物', '发还', '(2024)浙刑初9012号判决书', '已发还被害人杭州某某公司', NULL, NOW(), 0, 1);

-- ----------------------------
-- 4. 视图定义（便于查询）
-- ----------------------------

-- 财物清单完整视图（包含明细数量）
CREATE OR REPLACE VIEW `v_inventory_with_count` AS
SELECT 
    pi.*,
    COUNT(ii.id) AS item_count,
    SUM(CASE WHEN pi.type = 3 THEN CAST(ii.disposal_amount AS SIGNED) ELSE 0 END) AS total_disposal_amount
FROM `property_inventory` pi
LEFT JOIN `inventory_item` ii ON pi.id = ii.inventory_id AND ii.deleted = 0
WHERE pi.deleted = 0
GROUP BY pi.id;

-- 处置状态统计视图
CREATE OR REPLACE VIEW `v_disposal_statistics` AS
SELECT 
    pi.case_no,
    pi.party_name,
    ii.property_name,
    ii.ownership_nature,
    ii.disposal_status,
    ii.disposal_amount,
    ii.disposal_result
FROM `property_inventory` pi
INNER JOIN `inventory_item` ii ON pi.id = ii.inventory_id AND ii.deleted = 0
WHERE pi.type = 3 AND pi.deleted = 0;

-- ============================================================
-- 使用说明：
-- 1. 执行脚本前请先创建数据库：CREATE DATABASE legal_uni CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- 2. 执行脚本：source init_property_inventory.sql
-- 3. 测试API接口：
--    - 创建清单：POST /api/property-inventory/create?type=1&caseNo=xxx&caseType=民事
--    - 查询清单：GET /api/property-inventory/{id}
--    - AI识别：POST /api/property-inventory/ai/recognize
-- ============================================================
