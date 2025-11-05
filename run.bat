@echo off
setlocal EnableDelayedExpansion

echo ============================================
echo    SpaceExplorer3D - Run Script
echo ============================================
echo.

:: Set up project directories
set "PROJECT_DIR=%~dp0"
set "SRC_DIR=%PROJECT_DIR%src"
set "BIN_DIR=%PROJECT_DIR%bin"
set "LIBS_DIR=%PROJECT_DIR%libs"
set "NATIVES_DIR=%PROJECT_DIR%natives"

:: Check if bin directory exists
if not exist "%BIN_DIR%" (
    echo ERROR: Bin directory not found: %BIN_DIR%
    echo Please run compile.bat first!
    pause
    exit /b 1
)

:: Create natives directory for extracted LWJGL natives
if not exist "%NATIVES_DIR%" (
    mkdir "%NATIVES_DIR%"
    echo Created natives directory
)

:: Build runtime classpath
set "RUNTIME_CLASSPATH=%BIN_DIR%"
set "LWJGL_CORE=%LIBS_DIR%\LWJGL\lwjgl\lwjgl.jar"
set "LWJGL_OPENGL=%LIBS_DIR%\LWJGL\lwjgl-opengl\lwjgl-opengl.jar"
set "LWJGL_GLFW=%LIBS_DIR%\LWJGL\lwjgl-glfw\lwjgl-glfw.jar"
set "LWJGL_OPENAL=%LIBS_DIR%\LWJGL\lwjgl-openal\lwjgl-openal.jar"

set "LWJGL_CORE_NATIVES=%LIBS_DIR%\LWJGL\lwjgl\lwjgl-natives-windows.jar"
set "LWJGL_OPENGL_NATIVES=%LIBS_DIR%\LWJGL\lwjgl-opengl\lwjgl-opengl-natives-windows.jar"
set "LWJGL_GLFW_NATIVES=%LIBS_DIR%\LWJGL\lwjgl-glfw\lwjgl-glfw-natives-windows.jar"
set "LWJGL_OPENAL_NATIVES=%LIBS_DIR%\LWJGL\lwjgl-openal\lwjgl-openal-natives-windows.jar"

echo Setting up LWJGL libraries...
echo.

:: Check and add LWJGL core
if exist "%LWJGL_CORE%" (
    set "RUNTIME_CLASSPATH=!RUNTIME_CLASSPATH!;%LWJGL_CORE%"
    echo [OK] LWJGL Core: %LWJGL_CORE%
) else (
    echo [ERROR] LWJGL Core not found: %LWJGL_CORE%
    echo Please ensure all LWJGL libraries are properly installed.
    pause
    exit /b 1
)

:: Check and add LWJGL OpenGL
if exist "%LWJGL_OPENGL%" (
    set "RUNTIME_CLASSPATH=!RUNTIME_CLASSPATH!;%LWJGL_OPENGL%"
    echo [OK] LWJGL OpenGL: %LWJGL_OPENGL%
) else (
    echo [ERROR] LWJGL OpenGL not found: %LWJGL_OPENGL%
    pause
    exit /b 1
)

:: Check and add LWJGL GLFW
if exist "%LWJGL_GLFW%" (
    set "RUNTIME_CLASSPATH=!RUNTIME_CLASSPATH!;%LWJGL_GLFW%"
    echo [OK] LWJGL GLFW: %LWJGL_GLFW%
) else (
    echo [ERROR] LWJGL GLFW not found: %LWJGL_GLFW%
    pause
    exit /b 1
)

:: Check and add LWJGL OpenAL
if exist "%LWJGL_OPENAL%" (
    set "RUNTIME_CLASSPATH=!RUNTIME_CLASSPATH!;%LWJGL_OPENAL%"
    echo [OK] LWJGL OpenAL: %LWJGL_OPENAL%
) else (
    echo [ERROR] LWJGL OpenAL not found: %LWJGL_OPENAL%
    pause
    exit /b 1
)

echo.
echo Extracting native libraries...

