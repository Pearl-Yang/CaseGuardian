"""
政府版数据库初始化脚本
运行前确保MySQL服务已启动
"""

import pymysql
import os

def execute_sql_file(cursor, filepath):
    """执行SQL文件"""
    print(f"  正在执行: {os.path.basename(filepath)}")
    with open(filepath, 'r', encoding='utf-8') as f:
        sql_content = f.read()

    # 分割SQL语句（以;分隔）
    sql_statements = sql_content.split(';')
    success_count = 0
    total_count = 0

    for statement in sql_statements:
        stmt = statement.strip()
        if stmt and not stmt.startswith('--'):
            total_count += 1
            try:
                cursor.execute(stmt)
                success_count += 1
            except Exception as e:
                print(f"  [ERR] SQL执行失败: {stmt[:80]}")
                print(f"        错误: {e}")

    print(f"  执行完成: {success_count}/{total_count} 条SQL成功")

def init_databases():
    """初始化所有数据库"""
    # 连接MySQL
    conn = pymysql.connect(
        host='localhost',
        port=3306,
        user='root',
        password='123456',
        charset='utf8mb4'
    )
    cursor = conn.cursor()

    print("=" * 60)
    print("开始数据库初始化")
    print("=" * 60)

    # 1. 初始化 legal_gov 数据库
    print("\n[1/2] 初始化 legal_gov 数据库...")
    gov_sql = r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\resources\db\init_case_management.sql"
    execute_sql_file(cursor, gov_sql)
    conn.commit()
    print("[OK] legal_gov 数据库初始化完成")

    # 2. 初始化 legal_card_fill 数据库
    print("\n[2/2] 初始化 legal_card_fill 数据库...")
    cardfill_sql = r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\sql\card_auto_fill_schema.sql"
    execute_sql_file(cursor, cardfill_sql)
    conn.commit()
    print("[OK] legal_card_fill 数据库初始化完成")

    cursor.close()
    conn.close()

    print("\n" + "=" * 60)
    print("所有数据库初始化完成！")
    print("=" * 60)
    print("\n数据库信息:")
    print("  - legal_gov: 案件管理主数据库")
    print("  - legal_card_fill: 案卡自动回填系统数据库")
    print("\n测试账号:")
    print("  - admin / 123456 (系统管理员)")
    print("  - handler1 / 123456 (法官)")
    print("  - handler2 / 123456 (法官)")
    print("=" * 60)

if __name__ == '__main__':
    try:
        import pymysql
    except ImportError:
        print("错误: 请先安装 pymysql: pip install pymysql")
        exit(1)

    init_databases()
