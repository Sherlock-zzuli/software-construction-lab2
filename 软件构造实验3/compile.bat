@echo off
chcp 936 >nul
cd /d "%~dp0"
if not exist build\classes mkdir build\classes
javac -encoding UTF-8 -sourcepath src -d build\classes src\calc\app\CalculatorApp.java
if errorlevel 1 (
    echo.
    echo COMPILE FAILED. Check the errors above.
    if /i not "%~1"=="-batch" pause
    exit /b 1
)
echo.
echo COMPILE OK: build\classes
if /i not "%~1"=="-batch" pause
exit /b 0
