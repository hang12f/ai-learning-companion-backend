@echo off
echo.
echo [信息] 开始编译AI学习计划模块...
echo.

cd %~dp0

echo [步骤1] 清理项目...
call mvn clean

echo.
echo [步骤2] 编译项目...
call mvn compile

echo.
echo [步骤3] 打包项目...
call mvn package -DskipTests

echo.
if %ERRORLEVEL% EQU 0 (
    echo [成功] AI学习计划模块编译成功！
    echo [信息] 可以使用以下命令启动服务：
    echo [信息] java -jar target/ruoyi-modules-ai-study.jar
) else (
    echo [错误] 编译失败，请检查错误信息
)

echo.
pause