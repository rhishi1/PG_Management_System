@echo off
echo Starting PG Management System...

REM Check if build directory exists
if not exist "build" (
    echo Build directory not found! Please run build.bat first.
    pause
    exit /b 1
)

REM Check if MySQL Connector exists
if not exist "lib/mysql-connector-j-*.jar" (
    echo MySQL Connector JAR not found in lib/ folder!
    echo Please download MySQL Connector/J from:
    echo https://dev.mysql.com/downloads/connector/j/
    echo And place the JAR file in the lib/ folder.
    pause
    exit /b 1
)

REM Run the application
java -cp "lib/*;build" com.pgmgmt.main.PGManagementApp

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo Application encountered an error!
    echo Please check:
    echo 1. MySQL server is running
    echo 2. Database is created using database_setup.sql
    echo 3. Database credentials are correct in DatabaseConfig.java
)

pause
