@echo off
echo.
echo [信息] 启动AI学习计划生成模块。
echo.

cd %~dp0
cd ../ruoyi-modules/ruoyi-modules-ai-study/target

set JAVA_OPTS=-Xms512m -Xmx1024m -XX:MetaspaceSize=128m -XX:MaxMetaspaceSize=512m

java -Dfile.encoding=utf-8 %JAVA_OPTS% -jar ruoyi-modules-ai-study.jar

cd bin
pause