@echo off
echo ========================================
echo   Compiling Order Tracking System...
echo ========================================
cd /d "%~dp0"
javac -d out src\model\*.java src\fsm\*.java src\observer\*.java src\command\*.java src\ui\*.java src\Main.java

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo COMPILATION FAILED! Check the errors above.
    pause
    exit /b 1
)

echo Compilation successful!
echo.
echo ========================================
echo   Launching Application...
echo ========================================
java -cp out Main
pause
