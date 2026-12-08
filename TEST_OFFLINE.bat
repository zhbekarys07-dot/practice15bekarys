@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"
set "CATALOG_JAVA=java"
set "CATALOG_JAVAC=javac"
if not defined JAVA_HOME for /d %%J in ("%ProgramFiles%\Java\jdk-*") do if exist "%%~J\bin\java.exe" set "CATALOG_JAVA=%%~J\bin\java.exe"
if not defined JAVA_HOME for /d %%J in ("%ProgramFiles%\Java\jdk-*") do if exist "%%~J\bin\javac.exe" set "CATALOG_JAVAC=%%~J\bin\javac.exe"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "CATALOG_JAVA=%JAVA_HOME%\bin\java.exe"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "CATALOG_JAVAC=%JAVA_HOME%\bin\javac.exe"
if not exist "target\classes" mkdir "target\classes"
if not exist "target\test-classes" mkdir "target\test-classes"
set "CATALOG_MAIN=src/main/java/kz/practice15/catalog"
set "CATALOG_TEST=src/test/java/kz/practice15/catalog"
"%CATALOG_JAVAC%" --release 17 -encoding UTF-8 -d "target\classes" "%CATALOG_MAIN%/Product.java" "%CATALOG_MAIN%/ProductService.java" "%CATALOG_MAIN%/CsvStorage.java" "%CATALOG_MAIN%/Main.java"
if errorlevel 1 goto failure
"%CATALOG_JAVAC%" --release 17 -encoding UTF-8 -cp "target\classes;tools\junit\*" -d "target\test-classes" "%CATALOG_TEST%/ProductTest.java" "%CATALOG_TEST%/ProductServiceTest.java" "%CATALOG_TEST%/CsvStorageTest.java" "%CATALOG_TEST%/MainTest.java" "tools/OfflineJunitRunner.java"
if errorlevel 1 goto failure
"%CATALOG_JAVA%" -Dfile.encoding=UTF-8 -cp "target\classes;target\test-classes;tools\junit\*" OfflineJunitRunner
set "CATALOG_EXIT=%ERRORLEVEL%"
echo.
pause
exit /b %CATALOG_EXIT%
:failure
echo Compilation failed. Use JDK 17 or newer.
pause
exit /b 1
