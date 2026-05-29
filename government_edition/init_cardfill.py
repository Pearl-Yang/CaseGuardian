""" 初始化 legal_card_fill 数据库 """
import pymysql

conn = pymysql.connect(
    host='localhost', port=3306, user='root', password='123456',
    charset='utf8mb4', db='legal_card_fill', autocommit=True
)
cursor = conn.cursor()

with open(r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\sql\card_auto_fill_schema.sql", 'r', encoding='utf-8') as f:
    content = f.read()

# 分割SQL语句
sql_statements = content.split(';')
success = 0
total = 0

for stmt in sql_statements:
    stmt = stmt.strip()
    if stmt and not stmt.startswith('--'):
        # 跳过 DELIMITER 语句
        if stmt.upper().startswith('DELIMITER'):
            continue
        total += 1
        try:
            cursor.execute(stmt)
            success += 1
        except Exception as e:
            # 忽略重复表/索引的错误
            if 'already exists' in str(e) or 'Duplicate' in str(e):
                pass
            else:
                print(f"ERR: {stmt[:80]}")
                print(f"     {e}")

conn.commit()
cursor.close()
conn.close()

print(f"完成: {success}/{total} 条SQL成功执行")
print("legal_card_fill 数据库初始化完成！")
