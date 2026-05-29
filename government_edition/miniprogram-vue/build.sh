#!/bin/bash

echo "========================================"
echo "  检管家小程序 - 编译脚本"
echo "========================================"
echo ""

# 检查 Node.js
if ! command -v node &> /dev/null; then
    echo "[错误] 未找到 Node.js，请先安装 Node.js"
    echo "下载地址: https://nodejs.org/"
    exit 1
fi

# 检查依赖
if [ ! -d "node_modules" ]; then
    echo "[提示] 正在安装依赖..."
    npm install
fi

echo ""
echo "========================================"
echo "  选择编译模式"
echo "========================================"
echo "  1. 开发模式 (npm run dev)"
echo "  2. 生产构建 (npm run build)"
echo "  3. 仅安装依赖 (npm install)"
echo "  4. 清理并重新安装"
echo "========================================"
echo ""

read -p "请选择 (1-4): " choice

case $choice in
    1)
        echo ""
        echo "[编译] 正在启动开发模式..."
        npm run dev
        ;;
    2)
        echo ""
        echo "[编译] 正在构建生产版本..."
        npm run build
        echo ""
        echo "[成功] 构建完成！"
        echo "输出目录: dist/build/mp-weixin"
        ;;
    3)
        echo ""
        echo "[安装] 正在安装依赖..."
        npm install
        echo ""
        echo "[成功] 依赖安装完成！"
        ;;
    4)
        echo ""
        echo "[清理] 正在清理..."
        rm -rf node_modules
        rm -rf dist
        echo "[安装] 正在重新安装依赖..."
        npm install
        echo ""
        echo "[成功] 清理并重新安装完成！"
        ;;
    *)
        echo ""
        echo "[错误] 无效的选择"
        ;;
esac
