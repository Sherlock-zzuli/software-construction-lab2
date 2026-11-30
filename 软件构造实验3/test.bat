@echo off
chcp 936 >nul
cd /d "%~dp0"
if not exist build\classes mkdir build\classes
if not exist build\test-classes mkdir build\test-classes
javac -encoding UTF-8 -sourcepath src -d build\classes src\calc\app\CalculatorApp.java
if errorlevel 1 goto fail
javac -encoding UTF-8 -cp "build\classes;lib\junit-4.13.2.jar;lib\hamcrest-core-1.3.jar" -d build\test-classes test\calc\core\*.java
if errorlevel 1 goto fail
java -Dfile.encoding=UTF-8 -cp "build\classes;build\test-classes;lib\junit-4.13.2.jar;lib\hamcrest-core-1.3.jar" org.junit.runner.JUnitCore calc.core.CalculatorEngineTest calc.core.PercentBehaviorTest calc.core.NumberFormatterTest calc.core.MemoryHistoryTest
if errorlevel 1 goto fail
echo.
echo ALL TESTS PASSED.
if /i not "%~1"=="-batch" pause
exit /b 0
:fail
echo.
echo TEST RUN FAILED. Check the output above.
if /i not "%~1"=="-batch" pause
exit /b 1
