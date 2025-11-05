@echo off
setlocal EnableDelayedExpansion

echo ============================================
echo    SpaceExplorer3D - Clean Script
echo ============================================
echo.
echo This script will clean up all generated files including:
echo - Compiled Java classes (bin directory)
echo - Extracted LWJGL native libraries (natives directory)
echo - Any generated log files
echo - Temporary build artifacts
echo.

:: Set up project directories
set "PROJECT_DIR=%~dp0"
set "BIN_DIR=%PROJECT_DIR%bin"
set "NATIVES_DIR=%PROJECT_DIR%natives"
set "LOGS_DIR=%PROJECT_DIR%logs"

:: List what will be cleaned up
echo Files and directories that will be removed:
echo.

if exist "%BIN_DIR%" (
    echo [FOUND] bin directory: %BIN_DIR%
    echo     Contents:
    dir /b "%BIN_DIR%" 2>nul | findstr /R "." && (
        echo     - Compiled Java classes
        echo     - All compiled bytecode
    ) || echo     - (empty directory)
) else (
    echo [NOT FOUND] bin directory: %BIN_DIR% (already clean)
)

echo.

if exist "%NATIVES_DIR%" (
    echo [FOUND] natives directory: %NATIVES_DIR%
    echo     Contents:
    dir /b "%NATIVES_DIR%" 2>nul | findstr /R "." && (
        echo     - LWJGL native DLL files
        echo     - Extracted library files
    ) || echo     - (empty directory)
) else (
    echo [NOT FOUND] natives directory: %NATIVES_DIR% (already clean)
)

echo.

if exist "%LOGS_DIR%" (
    echo [FOUND] logs directory: %LOGS_DIR%
    echo     Contents:
    dir /b "%LOGS_DIR%" 2>nul | findstr /R "." && (
        echo     - Game log files
        echo     - Debug output files
    ) || echo     - (empty directory)
) else (
    echo [NOT FOUND] logs directory: %LOGS_DIR% (already clean)
)

echo.
echo ============================================
echo.
set /p "CONFIRM=Are you sure you want to clean these files? (y/N): "

:: Check user input (case insensitive)
if /i not "!CONFIRM!"=="y" (
    echo.
    echo Clean operation cancelled by user.
    echo.
    pause
    exit /b 0
)

echo.
echo ============================================
echo    Starting cleanup process...
echo ============================================
echo.

:: Remove bin directory
if exist "%BIN_DIR%" (
    echo Removing bin directory...
    rmdir /s /q "%BIN_DIR%"
    if !errorlevel! equ 0 (
        echo [OK] Removed bin directory and all compiled classes
    ) else (
        echo [ERROR] Failed to remove bin directory
    )
) else (
    echo [SKIPPED] bin directory doesn't exist
)

:: Remove natives directory
if exist "%NATIVES_DIR%" (
    echo Removing natives directory...
    rmdir /s /q "%NATIVES_DIR%"
    if !errorlevel! equ 0 (
        echo [OK] Removed natives directory and all extracted libraries
    ) else (
        echo [ERROR] Failed to remove natives directory
    )
) else (
    echo [SKIPPED] natives directory doesn't exist
)

:: Remove logs directory
if exist "%LOGS_DIR%" (
    echo Removing logs directory...
    rmdir /s /q "%LOGS_DIR%"
    if !errorlevel! equ 0 (
        echo [OK] Removed logs directory and all log files
    ) else (
        echo [ERROR] Failed to remove logs directory
    )
) else (
    echo [SKIPPED] logs directory doesn't exist
)

echo.
echo ============================================
echo    Cleanup completed!
echo ============================================
echo.
echo The following files and directories have been removed:
echo - Compiled Java classes
echo - Extracted LWJGL native libraries
echo - Log files and temporary data
echo.
echo You can now run compile.bat to rebuild the project from scratch.
echo.

pause
