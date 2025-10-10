@echo off

rem ====================================================================
rem 数据迁移工具执行脚本
rem 用于执行租户数据迁移操作
rem ====================================================================

setlocal enabledelayedexpansion

rem 默认配置参数
set "TENANT_ID="
set "SOURCE_DB_URL="
set "SOURCE_DB_USERNAME="
set "SOURCE_DB_PASSWORD="
set "TARGET_DB_URL="
set "TARGET_DB_USERNAME="
set "TARGET_DB_PASSWORD="
set "STRATEGY=default"
set "VALIDATE=true"
set "BACKUP=true"

rem 显示欢迎信息
echo ====================================================================
echo                数据迁移工具 v1.0
echo ====================================================================
echo 支持系统升级和数据迁移，确保数据完整性和迁移安全
echo ====================================================================
echo.

:parse_args
if "%1"=="" goto check_params

if "%1"=="--tenant-id" set "TENANT_ID=%2" && shift && shift && goto parse_args
if "%1"=="-t" set "TENANT_ID=%2" && shift && shift && goto parse_args

if "%1"=="--source-url" set "SOURCE_DB_URL=%2" && shift && shift && goto parse_args
if "%1"=="-su" set "SOURCE_DB_URL=%2" && shift && shift && goto parse_args

if "%1"=="--source-username" set "SOURCE_DB_USERNAME=%2" && shift && shift && goto parse_args
if "%1"=="-suu" set "SOURCE_DB_USERNAME=%2" && shift && shift && goto parse_args

if "%1"=="--source-password" set "SOURCE_DB_PASSWORD=%2" && shift && shift && goto parse_args
if "%1"=="-sup" set "SOURCE_DB_PASSWORD=%2" && shift && shift && goto parse_args

if "%1"=="--target-url" set "TARGET_DB_URL=%2" && shift && shift && goto parse_args
if "%1"=="-tu" set "TARGET_DB_URL=%2" && shift && shift && goto parse_args

if "%1"=="--target-username" set "TARGET_DB_USERNAME=%2" && shift && shift && goto parse_args
if "%1"=="-tuu" set "TARGET_DB_USERNAME=%2" && shift && shift && goto parse_args

if "%1"=="--target-password" set "TARGET_DB_PASSWORD=%2" && shift && shift && goto parse_args
if "%1"=="-tup" set "TARGET_DB_PASSWORD=%2" && shift && shift && goto parse_args

if "%1"=="--strategy" set "STRATEGY=%2" && shift && shift && goto parse_args
if "%1"=="-s" set "STRATEGY=%2" && shift && shift && goto parse_args

if "%1"=="--no-validate" set "VALIDATE=false" && shift && goto parse_args

if "%1"=="--no-backup" set "BACKUP=false" && shift && goto parse_args

if "%1"=="--help" goto show_help
if "%1"=="-h" goto show_help

