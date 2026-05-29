@echo off
chcp 65001 >nul
echo ========================================
echo   青朗法治智慧法治平台 - 安装脚本
echo ========================================
echo.

echo [1/4] 正在设置npm镜像源...
npm config set registry https://registry.npmmirror.com
echo       完成!
echo.

echo [2/4] 正在安装后端依赖 (express, cors, body-parser)...
call npm install express cors body-parser
if %errorlevel% neq 0 (
    echo       安装失败，尝试使用官方源...
    npm config set registry https://registry.npmjs.org
    call npm install express cors body-parser
)
echo.

echo [3/4] 正在安装前端依赖...
call npm install
if %errorlevel% neq 0 (
    echo       前端依赖安装失败，部分功能可能受限
)
echo.

echo [4/4] 检查安装结果...
if exist "node_modules\express" (
    echo       ✓ 后端依赖安装成功
) else (
    echo       ✗ 后端依赖安装失败
)

if exist "node_modules\uni-app" (
    echo       ✓ 前端依赖安装成功
) else (
    echo       ! 前端依赖可能未完全安装
)
echo.

echo ========================================
echo   安装完成!
echo ========================================
echo.
echo 运行命令:
echo   npm run start  - 启动前后端服务
echo   npm run server - 仅启动后端
echo   npm run dev    - 仅启动前端
echo.
pause
