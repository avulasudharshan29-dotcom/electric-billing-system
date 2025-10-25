@echo off
echo Smart Electricity Usage Monitor
echo =============================
echo.

echo Checking if Maven is installed...
mvn --version >nul 2>&1
if %errorlevel% neq 0 (
    echo Maven not found. Please install Maven first.
    pause
    exit /b 1
)

echo.
echo Compiling the project...
mvn clean compile
if %errorlevel% neq 0 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo.
echo Running the application...
mvn exec:java -Dexec.mainClass="Main"

pause
