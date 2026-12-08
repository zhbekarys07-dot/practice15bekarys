@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"
set "CATALOG_JAVA=java"
if not defined JAVA_HOME for /d %%J in ("%ProgramFiles%\Java\jdk-*") do if exist "%%~J\bin\java.exe" set "CATALOG_JAVA=%%~J\bin\java.exe"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "CATALOG_JAVA=%JAVA_HOME%\bin\java.exe"
"%CATALOG_JAVA%" -Dfile.encoding=UTF-8 -jar "bin\product-catalog.jar" %*
set "CATALOG_EXIT=%ERRORLEVEL%"
echo.
pause
exit /b %CATALOG_EXIT%
