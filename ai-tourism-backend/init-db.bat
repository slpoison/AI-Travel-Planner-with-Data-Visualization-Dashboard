@echo off
echo 正在初始化数据库...

REM 执行SQL脚本
mysql -u root -p123456 < "%~dp0src\main\resources\init.sql"

if %errorlevel% equ 0 (
    echo 数据库初始化成功！
) else (
    echo 数据库初始化失败！
    echo 请确保MySQL服务已启动，并且数据库用户配置正确。
)

pause
