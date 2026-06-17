@echo off
chcp 65001 >nul
echo ========================================
echo   AI智能旅游规划平台 - 一键部署脚本
echo ========================================
echo.

:: 检查Java
echo [1/6] 检查Java环境...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未检测到Java环境，请先安装JDK 1.8
    pause
    exit /b 1
)
echo [成功] Java环境正常

:: 检查Maven
echo [2/6] 检查Maven环境...
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未检测到Maven，请先安装Maven 3.6+
    pause
    exit /b 1
)
echo [成功] Maven环境正常

:: 检查Node.js
echo [3/6] 检查Node.js环境...
node -v >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未检测到Node.js，请先安装Node.js 18+
    pause
    exit /b 1
)
echo [成功] Node.js环境正常

:: 检查MySQL
echo [4/6] 检查MySQL服务...
mysql -u root -p123456 -e "SELECT 1" >nul 2>&1
if %errorlevel% neq 0 (
    echo [警告] MySQL连接失败，请确认:
    echo   1. MySQL服务已启动
    echo   2. 密码是否正确（默认: 123456）
    echo   3. 如需修改密码，请编辑 ai-tourism-backend\src\main\resources\application.yml
    pause
) else (
    echo [成功] MySQL连接正常
)

:: 初始化数据库
echo [5/6] 初始化数据库...
cd ai-tourism-backend
if exist src\main\resources\init.sql (
    echo 正在导入数据库脚本...
    type src\main\resources\init.sql | mysql -u root -p123456 --default-character-set=utf8mb4 tourism_ai_db 2>nul
    if %errorlevel% equ 0 (
        echo [成功] 数据库初始化完成
    ) else (
        echo [警告] 数据库可能已存在，跳过初始化
    )
) else (
    echo [警告] 未找到init.sql文件，跳过数据库初始化
)
cd ..

:: 检查API配置
echo [6/6] 检查API配置...
findstr /C:"sk-test-placeholder" ai-tourism-backend\src\main\resources\application.yml >nul 2>&1
if %errorlevel% equ 0 (
    echo [警告] DeepSeek API Key仍为占位符！
    echo.
    echo 请按以下步骤配置:
    echo 1. 访问 https://platform.deepseek.com/ 获取API Key
    echo 2. 编辑 ai-tourism-backend\src\main\resources\application.yml
    echo 3. 将 deepseek.api-key 替换为你的真实Key
    echo.
    echo 按任意键继续启动（AI功能将不可用）...
    pause >nul
) else (
    echo [成功] API配置已就绪
)

echo.
echo ========================================
echo   环境检查完成！开始启动应用...
echo ========================================
echo.

:: 启动后端
echo [启动] 后端服务（端口8080）...
start "AI Tourism Backend" cmd /k "cd ai-tourism-backend && mvn spring-boot:run"
timeout /t 15 /nobreak >nul

:: 启动前端
echo [启动] 前端服务（端口3000）...
start "AI Tourism Frontend" cmd /k "cd ai-tourism-frontend && npm run serve"

echo.
echo ========================================
echo   应用启动中，请稍候...
echo ========================================
echo.
echo 后端API: http://localhost:8080
echo 前端页面: http://localhost:3000
echo.
echo 提示: 
echo - 两个命令行窗口会分别显示后端和前端日志
echo - 首次启动可能需要几分钟下载依赖
echo - 浏览器会自动打开前端页面
echo.
echo 按任意键查看API测试页面...
pause >nul

:: 打开测试页面
start "" "ai-tourism-backend\src\main\resources\static\index.html"

echo.
echo 部署完成！祝您使用愉快！
pause