:: Extract LWJGL core natives
if exist "%LWJGL_CORE_NATIVES%" (
    echo Extracting LWJGL core natives...
    jar xf "%LWJGL_CORE_NATIVES%" -d "%NATIVES_DIR%" 2>nul
    if !errorlevel! equ 0 (
        echo [OK] LWJGL core natives extracted
    ) else (
        echo [WARNING] Failed to extract LWJGL core natives
    )
) else (
    echo [WARNING] LWJGL core natives not found: %LWJGL_CORE_NATIVES%
)

:: Extract LWJGL OpenGL natives
if exist "%LWJGL_OPENGL_NATIVES%" (
    echo Extracting LWJGL OpenGL natives...
    jar xf "%LWJGL_OPENGL_NATIVES%" -d "%NATIVES_DIR%" 2>nul
    if !errorlevel! equ 0 (
        echo [OK] LWJGL OpenGL natives extracted
    ) else (
        echo [WARNING] Failed to extract LWJGL OpenGL natives
    )
) else (
    echo [WARNING] LWJGL OpenGL natives not found: %LWJGL_OPENGL_NATIVES%
)

:: Extract LWJGL GLFW natives
if exist "%LWJGL_GLFW_NATIVES%" (
    echo Extracting LWJGL GLFW natives...
    jar xf "%LWJGL_GLFW_NATIVES%" -d "%NATIVES_DIR%" 2>nul
    if !errorlevel! equ 0 (
        echo [OK] LWJGL GLFW natives extracted
    ) else (
        echo [WARNING] Failed to extract LWJGL GLFW natives
    )
) else (
    echo [WARNING] LWJGL GLFW natives not found: %LWJGL_GLFW_NATIVES%
)

:: Extract LWJGL OpenAL natives
if exist "%LWJGL_OPENAL_NATIVES%" (
    echo Extracting LWJGL OpenAL natives...
    jar xf "%LWJGL_OPENAL_NATIVES%" -d "%NATIVES_DIR%" 2>nul
    if !errorlevel! equ 0 (
        echo [OK] LWJGL OpenAL natives extracted
    ) else (
        echo [WARNING] Failed to extract LWJGL OpenAL natives
    )
) else (
    echo [WARNING] LWJGL OpenAL natives not found: %LWJGL_OPENAL_NATIVES%
)

echo.
echo Checking for extracted native libraries...
dir /b "%NATIVES_DIR%\*.dll" 2>nul >nul
if !errorlevel! neq 0 (
    echo [WARNING] No native DLLs found in %NATIVES_DIR%
    echo The game may not run properly without native libraries.
) else (
    echo [OK] Native libraries found:
    dir /b "%NATIVES_DIR%\*.dll" 2>nul
)

echo.
echo ============================================
echo    Starting SpaceExplorer3D...
echo ============================================
echo Runtime classpath: %RUNTIME_CLASSPATH%
echo Native library path: %NATIVES_DIR%
echo.

:: Set JVM arguments for optimal LWJGL performance
set "JVM_ARGS=-Xmx2G -Djava.library.path=%NATIVES_DIR% -Dorg.lwjgl.opengl.win64=true"

:: Run the main class
echo Running: java %JVM_ARGS% -cp "%RUNTIME_CLASSPATH%" com.spaceexplorer.SpaceExplorer3D %*
echo.

java %JVM_ARGS% -cp "%RUNTIME_CLASSPATH%" com.spaceexplorer.SpaceExplorer3D %*

:: Check the result
if !errorlevel! equ 0 (
    echo.
    echo ============================================
    echo    Game exited normally
    echo ============================================
) else (
    echo.
    echo ============================================
    echo    Game encountered an error (exit code: !errorlevel!)
    echo ============================================
    echo.
    echo Troubleshooting suggestions:
    echo 1. Ensure Java JDK 8+ is installed
    echo 2. Check that OpenGL 3.3+ is supported by your graphics driver
    echo 3. Verify all native libraries were extracted properly
    echo 4. Try running as administrator
    echo 5. Check the console output above for specific error messages
    echo.
)

echo.
echo Press any key to exit...
pause >nul
```
