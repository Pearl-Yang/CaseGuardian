""" 创建 legal_gov 缺失的表 """
import pymysql

conn = pymysql.connect(
    host='localhost', port=3306, user='root', password='123456',
    charset='utf8mb4', db='legal_gov', autocommit=True
)
cursor = conn.cursor()

# 检查哪些表不存在
cursor.execute("SHOW TABLES")
existing = set(t[0] for t in cursor.fetchall())
print(f"现有表: {existing}")

# 需要创建的表及其SQL
tables_to_create = {
    'case_stage': """
        CREATE TABLE IF NOT EXISTS `case_stage` (
            `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
            `case_id` BIGINT NOT NULL COMMENT '案件ID',
            `stage_code` VARCHAR(50) NOT NULL COMMENT '阶段代码',
            `stage_name` VARCHAR(100) NOT NULL COMMENT '阶段名称',
            `case_type` VARCHAR(50) DEFAULT NULL,
            `stage_order` INT NOT NULL COMMENT '阶段序号',
            `start_date` DATE DEFAULT NULL,
            `end_date` DATE DEFAULT NULL,
            `legal_deadline_days` INT DEFAULT NULL,
            `current_node_order` INT DEFAULT 0,
            `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING',
            `remark` TEXT COMMENT '备注',
            `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
            `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
            `deleted` TINYINT DEFAULT 0,
            PRIMARY KEY (`id`),
            KEY `idx_case_id` (`case_id`),
            KEY `idx_stage_code` (`stage_code`),
            KEY `idx_status` (`status`),
            KEY `idx_case_stage` (`case_id`, `stage_code`)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案件流程阶段表';
    """,
    'case_deadline': """
        CREATE TABLE IF NOT EXISTS `case_deadline` (
            `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
            `case_id` BIGINT NOT NULL COMMENT '案件ID',
            `stage_code` VARCHAR(50) DEFAULT NULL,
            `stage_name` VARCHAR(100) DEFAULT NULL,
            `node_order` INT DEFAULT 0,
            `node_name` VARCHAR(100) NOT NULL COMMENT '流程节点名称',
            `legal_deadline_days` INT DEFAULT NULL,
            `deadline_date` DATE DEFAULT NULL,
            `remind_ahead_days` INT DEFAULT 3,
            `first_remind_time` DATETIME DEFAULT NULL,
            `second_remind_time` DATETIME DEFAULT NULL,
            `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING',
            `completed_time` DATETIME DEFAULT NULL,
            `remark` TEXT,
            `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
            `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
            `deleted` TINYINT DEFAULT 0,
            PRIMARY KEY (`id`),
            KEY `idx_case_id` (`case_id`),
            KEY `idx_deadline_date` (`deadline_date`),
            KEY `idx_status` (`status`),
            KEY `idx_stage_code` (`stage_code`)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案件时间期限表';
    """,
    'todo_item': """
        CREATE TABLE IF NOT EXISTS `todo_item` (
            `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
            `title` VARCHAR(255) NOT NULL COMMENT '待办标题',
            `content` TEXT COMMENT '待办内容',
            `case_id` BIGINT DEFAULT NULL COMMENT '关联案件ID',
            `case_no` VARCHAR(50) DEFAULT NULL,
            `case_name` VARCHAR(255) DEFAULT NULL,
            `stage_code` VARCHAR(50) DEFAULT NULL,
            `todo_type` VARCHAR(20) DEFAULT 'GENERAL',
            `priority` VARCHAR(20) DEFAULT 'MEDIUM',
            `due_date` DATE DEFAULT NULL,
            `due_time` DATETIME DEFAULT NULL,
            `remind_time` DATETIME DEFAULT NULL,
            `is_reminded` TINYINT(1) DEFAULT 0,
            `user_id` BIGINT NOT NULL COMMENT '所属用户ID',
            `user_name` VARCHAR(50) DEFAULT NULL,
            `assignee_id` BIGINT DEFAULT NULL,
            `assignee_name` VARCHAR(50) DEFAULT NULL,
            `creator_id` BIGINT DEFAULT NULL,
            `status` VARCHAR(20) NOT NULL DEFAULT 'TODO',
            `completed_time` DATETIME DEFAULT NULL,
            `completion_note` TEXT,
            `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
            `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
            `deleted` TINYINT DEFAULT 0,
            PRIMARY KEY (`id`),
            KEY `idx_user_id` (`user_id`),
            KEY `idx_case_id` (`case_id`),
            KEY `idx_due_date` (`due_date`),
            KEY `idx_status` (`status`),
            KEY `idx_priority` (`priority`),
            KEY `idx_user_status` (`user_id`, `status`),
            KEY `idx_user_due` (`user_id`, `due_date`)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='个人待办事项表';
    """,
    'message_push': """
        CREATE TABLE IF NOT EXISTS `message_push` (
            `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
            `title` VARCHAR(255) NOT NULL COMMENT '消息标题',
            `content` TEXT NOT NULL COMMENT '消息内容',
            `message_type` VARCHAR(50) NOT NULL,
            `case_id` BIGINT DEFAULT NULL,
            `case_no` VARCHAR(50) DEFAULT NULL,
            `priority` VARCHAR(20) DEFAULT 'NORMAL',
            `receiver_id` BIGINT NOT NULL,
            `receiver_name` VARCHAR(50) DEFAULT NULL,
            `send_time` DATETIME DEFAULT NULL,
            `read_time` DATETIME DEFAULT NULL,
            `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING',
            `channel` VARCHAR(20) DEFAULT 'SYSTEM',
            `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
            `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
            `deleted` TINYINT DEFAULT 0,
            PRIMARY KEY (`id`),
            KEY `idx_receiver_id` (`receiver_id`),
            KEY `idx_case_id` (`case_id`),
            KEY `idx_message_type` (`message_type`),
            KEY `idx_status` (`status`),
            KEY `idx_send_time` (`send_time`),
            KEY `idx_receiver_status` (`receiver_id`, `status`),
            KEY `idx_receiver_unread` (`receiver_id`, `read_time`)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息推送记录表';
    """,
    'case_subscription': """
        CREATE TABLE IF NOT EXISTS `case_subscription` (
            `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
            `user_id` BIGINT NOT NULL COMMENT '用户ID',
            `case_id` BIGINT NOT NULL COMMENT '案件ID',
            `subscribe_type` VARCHAR(50) NOT NULL DEFAULT 'ALL',
            `notify_method` VARCHAR(50) DEFAULT 'SYSTEM',
            `enabled` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
            `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
            `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
            `deleted` TINYINT DEFAULT 0,
            PRIMARY KEY (`id`),
            UNIQUE KEY `uk_user_case` (`user_id`, `case_id`),
            KEY `idx_user_id` (`user_id`),
            KEY `idx_case_id` (`case_id`),
            KEY `idx_enabled` (`enabled`)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案件关注订阅表';
    """,
}

