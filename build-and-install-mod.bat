@echo off
title RN1 Client - Build Mod
echo =========================================
echo   RN1 Client - Building Fabric Mod
echo =========================================
echo.

cd /d "%~dp0fabric-mod"

where java >nul 2>nul
if %errorlevel% neq 0 (
    echo [ERROR] Java JDK 21 is NOT installed or not in PATH.
    pause
    exit /b 1
)

where gradle >nul 2>nul
if %errorlevel% neq 0 (
    if exist "gradlew.bat" (
        call gradlew.bat build
    ) else (
        echo [ERROR] Gradle is NOT installed. Open fabric-mod folder in VS Code or IntelliJ IDEA.
        pause
        exit /b 1
    )
) else (
    call gradle build
)

if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Build FAILED! Copy the error above and send it.
    pause
    exit /b 1
)

set "MODS_DIR=%APPDATA%\.rn1client\mods"
if not exist "%MODS_DIR%" mkdir "%MODS_DIR%"

for %%f in ("build\libs\rn1-client-mod-*.jar") do (
    echo %%f | findstr /i "sources" >nul
    if errorlevel 1 (
        echo [INFO] Copying %%f to %MODS_DIR%
        copy /Y "%%f" "%MODS_DIR%\" >nul
    )
)

echo.
echo [SUCCESS] Done! Now run start.bat and press Right Shift in-game.
pause
