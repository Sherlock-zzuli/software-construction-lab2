@echo off
chcp 936 >nul
cd /d "%~dp0"
if not exist build\classes\calc\app\CalculatorApp.class (
    call compile.bat -batch
    if errorlevel 1 exit /b 1
)
java -Dfile.encoding=UTF-8 -cp build\classes calc.app.CalculatorApp
if errorlevel 1 (
    echo.
    echo The application exited with an error.
    if /i not "%~1"=="-batch" pause
)
