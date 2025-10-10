@echo off
REM Git自动备份脚本
REM 此脚本用于定期备份项目代码，防止文件丢失

REM 设置中文显示
chcp 65001

REM 保存当前目录
set current_dir=%cd%

REM 切换到脚本所在目录
cd /d %~dp0

REM 切换到项目根目录（上两级目录）
cd ..\..

REM 显示当前状态
echo 正在执行Git备份...
echo 当前分支:
git branch

echo.
echo 检查是否有未提交的更改...
git status

REM 添加所有更改
echo.
echo 添加所有更改...
git add .

REM 提交更改
echo.
echo 提交更改...
git commit -m "自动备份: %date:~0,4%-%date:~5,2%-%date:~8,2% %time:~0,2%:%time:~3,2%:%time:~6,2%"

REM 推送到远程仓库
echo.
echo 推送到远程仓库...
git push origin 非侵入saas开发计划完成版

REM 保存项目根目录路径
set project_root=%cd%

REM 切换回用户原来的目录
cd /d %current_dir%

REM 备份完成提示
echo.
echo 备份完成！
echo 时间: %date:~0,4%-%date:~5,2%-%date:~8,2% %time:~0,2%:%time:~3,2%:%time:~6,2%
echo 项目目录: %project_root%

echo.
echo 按任意键退出...
pause >nul