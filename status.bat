@echo off
setlocal EnableDelayedExpansion

echo ============================================
echo    SpaceExplorer3D - Project Status
echo ============================================
echo.

:: Set up project directories
set "PROJECT_DIR=%~dp0"
set "SRC_DIR=%PROJECT_DIR%src"
set "BIN_DIR=%PROJECT_DIR%bin"
set "LIBS_DIR=%PROJECT_DIR%libs"
set "NATIVES_DIR=%PROJECT_DIR%natives"

echo Project Information:
echo --------------------
echo Location: %PROJECT_DIR%
echo Main Class: com.spaceexplorer.SpaceExplorer3D
echo Target Framework: LWJGL 3.x
echo Platform: Windows x64
echo.

echo Directory Status:
echo -----------------
if exist "%SRC_DIR%" (
    echo [OK] Source Directory: %SRC_DIR%
    for /f %%i in ('dir /s /b "%SRC_DIR%\*.java" 2^>nul ^| find /c /v ""') do set "JAVA_FILES=%%i"
    echo     Java Files: !JAVA_FILES!
) else (
    echo [ERROR] Source Directory: %SRC_DIR% - NOT FOUND
)

if exist "%BIN_DIR%" (
    echo [OK] Compiled Classes: %BIN_DIR%
    for /f %%i in ('dir /s /b "%BIN_DIR%\*.class" 2^>nul ^| find /c /v ""') do set "CLASS_FILES=%%i"
    echo     Class Files: !CLASS_FILES!
) else (
    echo [INFO] Compiled Classes: %BIN_DIR% - Not compiled yet
)

if exist "%NATIVES_DIR%" (
    echo [OK] Native Libraries: %NATIVES_DIR%
    for /f %%i in ('dir /b "%NATIVES_DIR%\*.dll" 2^>nul ^| find /c /v ""') do set "NATIVE_DLLS=%%i"
    echo     DLL Files: !NATIVE_DLLS!
) else (
    echo [INFO] Native Libraries: %NATIVES_DIR% - Will be extracted on first run
)

if exist "%LIBS_DIR%" (
    echo [OK] Libraries Directory: %LIBS_DIR%
) else (
    echo [ERROR] Libraries Directory: %LIBS_DIR% - NOT FOUND
)

echo.

echo LWJGL Library Status:
echo ---------------------

:: Check core LWJGL libraries
set "LWJGL_CORE=%LIBS_DIR%\LWJGL\lwjgl\lwjgl.jar"
set "LWJGL_OPENGL=%LIBS_DIR%\LWJGL\lwjgl-opengl\lwjgl-opengl.jar"
set "LWJGL_GLFW=%LIBS_DIR%\LWJGL\lwjgl-glfw\lwjgl-glfw.jar"
set "LWJGL_OPENAL=%LIBS_DIR%\LWJGL\lwjgl-openal\lwjgl-openal.jar"

if exist "%LWJGL_CORE%" (
    echo [OK] LWJGL Core: lwjgl.jar
) else (
    echo [MISSING] LWJGL Core: lwjgl.jar
)

if exist "%LWJGL_OPENGL%" (
    echo [OK] LWJGL OpenGL: lwjgl-opengl.jar
) else (
    echo [MISSING] LWJGL OpenGL: lwjgl-opengl.jar
)

if exist "%LWJGL_GLFW%" (
    echo [OK] LWJGL GLFW: lwjgl-glfw.jar
) else (
    echo [MISSING] LWJGL GLFW: lwjgl-glfw.jar
)

if exist "%LWJGL_OPENAL%" (
    echo [OK] LWJGL OpenAL: lwjgl-openal.jar
) else (
    echo [MISSING] LWJGL OpenAL: lwjgl-openal.jar
)

echo.

echo Available Build Scripts:
echo ------------------------
echo [COMPILE] compile.bat    - Compile Java sources only
echo [RUN]      run.bat       - Run game (requires compiled classes)
echo [BUILD]    build.bat     - Compile and run game
echo [START]    start.bat     - Simplified compile and run
echo [CLEAN]    clean.bat     - Clean all generated files
echo [STATUS]   status.bat    - Show this status (current)
echo.

echo Quick Start Commands:
echo ---------------------
echo.
echo For Development:
echo   1. Compile and run: start.bat
echo   2. Clean and rebuild: clean.bat && start.bat
echo   3. Debug with details: build.bat
echo.
echo For Running:
echo   1. Quick start: start.bat
echo   2. Full build: build.bat
echo   3. Step by step: compile.bat ^& run.bat
echo.

echo Java Environment:
echo -----------------
java -version 2>&1 | findstr "version"
javac -version 2>&1 | findstr "version"
echo.

echo Game Architecture:
echo ------------------
echo Core Systems:
echo   - Window Management (GLFW)
echo   - 3D Graphics (OpenGL 3.3+)
echo   - Physics Engine
echo   - Audio System (OpenAL)
echo   - Input Handling
echo   - AI Management
echo   - Network Support
echo   - UI System
echo   - Resource Management
echo.
echo Game Features:
echo   - Space exploration and combat
echo   - Procedural universe generation
echo   - AI-driven factions and colonies
echo   - Research and technology trees
echo   - Save/load system
echo   - Mod support
echo   - Performance monitoring
echo.
echo Development Status:
echo -------------------
echo [ALPHA] Core engine systems implemented
echo [ALPHA] Basic entity framework ready
echo [ALPHA] Rendering system established
echo [ALPHA] Audio pipeline configured
echo [BETA]  Input and window management
echo [BETA]  Physics integration
echo [PLANNED] Advanced AI behaviors
echo [PLANNED] Network multiplayer
echo [PLANNED] Content management system
echo.
echo ============================================
echo For help, see README.md or run any script with --help
echo ============================================
echo.

pause
