@echo off
REM =============================================================================
REM Run MechanicFinderPro LOCALLY on Windows — zero setup
REM Uses H2 file-based database (stored in .\data\)
REM NO MySQL, NO Docker required
REM =============================================================================

setlocal enabledelayedexpansion

where java >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Java 21+ is required. Install from https://adoptium.net/
    pause
    exit /b 1
)

REM Check Java version
for /f "tokens=3" %%g in ('java -version 2^>^&1 ^| findstr /i "version"') do (
    set JAVA_VER=%%g
)
set JAVA_VER=%JAVA_VER:"=%
for /f "delims=. tokens=1" %%v in ("%JAVA_VER%") do set JAVA_MAJOR=%%v
if %JAVA_MAJOR% LSS 21 (
    echo ERROR: Java 21+ required. Found version %JAVA_MAJOR%
    pause
    exit /b 1
)

echo ============================================
echo   MechanicFinderPro — Local Mode (Windows)
echo ============================================
echo   Database: H2 file-based -> .\data\
echo   Console:  http://localhost:8080/h2-console
echo.
echo   Default Credentials:
echo     Admin: admin@mechanicfinder.com / admin123
echo     User:  user@mechanicfinder.com  / user123
echo     OTP:   123456 (for phone login)
echo.
echo   To reset: rmdir /s /q .\data
echo ============================================
echo.

if not exist "data" mkdir data

REM Build if needed
if not exist "target\*.jar" goto build
if "%1"=="--rebuild" goto build
goto run

:build
echo [1/2] Building application...
call mvnw clean package -DskipTests -q
if %ERRORLEVEL% NEQ 0 (
    echo Build failed!
    pause
    exit /b 1
)

:run
echo [2/2] Starting application...
echo.
java -jar target\MechanicFinderPro-1.0.0.jar --spring.profiles.active=local

pause
