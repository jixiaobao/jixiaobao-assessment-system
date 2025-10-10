@echo off

echo 清理IDE缓存工具 - 适用于若依项目
======================================
echo 

rem 清理常见IDE缓存目录
echo 清理IntelliJ IDEA缓存...
rmdir /s /q .idea 2>nul || echo 未找到.idea目录

echo 清理VS Code缓存...
rmdir /s /q .vscode\.cache 2>nul || echo 未找到VS Code缓存目录
rmdir /s /q .vscode\node_modules 2>nul || echo 未找到VS Code node_modules目录

echo 清理Maven本地缓存...
set M2_HOME=%USERPROFILE%\.m2
if exist "%M2_HOME%\repository" (
    echo 您也可以考虑清理Maven本地仓库缓存，运行以下命令：
    echo mvn dependency:purge-local-repository
) else (
    echo 未找到Maven本地仓库
)

echo 清理完成！请重启您的IDE以刷新索引。
echo 
echo 提示：如果使用IntelliJ IDEA，重启时可以按Shift+Ctrl+A，输入"Invalidate Caches"并选择清理缓存选项。
echo 如果使用Eclipse，重启后选择Project > Clean。

echo 
pause