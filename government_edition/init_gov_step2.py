""" 执行 legal_gov 剩余表的创建 """
import pymysql

conn = pymysql.connect(
    host='localhost', port=3306, user='root', password='123456',
    charset='utf8mb4', db='legal_gov', autocommit=True
)
cursor = conn.cursor()

# 读取SQL文件并执行
with open(r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\resources\db\init_case_management.sql", 'r', encoding='utf-8') as f:
    content = f.read()

# 移除已经执行的部分（sys_user相关）
# 找到 "CREATE TABLE IF NOT EXISTS `case_info`" 开始的内容
start_marker = "CREATE TABLE IF NOT EXISTS `case_info`"
pos = content.find(start_marker)
if pos == -1:
    print("Error: Cannot find case_info table definition")
    exit(1)

remaining_sql = content[pos:]

# 分割并执行SQL语句
sql_statements = remaining_sql.split(';')
success = 0
total = 0

for stmt in sql_statements:
    stmt = stmt.strip()
    if stmt and not stmt.startswith('--'):
        total += 1
        try:
            cursor.execute(stmt)
            success += 1
        except Exception as e:
            # 忽略重复表/索引的错误
            if 'already exists' in str(e) or 'Duplicate' in str(e):
                pass  # 表已存在，忽略
            else:
                print(f"ERR: {stmt[:80]}")
                print(f"     {e}")

conn.commit()
cursor.close()
conn.close()

print(f"\n完成: {success}/{total} 条SQL成功执行")
print("legal_gov 数据库初始化完成！")
