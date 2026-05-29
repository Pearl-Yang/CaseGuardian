@echo off
echo ========================================
echo 开始初始化 legal_card_fill 数据库...
echo ========================================

mysql -u root -p123456 -e "CREATE DATABASE IF NOT EXISTS legal_card_fill DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
cd /d "D:\ProjectSpace\LawyerAssistant\government_edition\backend\sql"
mysql -u root -p123456 legal_card_fill < card_auto_fill_schema.sql

echo.
echo ========================================
echo legal_card_fill 数据库初始化完成！
echo ========================================
