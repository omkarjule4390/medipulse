@echo off
cd /d "%~dp0"
title MediPulse Hospital Management System

echo =========================================================
echo    MediPulse Hospital Management System Launcher
echo =========================================================
echo.

REM Automatically detect Java installation if JAVA_HOME is not set
if not defined JAVA_HOME (
    for /d %%I in ("%ProgramFiles%\Amazon Corretto\jdk*" "%ProgramFiles%\Eclipse Adoptium\jdk*" "%ProgramFiles%\Java\jdk*" "%ProgramFiles(x86)%\Amazon Corretto\jdk*" "%LOCALAPPDATA%\Programs\Eclipse Adoptium\jdk*") do (
        if exist "%%~I\bin\java.exe" (
            set "JAVA_HOME=%%~I"
            goto :found_java
        )
    )
)

:found_java
if defined JAVA_HOME (
    echo [OK] Using Java at: %JAVA_HOME%
    set "PATH=%JAVA_HOME%\bin;%PATH%"
) else (
    where java >nul 2>&1
    if errorlevel 1 (
        echo [ERROR] Java was not found on your system!
        echo Please ensure Java 17 is installed.
        echo.
        pause
        exit /b 1
    )
)

echo [OK] Starting Spring Boot server...
echo [OK] Browser will automatically open http://localhost:8080/ when ready!
echo.
echo ---------------------------------------------------------
echo To stop the server anytime, press Ctrl + C in this window.
echo ---------------------------------------------------------
echo.

REM Background watcher: waits for port 8080, then opens the browser automatically
start "" powershell -WindowStyle Hidden -NoProfile -Command "Start-Sleep -Seconds 5; while (-not (Test-NetConnection -ComputerName localhost -Port 8080 -InformationLevel Quiet)) { Start-Sleep -Seconds 1 }; Start-Process 'http://localhost:8080/'"

REM Start the Spring Boot application using Maven wrapper
call .\mvnw.cmd spring-boot:run

if errorlevel 1 (
    echo.
    echo [ERROR] Application encountered an error.
    pause
)
