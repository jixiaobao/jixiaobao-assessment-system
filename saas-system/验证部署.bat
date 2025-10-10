@echo off

:: SaaS系统部署验证脚本
:: 用于自动执行部署验证流程

setlocal enabledelayedexpansion

:: 配置项
set "APP_HOME=d:\RuoYi-Vue-master"
set "SAAS_SYSTEM_HOME=%APP_HOME%\saas-system"
set "LOG_FILE=%APP_HOME%\部署验证日志_%date:~0,4%%date:~5,2%%date:~8,2%_%time:~0,2%%time:~3,2%%time:~6,2%.log"
set "MAVEN_HOME=%MAVEN_HOME%"

:: 初始化日志文件
echo ======================================================== > "%LOG_FILE%"
echo SaaS系统部署验证开始于 %date% %time% >> "%LOG_FILE%"
echo ======================================================== >> "%LOG_FILE%"
echo. >> "%LOG_FILE%"

:: 显示开始信息
echo SaaS系统部署验证开始...
echo 验证日志将保存到: %LOG_FILE%

:: 检查环境
call :check_environment
if errorlevel 1 goto end

:: 执行编译验证
call :verify_compilation
if errorlevel 1 goto end

:: 执行打包验证
call :verify_packaging
if errorlevel 1 goto end

:: 验证配置文件
call :verify_configuration
if errorlevel 1 goto end

:: 生成验证报告
call :generate_validation_report

:summary
echo.
echo ======================================================== 
echo 部署验证完成！
echo 验证结果详情请查看日志文件: %LOG_FILE%
echo. >> "%LOG_FILE%"
echo ======================================================== >> "%LOG_FILE%"
echo SaaS系统部署验证结束于 %date% %time% >> "%LOG_FILE%"
echo ======================================================== >> "%LOG_FILE%"
goto end

:: 检查环境
goto :EOF

:check_environment
echo [1/5] 检查系统环境...
echo [1/5] 检查系统环境... >> "%LOG_FILE%"

:: 检查JDK
echo - 检查JDK...
echo - 检查JDK... >> "%LOG_FILE%"
java -version 2>> "%LOG_FILE%"
if errorlevel 1 (
    echo 错误: 未找到JDK或JDK版本不兼容 >> "%LOG_FILE%"
    echo 错误: 未找到JDK或JDK版本不兼容
    exit /b 1
)

:: 检查Maven
echo - 检查Maven...
echo - 检查Maven... >> "%LOG_FILE%"
mvn -version 2>> "%LOG_FILE%"
if errorlevel 1 (
    echo 错误: 未找到Maven >> "%LOG_FILE%"
    echo 错误: 未找到Maven
    exit /b 1
)

:: 检查MySQL
echo - 检查MySQL连接...
echo - 检查MySQL连接... >> "%LOG_FILE%"
set /p db_host="请输入数据库主机地址 [localhost]: "
if "%db_host%"=="" set "db_host=localhost"
set /p db_port="请输入数据库端口 [3306]: "
if "%db_port%"=="" set "db_port=3306"
set /p db_user="请输入数据库用户名 [root]: "
if "%db_user%"=="" set "db_user=root"
set /p db_pass="请输入数据库密码: "

mysql -h %db_host% -P %db_port% -u %db_user% -p%db_pass% -e "SELECT 1;" >nul 2>> "%LOG_FILE%"
if errorlevel 1 (
    echo 错误: 无法连接到MySQL数据库 >> "%LOG_FILE%"
    echo 错误: 无法连接到MySQL数据库
    exit /b 1
) else (
    echo 成功: MySQL连接正常
    echo 成功: MySQL连接正常 >> "%LOG_FILE%"
)

echo 环境检查完成
return 0

:: 验证编译
goto :EOF

:verify_compilation
echo [2/5] 验证系统编译...
echo [2/5] 验证系统编译... >> "%LOG_FILE%"

cd /d "%SAAS_SYSTEM_HOME%"
mvn clean compile -DskipTests >> "%LOG_FILE%"
if errorlevel 1 (
    echo 错误: 系统编译失败 >> "%LOG_FILE%"
    echo 错误: 系统编译失败
    exit /b 1
) else (
    echo 成功: 系统编译通过
    echo 成功: 系统编译通过 >> "%LOG_FILE%"
)

return 0

:: 验证打包
goto :EOF

:verify_packaging
echo [3/5] 验证系统打包...
echo [3/5] 验证系统打包... >> "%LOG_FILE%"

