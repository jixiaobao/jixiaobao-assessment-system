@echo off

echo 正在查找并停止可能正在运行的Java进程...
taskkill /F /IM java.exe 2>nul || echo 未找到正在运行的Java进程

rem 等待几秒确保进程已终止
ping -n 3 127.0.0.1 >nul

echo 正在清理并重新编译项目...
mvn clean compile -DskipTests

echo 如果编译成功，请重启IDE以刷新索引。
pause