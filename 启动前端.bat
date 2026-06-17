@echo off
chcp 65001 >nul
echo ========================================
echo     AI智能旅游规划平台 - 前端启动
echo ========================================
echo.

cd /d "%~dp0ai-tourism-frontend"

echo [1/2] 检查Node.js环境...
node --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ 错误：未找到Node.js，请先安装Node.js
    pause
    exit /b 1
)
echo ✅ Node.js环境正常

echo.
echo [2/2] 启动前端开发服务器...
echo.
echo 前端地址：http://localhost:3000
echo 后端地址：http://localhost:8080
echo.
echo 提示：请确保后端已在IDEA中启动
echo.
echo ========================================
echo.

npm run serve

pause
