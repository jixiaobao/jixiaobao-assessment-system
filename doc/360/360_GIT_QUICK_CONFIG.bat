@echo off
REM 360度绩效考评系统 Git快速配置脚本
REM 此脚本适用于Windows系统，帮助快速完成Git基本配置

echo 欢迎使用360度绩效考评系统Git快速配置脚本

echo.
echo 请输入您的姓名（用于Git提交记录）：
set /p user_name=

echo.
echo 请输入您的邮箱地址（用于Git提交记录）：
set /p user_email=

REM 设置全局用户名和邮箱
git config --global user.name "%user_name%"
git config --global user.email "%user_email%"

REM 配置自动换行处理（Windows系统推荐设置）
git config --global core.autocrlf true

REM 配置忽略文件权限变更
git config --global core.fileMode false

REM 配置Git输出为彩色
git config --global color.ui true

echo.
echo 配置已完成！以下是您的Git配置信息：
git config --list

echo.
echo ========================================================
echo 重要提示：
echo 1. 此脚本仅完成基本配置，如需使用SSH密钥认证，请参考文档
echo 2. 首次使用Git时，建议阅读文档 360_ASSESSMENT_GIT_CONFIG_GUIDE.md
echo 3. 日常使用可参考文档 360_GIT_COMMAND_CHEATSHEET.md
echo ========================================================

echo.
echo 按任意键退出...
pause >nul