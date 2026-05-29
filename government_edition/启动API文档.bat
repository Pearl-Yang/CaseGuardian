@echo off
chcp 65001 >nul
echo ============================================================
echo   检管家平台 - API在线文档服务器
echo ============================================================
echo.

:: 检查Python是否安装
python --version >nul 2>&1
if errorlevel 1 (
    echo [错误] 未检测到Python，请先安装Python 3.8+
    pause
    exit /b 1
)

:: 检查依赖
echo [1/3] 检查依赖...
python -c "import flask" >nul 2>&1
if errorlevel 1 (
    echo        安装Flask依赖...
    pip install flask flask-cors
)

:: 启动服务器
echo.
echo [2/3] 启动服务器...
echo.
echo 访问地址: http://localhost:5000
echo 按 Ctrl+C 停止服务器
echo.
echo ============================================================
echo.

cd /d "%~dp0"
python flask_api_server.py

pause
