""" Fix database issues """
import pymysql

conn = pymysql.connect(
    host='localhost', port=3306, user='root', password='123456', charset='utf8mb4', db='legal_gov'
)
cursor = conn.cursor()

# Check if sys_user exists
cursor.execute("SHOW TABLES FROM legal_gov LIKE 'sys_user'")
result = cursor.fetchone()
print(f"sys_user table exists: {result is not None}")

if not result:
    # Create sys_user table
    print("Creating sys_user table...")
    cursor.execute("""
    CREATE TABLE IF NOT EXISTS `sys_user` (
        `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
        `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
        `password` VARCHAR(255) NOT NULL COMMENT '密码',
        `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
        `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
        `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
        `role` VARCHAR(20) NOT NULL DEFAULT 'CASE_HANDLER' COMMENT '角色',
        `department` VARCHAR(100) DEFAULT NULL COMMENT '部门名称',
        `department_id` BIGINT DEFAULT NULL COMMENT '部门ID',
        `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像',
        `status` INT DEFAULT 1 COMMENT '状态',
        `position` VARCHAR(50) DEFAULT NULL COMMENT '职位',
        `is_department_head` TINYINT(1) DEFAULT 0 COMMENT '是否部门负责人',
        `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
        `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
        `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
        `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
        PRIMARY KEY (`id`),
        UNIQUE KEY `uk_username` (`username`),
        KEY `idx_department_id` (`department_id`),
        KEY `idx_role` (`role`),
        KEY `idx_status` (`status`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';
    """)
    print("sys_user table created.")

    # Insert test data
    cursor.execute("""
    INSERT INTO `sys_user` (`username`, `password`, `real_name`, `email`, `phone`, `role`, `department`, `department_id`, `position`, `is_department_head`, `status`, `create_time`) VALUES
    ('admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU', '系统管理员', 'admin@legal.com', '13800000001', 'ADMIN', '系统管理部', 1, '系统管理员', true, 1, NOW()),
    ('dept_head1', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU', '张主任', 'zhang@legal.com', '13800000002', 'DEPT_HEAD', '民事审判庭', 2, '庭长', true, 1, NOW()),
    ('handler1', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU', '李法官', 'li@legal.com', '13800000003', 'CASE_HANDLER', '民事审判庭', 2, '法官', false, 1, NOW()),
    ('handler2', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU', '王法官', 'wang@legal.com', '13800000004', 'CASE_HANDLER', '刑事审判庭', 3, '法官', false, 1, NOW()),
    ('handler3', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU', '赵书记', 'zhao@legal.com', '13800000005', 'CASE_HANDLER', '民事审判庭', 2, '书记员', false, 1, NOW());
    """)
    print("Test users inserted.")

conn.commit()
cursor.close()
conn.close()
print("Done.")