cd /d "%SAAS_SYSTEM_HOME%"
mvn clean package -DskipTests >> "%LOG_FILE%"
if errorlevel 1 (
    echo 错误: 系统打包失败 >> "%LOG_FILE%"
    echo 错误: 系统打包失败
    exit /b 1
) else (
    echo 成功: 系统打包通过
    echo 成功: 系统打包通过 >> "%LOG_FILE%"
)

return 0

:: 验证配置文件
goto :EOF

:verify_configuration
echo [4/5] 验证配置文件...
echo [4/5] 验证配置文件... >> "%LOG_FILE%"

:: 检查必要的配置文件
set "CONFIG_FILES=%SAAS_SYSTEM_HOME%\src\main\resources\application.yml"
for %%f in (%CONFIG_FILES%) do (
    if not exist "%%f" (
        echo 错误: 配置文件不存在: %%f >> "%LOG_FILE%"
        echo 错误: 配置文件不存在: %%f
        exit /b 1
    ) else (
        echo 成功: 配置文件存在: %%f
        echo 成功: 配置文件存在: %%f >> "%LOG_FILE%"
    )
)

return 0

:: 生成验证报告
goto :EOF

:generate_validation_report
echo [5/5] 生成验证报告...
echo [5/5] 生成验证报告... >> "%LOG_FILE%"

echo. > "%APP_HOME%\部署验证报告_%date:~0,4%%date:~5,2%%date:~8,2%.md"
echo # SaaS系统部署验证报告 >> "%APP_HOME%\部署验证报告_%date:~0,4%%date:~5,2%%date:~8,2%.md"
echo. >> "%APP_HOME%\部署验证报告_%date:~0,4%%date:~5,2%%date:~8,2%.md"
echo 生成时间: %date% %time% >> "%APP_HOME%\部署验证报告_%date:~0,4%%date:~5,2%%date:~8,2%.md"
echo. >> "%APP_HOME%\部署验证报告_%date:~0,4%%date:~5,2%%date:~8,2%.md"
echo ## 验证结果摘要 >> "%APP_HOME%\部署验证报告_%date:~0,4%%date:~5,2%%date:~8,2%.md"
echo. >> "%APP_HOME%\部署验证报告_%date:~0,4%%date:~5,2%%date:~8,2%.md"
echo | 验证项目 | 状态 | 备注 | >> "%APP_HOME%\部署验证报告_%date:~0,4%%date:~5,2%%date:~8,2%.md"
echo |---------|------|------| >> "%APP_HOME%\部署验证报告_%date:~0,4%%date:~5,2%%date:~8,2%.md"
echo | 环境检查 | ✅ 通过 | JDK、Maven、MySQL环境正常 | >> "%APP_HOME%\部署验证报告_%date:~0,4%%date:~5,2%%date:~8,2%.md"
echo | 系统编译 | ✅ 通过 | 编译无错误 | >> "%APP_HOME%\部署验证报告_%date:~0,4%%date:~5,2%%date:~8,2%.md"
echo | 系统打包 | ✅ 通过 | 打包成功 | >> "%APP_HOME%\部署验证报告_%date:~0,4%%date:~5,2%%date:~8,2%.md"
echo | 配置验证 | ✅ 通过 | 配置文件完整 | >> "%APP_HOME%\部署验证报告_%date:~0,4%%date:~5,2%%date:~8,2%.md"
echo. >> "%APP_HOME%\部署验证报告_%date:~0,4%%date:~5,2%%date:~8,2%.md"
echo ## 验证详情 >> "%APP_HOME%\部署验证报告_%date:~0,4%%date:~5,2%%date:~8,2%.md"
echo. >> "%APP_HOME%\部署验证报告_%date:~0,4%%date:~5,2%%date:~8,2%.md"
echo 详细验证日志请参考: %LOG_FILE% >> "%APP_HOME%\部署验证报告_%date:~0,4%%date:~5,2%%date:~8,2%.md"
echo. >> "%APP_HOME%\部署验证报告_%date:~0,4%%date:~5,2%%date:~8,2%.md"
echo ## 部署建议 >> "%APP_HOME%\部署验证报告_%date:~0,4%%date:~5,2%%date:~8,2%.md"
echo. >> "%APP_HOME%\部署验证报告_%date:~0,4%%date:~5,2%%date:~8,2%.md"
echo 根据验证结果，系统环境已准备就绪，可以进行部署。 >> "%APP_HOME%\部署验证报告_%date:~0,4%%date:~5,2%%date:~8,2%.md"

echo 验证报告已生成: %APP_HOME%\部署验证报告_%date:~0,4%%date:~5,2%%date:~8,2%.md
return 0

:end
endlocal
pause