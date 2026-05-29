@echo off
chcp 65001 >nul
echo ========================================
echo   检管家 - 启动服务
echo ========================================
echo.

echo [1/3] MySQL检查...
netstat -ano | findstr ":3306" | findstr "LISTENING" >nul
if %errorlevel% equ 0 (
    echo   MySQL: 已运行
) else (
    echo   MySQL: 未运行，请先启动MySQL服务
)
echo.

echo [2/3] 启动后端 Spring Boot...
start "SpringBoot-Backend" cmd /k "cd /d D:\ProjectSpace\LawyerAssistant\government_edition\backend && mvn spring-boot:run -DskipTests -Dcheckstyle.skip=true -Dspotbugs.skip=true"
echo   后端启动中，请在新窗口查看...
echo.

echo [3/3] 启动前端 Vite Dev Server...
start "Vue-Frontend" cmd /k "cd /d D:\ProjectSpace\LawyerAssistant\government_edition\web_frontend && npm run dev"
echo   前端启动中，请在新窗口查看...
echo.

echo ========================================
echo   启动命令已执行！
echo ========================================
echo.
echo 后端地址: http://localhost:8080/api
echo 前端地址: http://localhost:5173
echo.
pause
