@echo off
chcp 65001 >nul
echo ========================================
echo   AI智能旅游规划平台 - 后端启动脚本
echo ========================================
echo.

echo [1] 检查MySQL服务...
mysql -u root -p123456 -e "SELECT 1" >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] MySQL服务未启动或连接失败!
    echo 请先启动MySQL服务
    pause
    exit /b 1
)
echo [成功] MySQL服务正常

echo.
echo [2] 检查数据库...
mysql -u root -p123456 -e "USE tourism_ai_db" >nul 2>&1
if %errorlevel% neq 0 (
    echo [提示] 数据库不存在,正在初始化...
    Get-Content src\main\resources\init.sql -Encoding UTF8 | mysql -u root -p123456 --default-character-set=utf8mb4
    if %errorlevel% neq 0 (
        echo [错误] 数据库初始化失败!
        pause
        exit /b 1
    )
    echo [成功] 数据库初始化完成
) else (
    echo [成功] 数据库已存在
)

echo.
echo [3] 检查端口8080...
netstat -ano | findstr :8080 >nul 2>&1
if %errorlevel% equ 0 (
    echo [警告] 端口8080已被占用
    echo 正在停止旧进程...
    for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8080') do (
        taskkill /F /PID %%a >nul 2>&1
    )
    timeout /t 2 /nobreak >nul
    echo [成功] 旧进程已停止
) else (
    echo [成功] 端口8080可用
)

echo.
echo [4] 启动Spring Boot应用...
echo ========================================
echo 正在启动,请稍候...
echo ========================================
echo.

cd ai-tourism-backend
call mvn spring-boot:run

pause
