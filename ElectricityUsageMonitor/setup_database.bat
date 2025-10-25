@echo off
echo Setting up Electricity Usage Monitor Database
echo ============================================
echo.

echo Please make sure MySQL is running and you have the correct credentials.
echo.

set /p mysql_user="Enter MySQL username (default: root): "
if "%mysql_user%"=="" set mysql_user=root

set /p mysql_password="Enter MySQL password: "

echo.
echo Creating database and table...
mysql -u %mysql_user% -p%mysql_password% < database_setup.sql

if %errorlevel% equ 0 (
    echo.
    echo ✅ Database setup completed successfully!
    echo.
    echo You can now run the application using:
    echo   run.bat
    echo   or
    echo   mvn exec:java -Dexec.mainClass="Main"
) else (
    echo.
    echo ❌ Database setup failed!
    echo Please check your MySQL credentials and try again.
)

echo.
pause
