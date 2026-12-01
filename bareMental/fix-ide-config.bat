@echo off
echo 正在修复IDE配置问题...
echo.

echo 1. 清理Maven编译缓存...
call mvn clean

echo.
echo 2. 重新编译项目...
call mvn compile

echo.
echo 3. 生成IDE配置文件...
call mvn idea:idea

echo.
echo 4. 刷新Maven依赖...
call mvn dependency:resolve

echo.
echo ========================================
echo 修复完成！请按照以下步骤操作：
echo.
echo 1. 关闭IntelliJ IDEA
echo 2. 重新打开项目
echo 3. 等待索引完成
echo 4. 尝试运行BareMentalApplication.java
echo.
echo 如果仍有问题，请参考 IDE_CONFIG_GUIDE.md
echo ========================================
echo.
pause