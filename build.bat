@echo off
REM Script pour compiler et lancer BadWallet
REM Prerequisites: Maven 3.6+, Java 17+

echo.
echo ========================================
echo BadWallet Build & Run Script
echo ========================================
echo.

cd /d "%~dp0"

echo [1] Nettoyage du project...
call mvn clean

if %ERRORLEVEL% neq 0 (
    echo [ERROR] Nettoyage failed!
    pause
    exit /b 1
)

echo [2] Compilation...
call mvn install

if %ERRORLEVEL% neq 0 (
    echo [ERROR] Compilation failed!
    pause
    exit /b 1
)

echo.
echo ========================================
echo Build Successful!
echo ========================================
echo.
echo Pour lancer les services:
echo.
echo Terminal 1 - BadWallet API (Port 8080):
echo   cd badwallet-api
echo   mvn spring-boot:run
echo.
echo Terminal 2 - Payment Service (Port 8081):
echo   cd payment-service
echo   mvn spring-boot:run
echo.
echo ========================================
echo.
pause
