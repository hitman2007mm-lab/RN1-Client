@echo off
cd /d "%~dp0"
title RN1 Client v10.0 Ultimate - Purple Edition
color 0D
echo ============================================
echo    RN1 Client v10.0 Ultimate - Starting...
echo ============================================
echo.

where node >nul 2>nul
if %errorlevel% neq 0 (
    echo [ERROR] Node.js is not installed!
    echo Download Node.js LTS from: https://nodejs.org/
    pause
    exit /b 1
)

if not exist "node_modules" (
    echo [1/2] Installing dependencies - npm install...
    call npm install
    if %errorlevel% neq 0 (
        echo [ERROR] npm install failed!
        pause
        exit /b 1
    )
) else (
    echo [1/2] Dependencies already installed.
)

echo [2/2] Launching RN1 Client v10.0 Ultimate...
call npm start
pause
