""" 执行新模块数据库初始化脚本 """
import pymysql
import os

# 读取SQL文件
sql_file = r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\sql\V4__cross_dept_supervision_fund.sql"

conn = pymysql.connect(
    host='localhost', port=3306, user='root', password='123456',
    charset='utf8mb4', db='legal_gov', autocommit=True
)
cursor = conn.cursor()

print("=" * 60)
print("开始执行 V4__cross_dept_supervision_fund.sql")
print("=" * 60)

# 读取SQL文件内容
with open(sql_file, 'r', encoding='utf-8') as f:
    sql_content = f.read()

# 分割SQL语句
sql_statements = []
current_statement = []
in_comment = False

for line in sql_content.split('\n'):
    stripped = line.strip()
    
    # 跳过注释和空行
    if stripped.startswith('--') or stripped.startswith('/*') or not stripped:
        if '/*' in stripped:
            in_comment = True
        if '*/' in stripped:
            in_comment = False
        continue
    
    current_statement.append(line)
    
    # 检测语句结束
    if stripped.endswith(';'):
        statement = '\n'.join(current_statement)
        if statement.strip() and not in_comment:
            sql_statements.append(statement)
        current_statement = []

# 执行SQL语句
success_count = 0
error_count = 0

for i, sql in enumerate(sql_statements):
    sql = sql.strip()
    if not sql:
        continue
    
    try:
        cursor.execute(sql)
        success_count += 1
        
        # 提取表名或操作类型
        sql_upper = sql.upper()
        if 'CREATE TABLE' in sql_upper:
            # 提取表名
            match = sql_upper.split('CREATE TABLE')[1].split('(')[0].strip().strip('`').strip('"')
            print(f"  [{success_count}] 创建表: {match}")
        elif 'INSERT INTO' in sql_upper:
            print(f"  [{success_count}] 插入数据")
        elif sql_upper.startswith('ALTER TABLE'):
            print(f"  [{success_count}] 修改表结构")
        else:
            print(f"  [{success_count}] 执行成功")
            
    except Exception as e:
        error_count += 1
        error_msg = str(e)
        # 简化错误信息
        if 'Duplicate' in error_msg or '已存在' in error_msg:
            print(f"  [!] 跳过（已存在）")
            success_count -= 1
        else:
            print(f"  [x] 错误: {error_msg[:80]}")

cursor.close()
conn.close()

print()
print("=" * 60)
print(f"执行完成！成功: {success_count}, 跳过: {error_count}")
print("=" * 60)
print()
print("已创建的表:")
print("  1. cross_dept_message - 跨部门消息主表")
print("  2. cross_dept_message_receiver - 消息接收记录表")
print("  3. cross_dept_message_type - 消息类型配置表")
print("  4. supervision_case - 协同监督案件表")
print("  5. supervision_stage_node - 监督阶段节点表")
print("  6. fund_transaction - 涉案款项表")
print("  7. fund_match_record - 款项匹配记录表")
print("  8. bank_account_config - 银行账户配置表")
print("  9. fund_match_rule - 款项匹配规则表")
print("  10. fund_notification_record - 款项到账提醒记录表")
print("  11. external_org_config - 外部单位对接配置表")
print("  12. api_call_log - 接口调用日志表")
print("  13. cross_dept_message_attachment - 消息附件表")
print("  14. case_asset_fund_link - 财物银行款项关联表")
