@echo off
REM =============================================================
REM build_and_zip.bat  —  Build and package CGPA Calculator
REM Compatible with Windows
REM Usage: Double-click or run from Command Prompt
REM =============================================================

setlocal EnableDelayedExpansion

set "PROJECT_DIR=%~dp0"
set "SRC_DIR=%PROJECT_DIR%src"
set "BIN_DIR=%PROJECT_DIR%bin"
set "LIB_DIR=%PROJECT_DIR%lib"
set "DIST_DIR=%PROJECT_DIR%dist"
set "ZIP_NAME=CGPA_Calculator_Project.zip"
set "MAIN_CLASS=com.cgpa.Main"
set "JAR_NAME=cgpa-calculator.jar"

echo ==============================================
echo   CGPA Calculator -- Build and Package Script
echo ==============================================

REM Check for Java
where javac >nul 2>&1
if errorlevel 1 (
    echo ERROR: 'javac' not found. Please install JDK 11+ and set JAVA_HOME.
    pause
    exit /b 1
)
for /f "tokens=2" %%v in ('javac -version 2^>^&1') do set JAVA_VER=%%v
echo Using JDK version: %JAVA_VER%

REM Locate MySQL Connector JAR
set "MYSQL_JAR="
for %%f in ("%LIB_DIR%\mysql-connector*.jar") do set "MYSQL_JAR=%%f"

if "%MYSQL_JAR%"=="" (
    echo.
    echo WARNING: MySQL Connector/J JAR not found in lib\
    echo   Download from: https://dev.mysql.com/downloads/connector/j/
    echo   Place the JAR in the lib\ folder, then re-run this script.
    echo.
    set "CP=%SRC_DIR%"
) else (
    echo Found MySQL JAR: %MYSQL_JAR%
    set "CP=%MYSQL_JAR%"
)

REM Prepare output directories
if not exist "%BIN_DIR%"  mkdir "%BIN_DIR%"
if not exist "%DIST_DIR%" mkdir "%DIST_DIR%"

REM Collect all .java files
echo.
echo [1/3] Compiling Java sources...
dir /s /b "%SRC_DIR%\*.java" > "%TEMP%\cgpa_sources.txt"
javac -d "%BIN_DIR%" -cp "%CP%" @"%TEMP%\cgpa_sources.txt"
if errorlevel 1 (
    echo ERROR: Compilation failed.
    pause
    exit /b 1
)
echo       Compilation successful.

REM Create runnable JAR
echo.
echo [2/3] Building JAR: %JAR_NAME% ...
echo Main-Class: %MAIN_CLASS%>  "%TEMP%\MANIFEST.MF"
echo Class-Path: .            >> "%TEMP%\MANIFEST.MF"

if not "%MYSQL_JAR%"=="" (
    REM Unpack MySQL driver into temp dir for fat-jar
    set "TMP_UNPACK=%TEMP%\cgpa_unpack"
    if exist "!TMP_UNPACK!" rmdir /s /q "!TMP_UNPACK!"
    mkdir "!TMP_UNPACK!"
    pushd "!TMP_UNPACK!"
    jar xf "%MYSQL_JAR%"
    popd
    jar cfm "%DIST_DIR%\%JAR_NAME%" "%TEMP%\MANIFEST.MF" -C "%BIN_DIR%" . -C "!TMP_UNPACK!" .
    rmdir /s /q "!TMP_UNPACK!"
) else (
    jar cfm "%DIST_DIR%\%JAR_NAME%" "%TEMP%\MANIFEST.MF" -C "%BIN_DIR%" .
)
echo       JAR created: %DIST_DIR%\%JAR_NAME%

REM Create ZIP using PowerShell (available on Windows 8+)
echo.
echo [3/3] Creating ZIP archive: %ZIP_NAME% ...
if exist "%PROJECT_DIR%%ZIP_NAME%" del "%PROJECT_DIR%%ZIP_NAME%"

powershell -NoProfile -Command ^
  "Compress-Archive -Path '%PROJECT_DIR%src','%PROJECT_DIR%sql','%PROJECT_DIR%lib','%PROJECT_DIR%dist','%PROJECT_DIR%bin','%PROJECT_DIR%pom.xml','%PROJECT_DIR%build.xml','%PROJECT_DIR%build_and_zip.sh','%PROJECT_DIR%build_and_zip.bat','%PROJECT_DIR%README.md' -DestinationPath '%PROJECT_DIR%%ZIP_NAME%' -Force"

if errorlevel 1 (
    echo ERROR: Failed to create ZIP. Ensure PowerShell is available.
    pause
    exit /b 1
)
echo       Done: %PROJECT_DIR%%ZIP_NAME%

echo.
echo ==============================================
echo   Build complete!
echo   To run the application:
echo     java -jar dist\%JAR_NAME%
echo ==============================================
pause
