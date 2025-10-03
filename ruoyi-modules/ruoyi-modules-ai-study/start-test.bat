@echo off
echo.
echo [信息] 启动AI学习计划模块测试...
echo.

cd %~dp0

echo [步骤1] 编译项目...
call mvn clean compile
if %ERRORLEVEL% NEQ 0 (
    echo [错误] 编译失败！
    pause
    exit /b 1
)

echo.
echo [步骤2] 打包项目...
call mvn package -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo [错误] 打包失败！
    pause
    exit /b 1
)

echo.
echo [步骤3] 启动服务...
echo [提示] 请确保以下服务已启动：
echo [提示] - Nacos (8848)
echo [提示] - MySQL (3306)
echo [提示] - Redis (6379)
echo [提示] - 网关服务 (8081)
echo.

set JAVA_OPTS=-Xms512m -Xmx1024m -XX:MetaspaceSize=128m -XX:MaxMetaspaceSize=512m

echo [信息] 启动AI学习计划模块 (端口9209)...
java -Dfile.encoding=utf-8 %JAVA_OPTS% -jar target/ruoyi-modules-ai-study.jar

pause