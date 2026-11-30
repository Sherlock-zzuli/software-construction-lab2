@echo off
chcp 936 >nul
title สตั้3 Git อฦหอ
cd /d "%~dp0..\..\_lab3_repo"
@echo on
git remote -v
git branch --show-current
git log --oneline -3
git push origin main
@echo off
echo.
echo [Git push capture finished]
ping -n 180 127.0.0.1 >nul
