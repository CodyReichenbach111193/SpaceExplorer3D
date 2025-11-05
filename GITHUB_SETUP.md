# SpaceExplorer3D - GitHub Repository Setup Guide

This guide will walk you through setting up a GitHub repository for your SpaceExplorer3D project.

## Prerequisites

### 1. Install Git
- Download and install Git from https://git-scm.com/downloads
- During installation, select "Git from the command line and also from 3rd-party software"
- Verify installation by opening Command Prompt and running: `git --version`

### 2. GitHub Account
- Create a free account at https://github.com if you don't have one
- Have your GitHub username and password/token ready

## Quick Setup

### Option 1: Automated Setup (Recommended)
1. Run the provided script: `github_setup.bat`
2. Follow the on-screen instructions
3. Create repository on GitHub.com
4. Run the git commands shown by the script

### Option 2: Manual Setup
Follow the steps below manually.

## Manual Setup Instructions

### Step 1: Initialize Git Repository
Open Command Prompt in your SpaceGame directory and run:
```cmd
git init
git add .
git commit -m "Initial commit: SpaceExplorer3D Java game with LWJGL 3.x"
```

### Step 2: Create Repository on GitHub
1. Go to https://github.com/new
2. Fill in the repository details:
   - **Repository name**: `SpaceExplorer3D`
   - **Description**: `Space exploration game built with Java and LWJGL 3.x`
   - **Visibility**: Public (or Private if preferred)
   - **Important**: Do NOT initialize with README, .gitignore, or license
3. Click "Create repository"

### Step 3: Connect and Push
Choose one of these methods:

#### Method A: HTTPS (Easier for beginners)
```cmd
git remote add origin https://github.com/YOUR_USERNAME/SpaceExplorer3D.git
git branch -M main
git push -u origin main
```

#### Method B: SSH (Requires SSH setup)
```cmd
git remote add origin git@github.com:YOUR_USERNAME/SpaceExplorer3D.git
git branch -M main
git push -u origin main
```

**Replace `YOUR_USERNAME` with your actual GitHub username.**

## What Files Will Be Uploaded

### Included Files
- ✅ All Java source code (`src/` directory)
- ✅ LWJGL libraries (`libs/` directory)
- ✅ Build scripts (`*.bat` files)
- ✅ Documentation (`README.md`, `GITHUB_SETUP.md`)
- ✅ Project files (`.project`, `.classpath`, `.settings/`)
- ✅ Git configuration (`.gitignore`)

### Excluded Files (via .gitignore)
- ❌ Compiled classes (`bin/` directory)
- ❌ Extracted native libraries (`natives/` directory)
- ❌ Log files (`*.log`, `logs/` directory)
- ❌ IDE-specific files (`.idea/`, `*.iml`)
- ❌ Temporary files (`*.tmp`, `*.temp`)
- ❌ OS-specific files (`.DS_Store`, `Thumbs.db`)
- ❌ User-specific configurations
- ❌ Save game files (`*.sav`, `savegames/`)

## After Setup

### Verify Upload
1. Refresh your GitHub repository page
2. You should see all your project files
3. Click on `README.md` to see the rendered documentation
4. Check the commit history to see your initial commit

### Next Steps
1. **Clone on another machine**: `git clone https://github.com/YOUR_USERNAME/SpaceExplorer3D.git`
2. **Daily workflow**:
   ```cmd
   # Make changes to your code
   git add .
   git commit -m "Describe your changes"
   git push
   ```
3. **Update from GitHub**: `git pull`

## File Structure in GitHub

Your repository will contain:
```
SpaceExplorer3D/
├── src/                          # Java source files
├── libs/                         # LWJGL libraries
├── compile.bat                   # Compilation script
├── run.bat                       # Game execution script
├── build.bat                     # Build and run script
├── start.bat                     # Quick start script
├── clean.bat                     # Cleanup script
├── status.bat                    # Project status script
├── github_setup.bat              # GitHub setup helper
├── README.md                     # Main documentation
├── GITHUB_SETUP.md              # This file
├── .gitignore                    # Git ignore rules
├── .project                      # Eclipse project file
├── .classpath                    # Eclipse classpath
└── .settings/                    # Eclipse settings
```

## Common Issues and Solutions

### Issue: "git is not recognized as an internal or external command"
**Solution**: Install Git and make sure it's added to your system PATH

### Issue: "Authentication failed"
**Solution**: 
- Use HTTPS method instead of SSH
- Or set up SSH keys: https://docs.github.com/en/authentication/connecting-to-github-with-ssh

### Issue: "Repository not found"
**Solution**: 
- Double-check your GitHub username in the remote URL
- Ensure the repository exists on GitHub.com
- Check that you have push access to the repository

### Issue: "LF will be replaced by CRLF"
**Solution**: This is normal on Windows. Git is warning about line ending conversions. It's safe to ignore.

### Issue: Large file errors
**Solution**: The .gitignore should prevent most large files, but if you get errors about specific files:
```cmd
git reset
# Edit .gitignore to exclude the problematic file
git add .
git commit -m "Update .gitignore"
```

## Development Workflow

### Daily Development
1. Pull latest changes: `git pull`
2. Make your changes
3. Test with `start.bat`
4. Commit changes: `git add . && git commit -m "Your message"`
5. Push: `git push`

### Branching (Advanced)
```cmd
# Create a new branch for a feature
git checkout -b feature/new-ai-system

# Work on your feature...
git add .
git commit -m "Add new AI system"

# Merge back to main
git checkout main
git merge feature/new-ai-system
```

## Scripts Reference

| Script | Purpose | When to Use |
|--------|---------|-------------|
| `start.bat` | Quick compile and run | Development |
| `compile.bat` | Compile only | When you only want to compile |
| `run.bat` | Run with detailed output | Debugging |
| `build.bat` | Full compile and run | Production testing |
| `clean.bat` | Clean generated files | Before major changes |
| `status.bat` | Check project status | Information |

## Support

### Getting Help
- GitHub Issues: Use for bugs and feature requests
- GitHub Discussions: Use for questions and community support
- Documentation: Check `README.md` for game-specific information

### Learning Resources
- Git Basics: https://git-scm.com/book/en/v2
- GitHub Guides: https://guides.github.com/
- LWJGL Documentation: https://www.lwjgl.org/guide

---

## Quick Commands Reference

```cmd
# Initial setup
git init
git add .
git commit -m "Initial commit"

# Connect to GitHub (replace YOUR_USERNAME)
git remote add origin https://github.com/YOUR_USERNAME/SpaceExplorer3D.git
git branch -M main
git push -u origin main

# Daily workflow
git add .
git commit -m "Your commit message"
git push

# Get latest changes
git pull

# Check status
git status
git log --oneline
```

**Your SpaceExplorer3D project is now ready for GitHub!** 🚀