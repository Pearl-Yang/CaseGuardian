@echo off
echo ========================================
echo 开始初始化 legal_gov 数据库...
echo ========================================

mysql -u root -p123456 -e "CREATE DATABASE IF NOT EXISTS legal_gov DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
mysql -u root -p123456 legal_gov < init_case_management.sql

echo.
echo ========================================
echo legal_gov 数据库初始化完成！
echo ========================================
