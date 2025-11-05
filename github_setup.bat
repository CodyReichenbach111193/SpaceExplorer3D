@echo off
setlocal EnableDelayedExpansion

echo ============================================
echo    SpaceExplorer3D - GitHub Setup Script
echo ============================================
echo.
echo This script will help you set up a GitHub repository for your SpaceExplorer3D project.
echo It will initialize git, add all files, and prepare for pushing to GitHub.
echo.

:: Check if git is installed
git --version >nul 2>&1
if !errorlevel! neq 0 (
    echo [ERROR] Git is not installed or not in PATH
    echo Please install Git from https://git-scm.com/downloads
    echo Make sure to select "Git from the command line and also from 3rd-party software" during installation.
    echo.
    pause
    exit /b 1
)

echo [OK] Git is installed
git --version
echo.

:: Initialize git repository
echo Initializing Git repository...
git init
if !errorlevel! neq 0 (
    echo [ERROR] Failed to initialize git repository
    pause
    exit /b 1
)
echo [OK] Git repository initialized
echo.

:: Add all files to git
echo Adding files to Git...
git add .
if !errorlevel! neq 0 (
    echo [ERROR] Failed to add files to git
    pause
    exit /b 1
)
echo [OK] All files added to git
echo.

:: Create initial commit
echo Creating initial commit...
git commit -m "Initial commit: SpaceExplorer3D Java game with LWJGL 3.x

Features:
- LWJGL 3.x integration (OpenGL, GLFW, OpenAL)
- Space exploration and combat game framework
- AI system with AIManager and AISystem
- Physics engine with PhysicsEngine
- Audio system with AudioEngine
- Network multiplayer support
- UI system with HUD and menu renderers
- Save/load game management
- Mod support system
- Performance monitoring
- Build scripts for Windows (compile, run, build, clean)

Build instructions:
- Use start.bat for quick compilation and running
- Use compile.bat to compile only
- Use run.bat to run with detailed output
- See README.md for complete documentation"

if !errorlevel! neq 0 (
    echo [ERROR] Failed to create initial commit
    pause
    exit /b 1
)
echo [OK] Initial commit created
echo.

:: Show current git status
echo Current Git Status:
echo ===================
git status
echo.

:: Provide GitHub setup instructions
echo ============================================
echo    GITHUB REPOSITORY SETUP INSTRUCTIONS
echo ============================================
echo.
echo Next steps to create your GitHub repository:
echo.
echo 1. CREATE REPOSITORY ON GITHUB:
echo    - Go to https://github.com/new
echo    - Repository name: SpaceExplorer3D
echo    - Description: "Space exploration game built with Java and LWJGL 3.x"
echo    - Set to Public (or Private if you prefer)
echo    - Do NOT initialize with README, .gitignore, or license (we already have these)
echo    - Click "Create repository"
echo.
echo 2. CONNECT AND PUSH (choose one method):
echo.
echo    Method A - If you created the repository on GitHub:
echo    -----------------------------------------------
echo    git remote add origin https://github.com/YOUR_USERNAME/SpaceExplorer3D.git
echo    git branch -M main
echo    git push -u origin main
echo.
echo    Method B - If you want to use SSH (requires SSH setup):
echo    ---------------------------------------------------------
echo    git remote add origin git@github.com:YOUR_USERNAME/SpaceExplorer3D.git
echo    git branch -M main
echo    git push -u origin main
echo.
echo 3. VERIFY:
echo    - Refresh your GitHub repository page
echo    - You should see all your files uploaded
echo    - The commit message will show "Initial commit: SpaceExplorer3D..."
echo.
echo ============================================
echo.
echo Ready to push to GitHub!
echo.
echo After creating your repository on GitHub, run these commands:
echo.
echo   git remote add origin https://github.com/YOUR_USERNAME/SpaceExplorer3D.git
echo   git branch -M main
echo   git push -u origin main
echo.
echo (Replace YOUR_USERNAME with your actual GitHub username)
echo.
echo ============================================

:: Show remote branches info
echo Current branches:
git branch
echo.
echo No remotes configured yet - you need to add the GitHub remote.
echo.
pause
