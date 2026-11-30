@echo off
chcp 936 >nul
title สตั้3 JUnit ฒโสิ
cd /d "%~dp0.."
@echo on
call .\test.bat -batch
@echo off
echo.
echo [JUnit capture finished]
ping -n 180 127.0.0.1 >nul
