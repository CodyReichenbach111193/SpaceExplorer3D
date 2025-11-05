@echo off
setlocal EnableDelayedExpansion

echo ============================================
echo    SpaceExplorer3D - Compile Script
echo ============================================
echo.

:: Set up project directories
set "PROJECT_DIR=%~dp0"
set "SRC_DIR=%PROJECT_DIR%src"
set "BIN_DIR=%PROJECT_DIR%bin"
set "LIBS_DIR=%PROJECT_DIR%libs"

:: Create bin directory if it doesn't exist
if not exist "%BIN_DIR%" (
    mkdir "%BIN_DIR%"
    echo Created bin directory
)

:: Check if source directory exists
if not exist "%SRC_DIR%" (
    echo ERROR: Source directory not found: %SRC_DIR%
    pause
    exit /b 1
)

:: Build classpath with LWJGL libraries
set "CLASSPATH=%BIN_DIR%"
set "LWJGL_CORE=%LIBS_DIR%\LWJGL\lwjgl\lwjgl.jar"
set "LWJGL_OPENGL=%LIBS_DIR%\LWJGL\lwjgl-opengl\lwjgl-opengl.jar"
set "LWJGL_GLFW=%LIBS_DIR%\LWJGL\lwjgl-glfw\lwjgl-glfw.jar"
set "LWJGL_OPENAL=%LIBS_DIR%\LWJGL\lwjgl-openal\lwjgl-openal.jar"

echo Checking LWJGL libraries...
set "COMPILE_CLASSPATH=%CLASSPATH%"

:: Add LWJGL core library
if exist "%LWJGL_CORE%" (
    set "COMPILE_CLASSPATH=!COMPILE_CLASSPATH!;%LWJGL_CORE%"
    echo [OK] LWJGL Core: %LWJGL_CORE%
) else (
    echo [WARNING] LWJGL Core not found: %LWJGL_CORE%
)

:: Add LWJGL OpenGL binding
if exist "%LWJGL_OPENGL%" (
    set "COMPILE_CLASSPATH=!COMPILE_CLASSPATH!;%LWJGL_OPENGL%"
    echo [OK] LWJGL OpenGL: %LWJGL_OPENGL%
) else (
    echo [WARNING] LWJGL OpenGL not found: %LWJGL_OPENGL%
)

:: Add LWJGL GLFW binding
if exist "%LWJGL_GLFW%" (
    set "COMPILE_CLASSPATH=!COMPILE_CLASSPATH!;%LWJGL_GLFW%"
    echo [OK] LWJGL GLFW: %LWJGL_GLFW%
) else (
    echo [WARNING] LWJGL GLFW not found: %LWJGL_GLFW%
)

:: Add LWJGL OpenAL binding
if exist "%LWJGL_OPENAL%" (
    set "COMPILE_CLASSPATH=!COMPILE_CLASSPATH!;%LWJGL_OPENAL%"
    echo [OK] LWJGL OpenAL: %LWJGL_OPENAL%
) else (
    echo [WARNING] LWJGL OpenAL not found: %LWJGL_OPENAL%
)

echo.
echo Compile classpath: %COMPILE_CLASSPATH%
echo.

:: Compile Java sources
echo Compiling Java sources...
javac -cp "%COMPILE_CLASSPATH%" -d "%BIN_DIR%" -sourcepath "%SRC_DIR%" -encoding UTF-8 "%SRC_DIR%\com\spaceexplorer\*.java"

:: Check compilation result
if %errorlevel% equ 0 (
    echo.
    echo ============================================
    echo    COMPILATION SUCCESSFUL!
    echo ============================================
    echo Compiled classes location: %BIN_DIR%
    echo.

    :: List compiled classes
    echo Compiled classes:
    dir /b "%BIN_DIR%\com\spaceexplorer\*.class" 2>nul || echo No classes found in expected package location

) else (
    echo.
    echo ============================================
    echo    COMPILATION FAILED!
    echo ============================================
    echo Please check the error messages above.
    echo.
    echo Common solutions:
    echo 1. Ensure all LWJGL JAR files are present in libs/LWJGL/
    echo 2. Check that Java JDK is properly installed
    echo 3. Verify source code for syntax errors
    echo.
    pause
    exit /b 1
)

echo.
pause
```

This compile script:

1. **Sets up proper directory paths** for the project structure
2. **Creates the bin directory** if it doesn't exist
3. **Builds a comprehensive classpath** with all essential LWJGL libraries:
   - lwjgl.jar (core LWJGL)
   - lwjgl-opengl.jar (OpenGL rendering)
   - lwjgl-glfw.jar (windowing and input)
   - lwjgl-openal.jar (audio)
4. **Compiles all Java sources** from the src directory to bin directory
5. **Provides detailed feedback** about what's being compiled and any missing libraries
6. **Includes error handling** with helpful troubleshooting tips
7. **Lists compiled classes** to confirm successful compilation

The script uses Windows batch best practices with proper quoting, delayed expansion for variables, and comprehensive error checking.
