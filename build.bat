@echo off
echo Building PG Management System...

REM Create build directory
if not exist "build" mkdir build

REM Compile Java files
echo Compiling Java source files...
javac -cp "lib/*" -d build src/main/java/com/pgmgmt/main/*.java src/main/java/com/pgmgmt/model/*.java src/main/java/com/pgmgmt/dao/*.java src/main/java/com/pgmgmt/util/*.java src/main/java/com/pgmgmt/view/*.java

if %ERRORLEVEL% EQU 0 (
    echo Compilation successful!
    echo.
    echo To run the application:
    echo 1. Ensure MySQL server is running
    echo 2. Run: run.bat
    echo.
) else (
    echo Compilation failed! Please check the errors above.
    echo Make sure MySQL Connector JAR is in the lib/ folder.
)

pause