:show_help
echo 用法: migrate_data.bat [选项]
echo.
echo 必需参数:
echo   --tenant-id, -t           租户ID
echo   --source-url, -su         源数据库URL (例如: jdbc:mysql://localhost:3306/source_db)
echo   --source-username, -suu   源数据库用户名
echo   --source-password, -sup   源数据库密码
echo   --target-url, -tu         目标数据库URL (例如: jdbc:mysql://localhost:3306/target_db)
echo   --target-username, -tuu   目标数据库用户名
echo   --target-password, -tup   目标数据库密码
echo.
echo 可选参数:
echo   --strategy, -s            迁移策略 (default/safe/fast)，默认为default
echo   --no-validate             跳过迁移后的数据验证
 echo   --no-backup               跳过迁移前的数据备份
echo   --help, -h                显示此帮助信息
 echo.
 echo 策略说明:
 echo   default - 默认策略，平衡速度和安全性
 echo   safe    - 安全策略，优先保证数据安全
 echo   fast    - 快速策略，优先保证迁移速度
 echo.
 exit /b 0

:check_params
if "%TENANT_ID%"=="" (
    echo 错误: 缺少租户ID
    echo 请使用 --tenant-id 参数指定
    exit /b 1
)

if "%SOURCE_DB_URL%"=="" (
    echo 错误: 缺少源数据库URL
    echo 请使用 --source-url 参数指定
    exit /b 1
)

if "%SOURCE_DB_USERNAME%"=="" (
    echo 错误: 缺少源数据库用户名
    echo 请使用 --source-username 参数指定
    exit /b 1
)

if "%TARGET_DB_URL%"=="" (
    echo 错误: 缺少目标数据库URL
    echo 请使用 --target-url 参数指定
    exit /b 1
)

if "%TARGET_DB_USERNAME%"=="" (
    echo 错误: 缺少目标数据库用户名
    echo 请使用 --target-username 参数指定
    exit /b 1
)

:confirm_operation
echo 迁移配置摘要:
echo ---------------------------------------------------------------------
echo 租户ID: %TENANT_ID%
echo 源数据库: %SOURCE_DB_URL%
echo 源数据库用户: %SOURCE_DB_USERNAME%
echo 目标数据库: %TARGET_DB_URL%
echo 目标数据库用户: %TARGET_DB_USERNAME%
echo 迁移策略: %STRATEGY%
echo 执行验证: %VALIDATE%
echo 备份数据: %BACKUP%
echo ---------------------------------------------------------------------
echo.
echo 警告: 数据迁移可能会影响生产环境，建议在执行前进行备份!
echo.
set /p "confirm=确认要执行数据迁移吗？(Y/N): "
if /i not "%confirm%"=="y" (
    echo 迁移操作已取消
    exit /b 0
)

:execute_migration
echo ====================================================================
echo 开始执行数据迁移...
echo 时间: %date% %time%
echo ====================================================================

rem 创建临时配置文件
set "CONFIG_FILE=temp_migration_config.properties"
del /q %CONFIG_FILE% 2>nul

echo tenant.id=%TENANT_ID%>>%CONFIG_FILE%
echo source.db.url=%SOURCE_DB_URL%>>%CONFIG_FILE%
echo source.db.username=%SOURCE_DB_USERNAME%>>%CONFIG_FILE%
echo source.db.password=%SOURCE_DB_PASSWORD%>>%CONFIG_FILE%
echo target.db.url=%TARGET_DB_URL%>>%CONFIG_FILE%
echo target.db.username=%TARGET_DB_USERNAME%>>%CONFIG_FILE%
echo target.db.password=%TARGET_DB_PASSWORD%>>%CONFIG_FILE%
echo migration.strategy=%STRATEGY%>>%CONFIG_FILE%
echo perform.validation=%VALIDATE%>>%CONFIG_FILE%
echo backup.before.migration=%BACKUP%>>%CONFIG_FILE%

rem 执行迁移（这里使用Java命令调用迁移服务）
echo 正在启动迁移进程...
echo 请稍候，这可能需要一些时间...

rem 检查是否存在已编译的JAR文件
if exist "target/saas-system.jar" (
    java -jar target/saas-system.jar --migration --config=%CONFIG_FILE%
) else (
    echo 错误: 未找到编译后的JAR文件，请先执行编译命令
    echo 建议: mvn clean package -DskipTests
    exit /b 1
)

rem 检查迁移结果
if %ERRORLEVEL% equ 0 (
    echo ====================================================================
    echo 数据迁移执行成功!
    echo 时间: %date% %time%
    echo ====================================================================
) else (
    echo ====================================================================
    echo 数据迁移执行失败!
    echo 请检查日志获取详细信息
    echo 时间: %date% %time%
    echo ====================================================================
    exit /b 1
)

:cleanup
del /q %CONFIG_FILE% 2>nul
echo 临时文件已清理

echo.
echo 迁移完成，建议查看日志确认迁移结果

exit /b 0