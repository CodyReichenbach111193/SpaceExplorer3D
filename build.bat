@echo off
setlocal EnableDelayedExpansion

echo ============================================
echo    SpaceExplorer3D - Build & Run Script
echo ============================================
echo.

:: Set up project directories
set "PROJECT_DIR=%~dp0"
set "COMPILE_SCRIPT=%PROJECT_DIR%compile.bat"
set "RUN_SCRIPT=%PROJECT_DIR%run.bat"

:: Check if compile script exists
if not exist "%COMPILE_SCRIPT%" (
    echo ERROR: Compile script not found: %COMPILE_SCRIPT%
    echo Please ensure compile.bat exists in the same directory as this script.
    pause
    exit /b 1
)

:: Check if run script exists
if not exist "%RUN_SCRIPT%" (
    echo ERROR: Run script not found: %RUN_SCRIPT%
    echo Please ensure run.bat exists in the same directory as this script.
    pause
    exit /b 1
)

echo Starting compilation process...
echo.

:: Run the compile script
call "%COMPILE_SCRIPT%"

:: Check compilation result
if !errorlevel! neq 0 (
    echo.
    echo ============================================
    echo    BUILD FAILED - COMPILATION ERRORS
    echo ============================================
    echo.
    echo The compilation failed. Please fix the errors above before running the game.
    echo.
    echo Common solutions:
    echo 1. Check that all LWJGL libraries are properly installed
    echo 2. Verify that your Java JDK is correctly configured
    echo 3. Look for syntax errors in the source code
    echo 4. Ensure all required dependencies are available
    echo.
    pause
    exit /b 1
)

echo.
echo ============================================
echo    COMPILATION SUCCESSFUL!
echo ============================================
echo.
echo Starting the game...
echo.

:: Run the game
call "%RUN_SCRIPT%" %*

:: Check if the game ran successfully
if !errorlevel! equ 0 (
    echo.
    echo ============================================
    echo    BUILD AND RUN COMPLETED SUCCESSFULLY!
    echo ============================================
) else (
    echo.
    echo ============================================
    echo    BUILD SUCCESSFUL BUT GAME ENCOUNTERED ERRORS
    echo ============================================
    echo.
    echo The compilation was successful, but the game encountered errors during execution.
    echo Please check the error messages above for troubleshooting information.
    echo.
)

echo.
pause
