@echo off
chcp 65001 >nul
echo ========================================
echo   检管家小程序 - 编译脚本
echo ========================================
echo.

:: 检查 Node.js
where node >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未找到 Node.js，请先安装 Node.js
    echo 下载地址: https://nodejs.org/
    pause
    exit /b 1
)

:: 检查依赖
if not exist "node_modules" (
    echo [提示] 正在安装依赖...
    call npm install
)

echo.
echo ========================================
echo   选择编译模式
echo ========================================
echo   1. 开发模式 (npm run dev)
echo   2. 生产构建 (npm run build)
echo   3. 仅安装依赖 (npm install)
echo   4. 清理并重新安装
echo ========================================
echo.

set /p choice=请选择 (1-4):

if "%choice%"=="1" (
    echo.
    echo [编译] 正在启动开发模式...
    call npm run dev
) else if "%choice%"=="2" (
    echo.
    echo [编译] 正在构建生产版本...
    call npm run build
    echo.
    echo [成功] 构建完成！
    echo 输出目录: dist\build\mp-weixin
) else if "%choice%"=="3" (
    echo.
    echo [安装] 正在安装依赖...
    call npm install
    echo.
    echo [成功] 依赖安装完成！
) else if "%choice%"=="4" (
    echo.
    echo [清理] 正在清理 node_modules...
    if exist "node_modules" rmdir /s /q node_modules
    if exist "dist" rmdir /s /q dist
    echo [安装] 正在重新安装依赖...
    call npm install
    echo.
    echo [成功] 清理并重新安装完成！
) else (
    echo.
    echo [错误] 无效的选择
)

echo.
pause
