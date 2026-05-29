# ============================================
# 检管家 - 数据库初始化脚本
# ============================================

Write-Host "========================================"
Write-Host "开始数据库初始化..."
Write-Host "========================================"

$MYSQL_USER = "root"
$MYSQL_PASSWORD = "123456"
$DB_INIT_PATH = "D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\resources\db"
$SQL_INIT_PATH = "D:\ProjectSpace\LawyerAssistant\government_edition\backend\sql"

# 创建数据库
Write-Host "`n[1/5] 创建数据库..."
& mysql -u $MYSQL_USER -p$MYSQL_PASSWORD -e "CREATE DATABASE IF NOT EXISTS legal_gov DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
& mysql -u $MYSQL_USER -p$MYSQL_PASSWORD -e "CREATE DATABASE IF NOT EXISTS legal_card_fill DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

Write-Host "数据库创建完成！"

# 导入 legal_gov 数据库
Write-Host "`n[2/5] 初始化 legal_gov 数据库..."
$cmd1 = "mysql -u $MYSQL_USER -p$MYSQL_PASSWORD legal_gov"
& cmd.exe /c "echo $(Get-Content '$DB_INIT_PATH\init_case_management.sql' -Raw) | $cmd1"

# 导入 legal_card_fill 数据库
Write-Host "`n[3/5] 初始化 legal_card_fill 数据库..."
$cmd2 = "mysql -u $MYSQL_USER -p$MYSQL_PASSWORD legal_card_fill"
& cmd.exe /c "echo $(Get-Content '$SQL_INIT_PATH\card_auto_fill_schema.sql' -Raw) | $cmd2"

Write-Host "`n========================================"
Write-Host "数据库初始化完成！"
Write-Host "========================================"
Write-Host ""
Write-Host "legal_gov 数据库: 案件管理主数据库"
Write-Host "legal_card_fill 数据库: 案卡自动回填系统"
Write-Host ""
Write-Host "注意: 请确保sys_user表已存在，或手动创建该表！"
Write-Host ""
