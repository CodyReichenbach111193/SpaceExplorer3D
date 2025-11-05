build.bat
```

### Option 2: Step by Step
```batch
# First, compile the game
compile.bat

# Then, run the game
run.bat
```

## Detailed Usage

### 1. Compilation (`compile.bat`)
Compiles all Java source files and prepares the game for execution.

**What it does:**
- Creates the `bin/` directory if it doesn't exist
- Compiles all `.java` files from `src/` to `bin/`
- Links against all LWJGL libraries
- Checks for missing dependencies
- Lists compiled classes on success

**Usage:**
```batch
compile.bat
```

**Output:**
- Compiled classes in `bin/com/spaceexplorer/`
- Console output showing compilation status

### 2. Running the Game (`run.bat`)
Executes the compiled SpaceExplorer3D game.

**What it does:**
- Checks that compiled classes exist
- Extracts LWJGL native libraries to `natives/` directory
- Sets up proper JVM arguments for LWJGL
- Runs the game with optimal settings
- Provides error handling and troubleshooting

**Usage:**
```batch
run.bat
# Or with command line arguments:
run.bat [game-arguments...]
```

**Features:**
- Automatic native library extraction
- JVM memory optimization (-Xmx2G)
- Proper library path configuration
- Comprehensive error reporting

### 3. Complete Build (`build.bat`)
Combines compilation and execution in one script.

**What it does:**
- Runs `compile.bat` first
- Only proceeds to run if compilation is successful
- Provides overall build status
- Chains compile and run operations

**Usage:**
```batch
build.bat
# Or with arguments passed to the game:
build.bat [game-arguments...]
```

### 4. Cleanup (`clean.bat`)
Removes all generated files and directories.

**What it does:**
- Shows what will be cleaned up
- Asks for user confirmation
- Removes `bin/` directory (compiled classes)
- Removes `natives/` directory (extracted libraries)
- Removes `logs/` directory (if present)
- Provides cleanup status

**Usage:**
```batch
clean.bat
```

**Safety Features:**
- User confirmation required
- Lists all directories to be removed
- Shows contents of directories before removal

## Project Structure

```
SpaceExplorer3D/
├── src/                          # Java source files
│   └── com/spaceexplorer/
│       ├── SpaceExplorer3D.java  # Main game class
│       ├── ai/                   # AI systems
│       ├── audio/                # Audio engine
│       ├── core/                 # Core game systems
│       ├── entities/             # Game entities
│       ├── input/                # Input handling
│       ├── mods/                 # Mod support
│       ├── network/              # Networking
│       ├── physics/              # Physics engine
│       ├── render/               # Rendering
│       ├── systems/              # Game systems
│       ├── ui/                   # User interface
│       └── util/                 # Utility classes
├── libs/                         # External libraries
│   └── LWJGL/                   # LWJGL 3.x libraries
│       ├── lwjgl/               # Core LWJGL
│       ├── lwjgl-opengl/        # OpenGL bindings
│       ├── lwjgl-glfw/          # GLFW windowing
│       └── lwjgl-openal/        # OpenAL audio
├── bin/                         # Compiled classes (generated)
├── natives/                     # Extracted LWJGL natives (generated)
├── logs/                        # Game logs (generated)
├── compile.bat                  # Compilation script
├── run.bat                      # Game execution script
├── build.bat                    # Build and run script
├── clean.bat                    # Cleanup script
└── README.md                    # This file
```

## LWJGL Integration

SpaceExplorer3D uses LWJGL 3.x for all graphics, windowing, and audio functionality:

- **LWJGL Core** (`libs/LWJGL/lwjgl/`): Core library functionality
- **OpenGL** (`libs/LWJGL/lwjgl-opengl/`): 3D graphics rendering
- **GLFW** (`libs/LWJGL/lwjgl-glfw/`): Window management and input
- **OpenAL** (`libs/LWJGL/lwjgl-openal/`): 3D spatial audio

Native libraries are automatically extracted to the `natives/` directory for the current platform (Windows x64).

## Configuration

### Java Settings
The run scripts automatically configure optimal JVM settings:
- **Memory**: 2GB maximum heap size (`-Xmx2G`)
- **Native Libraries**: Proper library path configuration
- **Platform**: Windows-specific OpenGL settings

### Game Configuration
The game uses `GameConfig.java` for runtime configuration. Key settings include:
- Graphics quality and resolution
- Audio settings
- Input mappings
- Performance tuning
- Gameplay parameters

## Troubleshooting

### Common Issues

**1. "LWJGL not found" or Missing Libraries**
```
ERROR: LWJGL Core not found
```
**Solution:** Ensure all LWJGL libraries are present in `libs/LWJGL/`

**2. "No native DLLs found"**
```
[WARNING] No native DLLs found in natives/
```
**Solution:** 
- Ensure you have Windows 64-bit
- Check that the game has write permissions
- Try running as administrator

**3. "OpenGL context creation failed"**
```
[ERROR] Failed to create OpenGL context
```
**Solution:**
- Update your graphics drivers
- Ensure OpenGL 3.3+ support
- Check graphics card compatibility

**4. "Java not found" or Compilation Errors**
```
javac: command not found
```
**Solution:**
- Install Java JDK 8 or higher
- Add Java to your system PATH
- Verify with `java -version` and `javac -version`

**5. Out of Memory Errors**
```
java.lang.OutOfMemoryError: Java heap space
```
**Solution:**
- Increase JVM heap size in run.bat
- Close other memory-intensive applications
- Ensure sufficient system RAM is available

### Debug Mode

To run with additional debugging output:
1. Edit `run.bat` or `build.bat`
2. Add JVM arguments: `-Dorg.lwjgl.util.Debug=true -Dorg.lwjgl.util.Verbose=true`
3. Re-run the script

### Log Files

Game logs (if generated) are stored in the `logs/` directory:
- `game.log`: Main game log
- `debug.log`: Detailed debug information
- `error.log`: Error and exception logs

## Performance Optimization

### System Requirements
- **Minimum**: 4GB RAM, DirectX 11 compatible graphics card
- **Recommended**: 8GB RAM, Dedicated graphics card with OpenGL 4.0+ support

### In-Game Performance
- Use the Performance Monitor (F3) to check frame rates
- Adjust graphics settings through the game's settings menu
- Monitor CPU and memory usage

## Development

### Adding New Features
The game is structured with clear separation of concerns:
- **Entities**: Game objects (ships, planets, stations)
- **Systems**: Game logic (AI, physics, rendering)
- **Managers**: System coordination and lifecycle management
- **UI**: User interface components and interaction

### Modding Support
The game includes a mod system located in `src/com/spaceexplorer/mods/ModManager.java` that allows for:
- Custom entities and behaviors
- New game mechanics
- UI modifications
- Content packs

## Credits

**Technology Stack:**
- **LWJGL 3.x**: Lightweight Java Game Library
- **OpenGL 3.3+**: Graphics rendering
- **GLFW**: Windowing and input
- **OpenAL**: Audio processing

**Game Development:**
- Procedural generation algorithms
- AI pathfinding and behavior systems
- Real-time physics simulation
- Network multiplayer architecture

## License

This project uses the LWJGL license. Please ensure compliance with LWJGL's licensing terms when distributing the game.

---

## Script Summary

| Script | Purpose | Usage |
|--------|---------|-------|
| `compile.bat` | Compile Java sources | `compile.bat` |
| `run.bat` | Run the game | `run.bat [args...]` |
| `build.bat` | Compile and run | `build.bat [args...]` |
| `clean.bat` | Clean generated files | `clean.bat` |

**Recommended workflow:**
1. Clean start: `clean.bat`
2. Build and run: `build.bat`
3. Iterate development as needed

For additional help or to report issues, check the console output for detailed error messages and refer to the troubleshooting section above.
```
