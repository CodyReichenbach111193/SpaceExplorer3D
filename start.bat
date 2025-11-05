@echo off
setlocal EnableDelayedExpansion

echo ============================================
echo    SpaceExplorer3D - Start Script
echo ============================================
echo.

:: Set up project directories
set "PROJECT_DIR=%~dp0"
set "SRC_DIR=%PROJECT_DIR%src"
set "BIN_DIR=%PROJECT_DIR%bin"
set "LIBS_DIR=%PROJECT_DIR%libs"
set "NATIVES_DIR=%PROJECT_DIR%natives"

:: Create bin directory if it doesn't exist
if not exist "%BIN_DIR%" (
    mkdir "%BIN_DIR%"
    echo Created bin directory
)

:: Create natives directory for LWJGL natives
if not exist "%NATIVES_DIR%" (
    mkdir "%NATIVES_DIR%"
    echo Created natives directory
)

echo Setting up LWJGL libraries...
echo.

:: Build compile-time classpath
set "COMPILE_CLASSPATH=%BIN_DIR%"
set "LWJGL_CORE=%LIBS_DIR%\LWJGL\lwjgl\lwjgl.jar"
set "LWJGL_OPENGL=%LIBS_DIR%\LWJGL\lwjgl-opengl\lwjgl-opengl.jar"
set "LWJGL_GLFW=%LIBS_DIR%\LWJGL\lwjgl-glfw\lwjgl-glfw.jar"
set "LWJGL_OPENAL=%LIBS_DIR%\LWJGL\lwjgl-openal\lwjgl-openal.jar"

:: Check for essential LWJGL libraries
set "MISSING_LIBS="
if not exist "%LWJGL_CORE%" (
    echo [ERROR] LWJGL Core not found: %LWJGL_CORE%
    set "MISSING_LIBS=1"
)
if not exist "%LWJGL_OPENGL%" (
    echo [ERROR] LWJGL OpenGL not found: %LWJGL_OPENGL%
    set "MISSING_LIBS=1"
)
if not exist "%LWJGL_GLFW%" (
    echo [ERROR] LWJGL GLFW not found: %LWJGL_GLFW%
    set "MISSING_LIBS=1"
)
if not exist "%LWJGL_OPENAL%" (
    echo [ERROR] LWJGL OpenAL not found: %LWJGL_OPENAL%
    set "MISSING_LIBS=1"
)

if defined MISSING_LIBS (
    echo.
    echo [FATAL] Required LWJGL libraries are missing!
    echo Please ensure all LWJGL JAR files are present in libs/LWJGL/
    echo Required modules: lwjgl, lwjgl-opengl, lwjgl-glfw, lwjgl-openal
    echo.
    pause
    exit /b 1
)

:: Add libraries to compile classpath
set "COMPILE_CLASSPATH=!COMPILE_CLASSPATH!;%LWJGL_CORE%;%LWJGL_OPENGL%;%LWJGL_GLFW%;%LWJGL_OPENAL%"

echo [OK] All LWJGL libraries found
echo Compile classpath: !COMPILE_CLASSPATH!
echo.

echo Compiling Java sources...
javac -cp "!COMPILE_CLASSPATH!" -d "%BIN_DIR%" -sourcepath "%SRC_DIR%" -encoding UTF-8 "%SRC_DIR%\com\spaceexplorer\*.java" 2>nul

:: Check compilation result
if !errorlevel! neq 0 (
    echo [COMPILATION] Running with detailed output...
    javac -cp "!COMPILE_CLASSPATH!" -d "%BIN_DIR%" -sourcepath "%SRC_DIR%" -encoding UTF-8 "%SRC_DIR%\com\spaceexplorer\*.java"

    if !errorlevel! neq 0 (
        echo.
        echo ============================================
        echo    COMPILATION FAILED!
        echo ============================================
        echo Please check the error messages above.
        echo.
        pause
        exit /b 1
    )
)

echo [OK] Compilation successful!
echo.

:: Extract LWJGL natives for runtime
echo Extracting LWJGL native libraries...

set "LWJGL_CORE_NATIVES=%LIBS_DIR%\LWJGL\lwjgl\lwjgl-natives-windows.jar"
set "LWJGL_OPENGL_NATIVES=%LIBS_DIR%\LWJGL\lwjgl-opengl\lwjgl-opengl-natives-windows.jar"
set "LWJGL_GLFW_NATIVES=%LIBS_DIR%\LWJGL\lwjgl-glfw\lwjgl-glfw-natives-windows.jar"
set "LWJGL_OPENAL_NATIVES=%LIBS_DIR%\LWJGL\lwjgl-openal\lwjgl-openal-natives-windows.jar"

:: Extract natives to natives directory
jar xf "%LWJGL_CORE_NATIVES%" -d "%NATIVES_DIR%" 2>nul
jar xf "%LWJGL_OPENGL_NATIVES%" -d "%NATIVES_DIR%" 2>nul
jar xf "%LWJGL_GLFW_NATIVES%" -d "%NATIVES_DIR%" 2>nul
jar xf "%LWJGL_OPENAL_NATIVES%" -d "%NATIVES_DIR%" 2>nul

echo [OK] Native libraries extracted to %NATIVES_DIR%
echo.

:: Build runtime classpath
set "RUNTIME_CLASSPATH=%BIN_DIR%;%LWJGL_CORE%;%LWJGL_OPENGL%;%LWJGL_GLFW%;%LWJGL_OPENAL%"

:: Set JVM arguments for LWJGL
set "JVM_ARGS=-Xmx2G -Djava.library.path=%NATIVES_DIR% -Dorg.lwjgl.opengl.win64=true -Dorg.lwjgl.util.Debug=false"

echo ============================================
echo    Starting SpaceExplorer3D...
echo ============================================
echo Memory: 2GB allocated
echo Native path: %NATIVES_DIR%
echo Working directory: %PROJECT_DIR%
echo.

:: Run the game
echo Running: java %JVM_ARGS% -cp "%RUNTIME_CLASSPATH%" com.spaceexplorer.SpaceExplorer3D
echo.

java %JVM_ARGS% -cp "%RUNTIME_CLASSPATH%" com.spaceexplorer.SpaceExplorer3D

:: Check exit status
if !errorlevel! equ 0 (
    echo.
    echo ============================================
    echo    Game exited normally
    echo ============================================
) else (
    echo.
    echo ============================================
    echo    Game exited with error code: !errorlevel!
    echo ============================================
    echo.
    echo Troubleshooting tips:
    echo 1. Update your graphics drivers for OpenGL 3.3+ support
    echo 2. Run as administrator if you have permission issues
    echo 3. Ensure you have at least 4GB of system RAM available
    echo 4. Check that your graphics card supports modern OpenGL
    echo 5. Try disabling antivirus software temporarily
    echo.
)

echo Press any key to exit...
pause >nul
