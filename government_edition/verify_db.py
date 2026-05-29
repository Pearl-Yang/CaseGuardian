""" 验证数据库初始化结果 """
import pymysql

conn = pymysql.connect(host='localhost', port=3306, user='root', password='123456', charset='utf8mb4')
cursor = conn.cursor()

print("=" * 60)
print("数据库初始化验证")
print("=" * 60)

# 查询 legal_gov 的表
cursor.execute("SHOW TABLES FROM legal_gov")
gov_tables = cursor.fetchall()
print(f"\nlegal_gov 数据库 ({len(gov_tables)} 张表):")
for table in gov_tables:
    print(f"  - {table[0]}")

# 查询 legal_card_fill 的表
cursor.execute("SHOW TABLES FROM legal_card_fill")
cardfill_tables = cursor.fetchall()
print(f"\nlegal_card_fill 数据库 ({len(cardfill_tables)} 张表):")
for table in cardfill_tables:
    print(f"  - {table[0]}")

# 验证用户数据
cursor.execute("SELECT username, role, real_name FROM legal_gov.sys_user")
users = cursor.fetchall()
print(f"\nsys_user 表数据 ({len(users)} 条记录):")
for user in users:
    print(f"  - {user[0]} ({user[2]}) - {user[1]}")

cursor.close()
conn.close()
print("\n" + "=" * 60)
print("验证完成！")
print("=" * 60)
