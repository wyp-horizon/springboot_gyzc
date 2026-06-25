@echo off
echo 正在创建notification表...
echo.
echo 请确保MySQL服务正在运行，然后按任意键继续...
pause > nul
echo.

REM 请根据你的实际数据库配置修改下面的参数
set MYSQL_USER=root
set MYSQL_PASSWORD=123456
set MYSQL_DATABASE=charity_db
set SQL_FILE=sql\create_notification_table.sql

echo 执行SQL文件: %SQL_FILE%
mysql -u %MYSQL_USER% -p%MYSQL_PASSWORD% %MYSQL_DATABASE% < %SQL_FILE%

if errorlevel 1 (
    echo.
    echo 执行失败，请检查：
    echo 1. MySQL用户名和密码是否正确
    echo 2. 数据库是否存在
    echo 3. SQL文件路径是否正确
    echo.
) else (
    echo.
    echo notification表创建成功！
    echo.
)

pause
