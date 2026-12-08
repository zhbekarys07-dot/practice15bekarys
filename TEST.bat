@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"
call mvn test
set "CATALOG_EXIT=%ERRORLEVEL%"
echo.
pause
exit /b %CATALOG_EXIT%