created = 0
for table_name, sql in tables_to_create.items():
    if table_name not in existing:
        try:
            cursor.execute(sql)
            print(f"[OK] Created table: {table_name}")
            created += 1
        except Exception as e:
            print(f"[ERR] {table_name}: {e}")
    else:
        print(f"[SKIP] Table already exists: {table_name}")

# 插入测试数据（只插入一次）
if 'message_push' not in existing:
    test_data = """
    INSERT INTO message_push (title, content, message_type, case_id, case_no, priority, receiver_id, receiver_name, send_time, status, channel, create_time) VALUES
    ('案件期限提醒', '案件 2024MS001 的开庭审理节点将在3天后到期', 'DEADLINE_REMIND', 1, '2024MS001', 'HIGH', 3, '李法官', NOW(), 'READ', 'SYSTEM', NOW()),
    ('新案件分配通知', '您有一个新案件待处理：孙某不服行政处罚决定案', 'NEW_CASE', 4, '2024XZ001', 'NORMAL', 3, '李法官', NOW(), 'SENT', 'SYSTEM', NOW()),
    ('案件状态更新', '案件 2024XS001 已进入审查起诉阶段', 'CASE_UPDATE', 3, '2024XS001', 'NORMAL', 4, '王法官', NOW(), 'SENT', 'SYSTEM', NOW()),
    ('系统维护通知', '系统将于本周六凌晨维护', 'SYSTEM_NOTICE', NULL, NULL, 'HIGH', 3, '李法官', NOW(), 'SENT', 'SYSTEM', NOW());

    INSERT INTO case_subscription (user_id, case_id, subscribe_type, notify_method, enabled, create_time) VALUES
    (3, 1, 'ALL', 'SYSTEM', 1, NOW()),
    (3, 2, 'ALL', 'SYSTEM', 1, NOW()),
    (3, 4, 'ALL', 'SYSTEM', 1, NOW()),
    (4, 3, 'ALL', 'SYSTEM', 1, NOW()),
    (5, 1, 'STAGE_UPDATE', 'SYSTEM', 1, NOW()),
    (5, 2, 'STAGE_UPDATE', 'SYSTEM', 1, NOW()),
    (5, 3, 'DEADLINE_REMIND', 'SYSTEM', 1, NOW()),
    (5, 4, 'DEADLINE_REMIND', 'SYSTEM', 1, NOW());
    """
    try:
        cursor.execute(test_data)
        print("[OK] Test data inserted")
    except Exception as e:
        print(f"[ERR] Test data: {e}")

conn.commit()
cursor.close()
conn.close()

print(f"\n创建了 {created} 张新表")
print("legal_gov 数据库初始化完成！")
