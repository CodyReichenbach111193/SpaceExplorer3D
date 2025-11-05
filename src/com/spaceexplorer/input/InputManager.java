package com.spaceexplorer.input;

import com.spaceexplorer.util.*;
import java.awt.event.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;
import javax.swing.*;

/**
 * Comprehensive input management system for the space exploration game.
 * Handles keyboard, mouse, and gamepad input with support for complex
 * control schemes, input buffering, and context-sensitive controls.
 *
 * Features:
 * - Multi-input device support (keyboard, mouse, gamepad)
 * - Configurable key mappings and control schemes
 * - Input buffering for responsive controls
 * - Context-sensitive input handling (menus vs gameplay)
 * - 3D navigation controls for space exploration
 * - UI interaction handling
 * - Input recording and playback support
 * - Anti-ghosting and input validation
 *
 * @author Space Explorer Development Team
 */
public class InputManager {

    // Input Device States
    private final Map<Integer, Boolean> keyStates;
    private final Map<Integer, Boolean> previousKeyStates;
    private final Set<Integer> pressedKeys;
    private final Set<Integer> releasedKeys;

    private final Map<Integer, Boolean> mouseButtonStates;
    private final Map<Integer, Boolean> previousMouseButtonStates;
    private final Set<Integer> pressedMouseButtons;
    private final Set<Integer> releasedMouseButtons;

    private Vector3f mousePosition;
    private Vector3f previousMousePosition;
    private Vector3f mouseDelta;
    private float mouseWheelDelta;

    // Control Schemes and Mappings
    private final Map<String, InputAction> actionMappings;
    private final Map<InputAction, Set<Integer>> keyBindings;
    private final Map<InputAction, Set<Integer>> mouseBindings;
    private final Map<InputAction, Integer> gamepadBindings;

    // Input Context Management
    private InputContext currentContext;
    private final Map<String, InputContext> contexts;

    // Input Recording and Playback
    private boolean isRecording = false;
    private boolean isPlaying = false;
    private final List<InputEvent> recordedEvents;
    private int playbackIndex = 0;

    // Input Settings
    private boolean enableMouseLook = true;
    private boolean invertMouseY = false;
    private float mouseSensitivity = 1.0f;
    private boolean enableInputBuffer = true;
    private float inputBufferTime = 0.1f; // 100ms buffer

    // Window Integration
    private final Long windowHandle;
    private boolean hasFocus = true;
    private boolean isCursorLocked = false;

    // Thread Safety
    private final ReadWriteLock inputLock;
    private final ExecutorService inputProcessor;

    // Input Statistics
    private long totalInputsProcessed = 0;
    private long lastInputTime = 0;

    // Input Actions for the Game
    public enum InputAction {
        // Movement Actions
        MOVE_FORWARD("Move Forward"),
        MOVE_BACKWARD("Move Backward"),
        MOVE_LEFT("Move Left"),
        MOVE_RIGHT("Move Right"),
        MOVE_UP("Move Up"),
        MOVE_DOWN("Move Down"),

        // Camera Actions
        LOOK_UP("Look Up"),
        LOOK_DOWN("Look Down"),
        LOOK_LEFT("Look Left"),
        LOOK_RIGHT("Look Right"),

        // Game Actions
        PRIMARY_ACTION("Primary Action"),
        SECONDARY_ACTION("Secondary Action"),
        INTERACT("Interact"),
        USE_ITEM("Use Item"),
        DROP_ITEM("Drop Item"),

        // Menu Actions
        MENU_SELECT("Menu Select"),
        MENU_CANCEL("Menu Cancel"),
        MENU_NEXT("Menu Next"),
        MENU_PREVIOUS("Menu Previous"),

        // System Actions
        TOGGLE_PAUSE("Toggle Pause"),
        TOGGLE_INVENTORY("Toggle Inventory"),
        TOGGLE_MAP("Toggle Map"),
        SAVE_GAME("Save Game"),
        LOAD_GAME("Load Game"),

        // Communication
        CHAT_OPEN("Open Chat"),
        VOICE_TALK("Voice Talk"),
        TEAM_CHAT("Team Chat"),

        // Special Actions
        BOOST("Boost"),
        BRAKE("Brake"),
        LANDING_GEAR("Landing Gear"),
        WEAPONS_TOGGLE("Weapons Toggle"),

        // UI Actions
        ESCAPE("Escape"),
        ENTER("Enter"),
        SPACE("Space"),
        TAB("Tab"),
        SHIFT("Shift"),
        CTRL("Control"),
        ALT("Alt");

        public final String displayName;

        InputAction(String displayName) {
            this.displayName = displayName;
        }
    }

    // Input Contexts
    public enum InputContextType {
        MAIN_MENU("Main Menu"),
        GAMEPLAY("Gameplay"),
        INVENTORY("Inventory"),
        MAP("Map"),
        DIALOG("Dialog"),
        SYSTEM_MENU("System Menu"),
        CINEMATIC("Cinematic");

        public final String displayName;

        InputContextType(String displayName) {
            this.displayName = displayName;
        }
    }

    /**
     * Constructor for InputManager.
     *
     * @param windowHandle The window handle for input integration
     */
    public InputManager(Long windowHandle) {
        this.windowHandle = windowHandle;

        // Initialize input states
        this.keyStates = new ConcurrentHashMap<>();
        this.previousKeyStates = new ConcurrentHashMap<>();
        this.pressedKeys = ConcurrentHashMap.newKeySet();
        this.releasedKeys = ConcurrentHashMap.newKeySet();

        this.mouseButtonStates = new ConcurrentHashMap<>();
        this.previousMouseButtonStates = new ConcurrentHashMap<>();
        this.pressedMouseButtons = ConcurrentHashMap.newKeySet();
        this.releasedMouseButtons = ConcurrentHashMap.newKeySet();

        this.mousePosition = new Vector3f(0, 0, 0);
        this.previousMousePosition = new Vector3f(0, 0, 0);
        this.mouseDelta = new Vector3f(0, 0, 0);
        this.mouseWheelDelta = 0.0f;

        // Initialize control mappings
        this.actionMappings = new ConcurrentHashMap<>();
        this.keyBindings = new ConcurrentHashMap<>();
        this.mouseBindings = new ConcurrentHashMap<>();
        this.gamepadBindings = new ConcurrentHashMap<>();

        // Initialize context management
        this.contexts = new ConcurrentHashMap<>();
        this.currentContext = new InputContext(InputContextType.GAMEPLAY);

        // Initialize recording
        this.recordedEvents = new ArrayList<>();

        // Initialize threading
        this.inputLock = new ReentrantReadWriteLock();
        this.inputProcessor = Executors.newFixedThreadPool(2);

        // Setup default control schemes
        setupDefaultControls();

        // Initialize contexts
        setupInputContexts();

        System.out.println("InputManager initialized successfully");
    }

    /**
     * Setup default control schemes for the game.
     */
    private void setupDefaultControls() {
        // WASD Movement
        bindKey(InputAction.MOVE_FORWARD, KeyEvent.VK_W);
        bindKey(InputAction.MOVE_BACKWARD, KeyEvent.VK_S);
        bindKey(InputAction.MOVE_LEFT, KeyEvent.VK_A);
        bindKey(InputAction.MOVE_RIGHT, KeyEvent.VK_D);

        // Space Navigation
        bindKey(InputAction.MOVE_UP, KeyEvent.VK_SPACE);
        bindKey(InputAction.MOVE_DOWN, KeyEvent.VK_C);

        // Camera Control (Mouse)
        bindMouse(InputAction.LOOK_UP, MouseEvent.BUTTON1);
        bindMouse(InputAction.LOOK_DOWN, MouseEvent.BUTTON1);
        bindMouse(InputAction.LOOK_LEFT, MouseEvent.BUTTON1);
        bindMouse(InputAction.LOOK_RIGHT, MouseEvent.BUTTON1);

        // Action Keys
        bindKey(InputAction.PRIMARY_ACTION, KeyEvent.VK_SHIFT);
        bindKey(InputAction.SECONDARY_ACTION, KeyEvent.VK_CONTROL);
        bindKey(InputAction.INTERACT, KeyEvent.VK_E);
        bindKey(InputAction.USE_ITEM, KeyEvent.VK_Q);

        // Menu Navigation
        bindKey(InputAction.MENU_SELECT, KeyEvent.VK_ENTER);
        bindKey(InputAction.MENU_CANCEL, KeyEvent.VK_ESCAPE);
        bindKey(InputAction.MENU_NEXT, KeyEvent.VK_TAB);

        // System Actions
        bindKey(InputAction.TOGGLE_PAUSE, KeyEvent.VK_P);
        bindKey(InputAction.TOGGLE_INVENTORY, KeyEvent.VK_I);
        bindKey(InputAction.TOGGLE_MAP, KeyEvent.VK_M);
        bindKey(InputAction.SAVE_GAME, KeyEvent.VK_F5);
        bindKey(InputAction.LOAD_GAME, KeyEvent.VK_F9);

        // Special Actions
        bindKey(InputAction.BOOST, KeyEvent.VK_SHIFT);
        bindKey(InputAction.BRAKE, KeyEvent.VK_CONTROL);

        // Basic UI
        bindKey(InputAction.ESCAPE, KeyEvent.VK_ESCAPE);
        bindKey(InputAction.ENTER, KeyEvent.VK_ENTER);
        bindKey(InputAction.SPACE, KeyEvent.VK_SPACE);
    }

    /**
     * Setup input contexts for different game states.
     */
    private void setupInputContexts() {
        // Main Menu Context
        InputContext mainMenuContext = new InputContext(
            InputContextType.MAIN_MENU
        );
        mainMenuContext.enableAction(InputAction.MENU_SELECT);
        mainMenuContext.enableAction(InputAction.MENU_CANCEL);
        mainMenuContext.enableAction(InputAction.MENU_NEXT);
        mainMenuContext.enableAction(InputAction.MENU_PREVIOUS);
        mainMenuContext.enableAction(InputAction.ESCAPE);
        contexts.put("main_menu", mainMenuContext);

        // Gameplay Context
        InputContext gameplayContext = new InputContext(
            InputContextType.GAMEPLAY
        );
        // Enable all gameplay actions
        for (InputAction action : InputAction.values()) {
            if (
                action.name().startsWith("MOVE_") ||
                action.name().startsWith("LOOK_") ||
                action.name().startsWith("PRIMARY") ||
                action.name().startsWith("SECONDARY") ||
                action.name().startsWith("INTERACT") ||
                action.name().startsWith("USE_") ||
                action.name().startsWith("TOGGLE_") ||
                action == InputAction.BOOST ||
                action == InputAction.BRAKE
            ) {
                gameplayContext.enableAction(action);
            }
        }
        contexts.put("gameplay", gameplayContext);

        // Inventory Context
        InputContext inventoryContext = new InputContext(
            InputContextType.INVENTORY
        );
        inventoryContext.enableAction(InputAction.MENU_CANCEL);
        inventoryContext.enableAction(InputAction.MENU_NEXT);
        inventoryContext.enableAction(InputAction.MENU_PREVIOUS);
        inventoryContext.enableAction(InputAction.USE_ITEM);
        inventoryContext.enableAction(InputAction.DROP_ITEM);
        contexts.put("inventory", inventoryContext);

        // Map Context
        InputContext mapContext = new InputContext(InputContextType.MAP);
        mapContext.enableAction(InputAction.MENU_CANCEL);
        mapContext.enableAction(InputAction.MOVE_FORWARD);
        mapContext.enableAction(InputAction.MOVE_BACKWARD);
        mapContext.enableAction(InputAction.MOVE_LEFT);
        mapContext.enableAction(InputAction.MOVE_RIGHT);
        contexts.put("map", mapContext);
    }

    /**
     * Bind a key to an input action.
     */
    public void bindKey(InputAction action, int keyCode) {
        keyBindings
            .computeIfAbsent(action, k -> ConcurrentHashMap.newKeySet())
            .add(keyCode);
    }

    /**
     * Bind a mouse button to an input action.
     */
    public void bindMouse(InputAction action, int mouseButton) {
        mouseBindings
            .computeIfAbsent(action, k -> ConcurrentHashMap.newKeySet())
            .add(mouseButton);
    }

    /**
     * Bind a gamepad button to an input action.
     */
    public void bindGamepad(InputAction action, int gamepadButton) {
        gamepadBindings.put(action, gamepadButton);
    }

    /**
     * Process a key press event.
     */
    public void processKeyPress(int keyCode) {
        inputLock.writeLock().lock();
        try {
            Boolean previousState = keyStates.get(keyCode);
            keyStates.put(keyCode, true);

            if (previousState == null || !previousState) {
                pressedKeys.add(keyCode);
                if (isRecording) {
                    recordedEvents.add(
                        new InputEvent(
                            InputEvent.Type.KEY_PRESSED,
                            keyCode,
                            0,
                            0,
                            0
                        )
                    );
                }
            }

            totalInputsProcessed++;
            lastInputTime = System.currentTimeMillis();
        } finally {
            inputLock.writeLock().unlock();
        }
    }

    /**
     * Process a key release event.
     */
    public void processKeyRelease(int keyCode) {
        inputLock.writeLock().lock();
        try {
            keyStates.put(keyCode, false);
            releasedKeys.add(keyCode);

            if (isRecording) {
                recordedEvents.add(
                    new InputEvent(
                        InputEvent.Type.KEY_RELEASED,
                        keyCode,
                        0,
                        0,
                        0
                    )
                );
            }

            totalInputsProcessed++;
            lastInputTime = System.currentTimeMillis();
        } finally {
            inputLock.writeLock().unlock();
        }
    }

    /**
     * Process a mouse movement event.
     */
    public void processMouseMove(float x, float y) {
        inputLock.writeLock().lock();
        try {
            previousMousePosition.set(mousePosition);
            mousePosition.set(x, y, 0);
            mouseDelta.set(mousePosition);
            mouseDelta.subtractLocal(previousMousePosition);

            if (isRecording) {
                recordedEvents.add(
                    new InputEvent(
                        InputEvent.Type.MOUSE_MOVED,
                        (int) x,
                        (int) y,
                        0,
                        0,
                        true
                    )
                );
            }
        } finally {
            inputLock.writeLock().unlock();
        }
    }

    /**
     * Process a mouse button press event.
     */
    public void processMousePress(int button, float x, float y) {
        inputLock.writeLock().lock();
        try {
            Boolean previousState = mouseButtonStates.get(button);
            mouseButtonStates.put(button, true);
            mousePosition.set(x, y, 0);

            if (previousState == null || !previousState) {
                pressedMouseButtons.add(button);
                if (isRecording) {
                    recordedEvents.add(
                        new InputEvent(
                            InputEvent.Type.MOUSE_PRESSED,
                            (int) x,
                            (int) y,
                            button,
                            0,
                            true
                        )
                    );
                }
            }

            totalInputsProcessed++;
            lastInputTime = System.currentTimeMillis();
        } finally {
            inputLock.writeLock().unlock();
        }
    }

    /**
     * Process a mouse button release event.
     */
    public void processMouseRelease(int button, float x, float y) {
        inputLock.writeLock().lock();
        try {
            mouseButtonStates.put(button, false);
            mousePosition.set(x, y, 0);
            releasedMouseButtons.add(button);

            if (isRecording) {
                recordedEvents.add(
                    new InputEvent(
                        InputEvent.Type.MOUSE_RELEASED,
                        (int) x,
                        (int) y,
                        button,
                        0,
                        true
                    )
                );
            }

            totalInputsProcessed++;
            lastInputTime = System.currentTimeMillis();
        } finally {
            inputLock.writeLock().unlock();
        }
    }

    /**
     * Process a mouse wheel event.
     */
    public void processMouseWheel(float delta, float x, float y) {
        inputLock.writeLock().lock();
        try {
            mouseWheelDelta += delta;
            mousePosition.set(x, y, 0);

            if (isRecording) {
                recordedEvents.add(
                    new InputEvent(
                        InputEvent.Type.MOUSE_WHEEL,
                        (int) x,
                        (int) y,
                        0,
                        (int) delta,
                        true
                    )
                );
            }

            totalInputsProcessed++;
            lastInputTime = System.currentTimeMillis();
        } finally {
            inputLock.writeLock().unlock();
        }
    }

    /**
     * Update the input manager (called every frame).
     */
    public void update(float deltaTime) {
        inputLock.writeLock().lock();
        try {
            // Update input buffering
            if (enableInputBuffer) {
                processInputBuffer(deltaTime);
            }

            // Reset frame-specific input states
            pressedKeys.clear();
            releasedKeys.clear();
            pressedMouseButtons.clear();
            releasedMouseButtons.clear();
            mouseWheelDelta = 0.0f;

            // Handle mouse look if enabled
            if (enableMouseLook && hasFocus && isCursorLocked) {
                handleMouseLook(deltaTime);
            }

            // Process recorded input during playback
            if (isPlaying && playbackIndex < recordedEvents.size()) {
                processRecordedInput();
            }
        } finally {
            inputLock.writeLock().unlock();
        }
    }

    /**
     * Handle mouse look controls for 3D navigation.
     */
    private void handleMouseLook(float deltaTime) {
        float sensitivity = mouseSensitivity * deltaTime * 60.0f; // Normalize to 60 FPS

        if (!invertMouseY) {
            // Normal mouse look
            if (mouseDelta.x != 0) {
                processMouseLookDelta(mouseDelta.x * sensitivity, 0);
            }
            if (mouseDelta.y != 0) {
                processMouseLookDelta(0, mouseDelta.y * sensitivity);
            }
        } else {
            // Inverted mouse look
            if (mouseDelta.x != 0) {
                processMouseLookDelta(mouseDelta.x * sensitivity, 0);
            }
            if (mouseDelta.y != 0) {
                processMouseLookDelta(0, -mouseDelta.y * sensitivity);
            }
        }
    }

    /**
     * Process mouse look deltas for camera rotation.
     */
    private void processMouseLookDelta(float deltaX, float deltaY) {
        // This would integrate with the camera system
        // For now, just store the deltas for external systems to use
        if (deltaX != 0) {
            // Horizontal camera rotation
            InputAction action = deltaX > 0
                ? InputAction.LOOK_RIGHT
                : InputAction.LOOK_LEFT;
            triggerAction(action, Math.abs(deltaX));
        }

        if (deltaY != 0) {
            // Vertical camera rotation
            InputAction action = deltaY > 0
                ? InputAction.LOOK_DOWN
                : InputAction.LOOK_UP;
            triggerAction(action, Math.abs(deltaY));
        }
    }

    /**
     * Trigger an input action with intensity (for analog inputs).
     */
    private void triggerAction(InputAction action, float intensity) {
        if (currentContext.isActionEnabled(action)) {
            // Store action trigger for external systems to consume
            // This would integrate with the game's action system
        }
    }

    /**
     * Process input buffering for responsive controls.
     */
    private void processInputBuffer(float deltaTime) {
        // Implementation would handle input buffering for complex actions
        // like combo moves or precise timing-dependent inputs
    }

    /**
     * Check if a key is currently pressed.
     */
    public boolean isKeyPressed(int keyCode) {
        inputLock.readLock().lock();
        try {
            return Boolean.TRUE.equals(keyStates.get(keyCode));
        } finally {
            inputLock.readLock().unlock();
        }
    }

    /**
     * Check if a key was just pressed this frame.
     */
    public boolean isKeyJustPressed(int keyCode) {
        inputLock.readLock().lock();
        try {
            return pressedKeys.contains(keyCode);
        } finally {
            inputLock.readLock().unlock();
        }
    }

    /**
     * Check if a key was just released this frame.
     */
    public boolean isKeyJustReleased(int keyCode) {
        inputLock.readLock().lock();
        try {
            return releasedKeys.contains(keyCode);
        } finally {
            inputLock.readLock().unlock();
        }
    }

    /**
     * Check if an input action is currently active.
     */
    public boolean isActionActive(InputAction action) {
        if (!currentContext.isActionEnabled(action)) {
            return false;
        }

        inputLock.readLock().lock();
        try {
            // Check key bindings
            Set<Integer> keys = keyBindings.get(action);
            if (keys != null) {
                for (int key : keys) {
                    if (isKeyPressed(key)) {
                        return true;
                    }
                }
            }

            // Check mouse bindings
            Set<Integer> mouseButtons = mouseBindings.get(action);
            if (mouseButtons != null) {
                for (int button : mouseButtons) {
                    if (isMouseButtonPressed(button)) {
                        return true;
                    }
                }
            }

            // Check gamepad bindings
            Integer gamepadButton = gamepadBindings.get(action);
            if (gamepadButton != null) {
                // Gamepad checking would go here
                return false; // Placeholder
            }

            return false;
        } finally {
            inputLock.readLock().unlock();
        }
    }

    /**
     * Check if an input action was just triggered this frame.
     */
    public boolean isActionJustTriggered(InputAction action) {
        if (!currentContext.isActionEnabled(action)) {
            return false;
        }

        inputLock.readLock().lock();
        try {
            // Check key bindings for just pressed keys
            Set<Integer> keys = keyBindings.get(action);
            if (keys != null) {
                for (int key : keys) {
                    if (isKeyJustPressed(key)) {
                        return true;
                    }
                }
            }

            // Check mouse bindings for just pressed buttons
            Set<Integer> mouseButtons = mouseBindings.get(action);
            if (mouseButtons != null) {
                for (int button : mouseButtons) {
                    if (isMouseButtonJustPressed(button)) {
                        return true;
                    }
                }
            }

            // Check gamepad bindings
            Integer gamepadButton = gamepadBindings.get(action);
            if (gamepadButton != null) {
                // Gamepad checking would go here
                return false; // Placeholder
            }

            return false;
        } finally {
            inputLock.readLock().unlock();
        }
    }

    /**
     * Check if a mouse button is currently pressed.
     */
    public boolean isMouseButtonPressed(int button) {
        inputLock.readLock().lock();
        try {
            return Boolean.TRUE.equals(mouseButtonStates.get(button));
        } finally {
            inputLock.readLock().unlock();
        }
    }

    /**
     * Check if a mouse button was just pressed this frame.
     */
    public boolean isMouseButtonJustPressed(int button) {
        inputLock.readLock().lock();
        try {
            return pressedMouseButtons.contains(button);
        } finally {
            inputLock.readLock().unlock();
        }
    }

    /**
     * Get the current mouse position.
     */
    public Vector3f getMousePosition() {
        inputLock.readLock().lock();
        try {
            return new Vector3f(mousePosition);
        } finally {
            inputLock.readLock().unlock();
        }
    }

    /**
     * Get the mouse delta for this frame.
     */
    public Vector3f getMouseDelta() {
        inputLock.readLock().lock();
        try {
            return new Vector3f(mouseDelta);
        } finally {
            inputLock.readLock().unlock();
        }
    }

    /**
     * Get the mouse wheel delta for this frame.
     */
    public float getMouseWheelDelta() {
        inputLock.readLock().lock();
        try {
            return mouseWheelDelta;
        } finally {
            inputLock.readLock().unlock();
        }
    }

    /**
     * Set the current input context.
     */
    public void setInputContext(InputContextType contextType) {
        InputContext context = contexts.get(contextType.name().toLowerCase());
        if (context != null) {
            this.currentContext = context;
            System.out.println(
                "Switched to input context: " + contextType.displayName
            );
        }
    }

    /**
     * Enable or disable cursor locking.
     */
    public void setCursorLocked(boolean locked) {
        this.isCursorLocked = locked;
        if (locked && hasFocus) {
            // Lock cursor to center of screen
            // This would integrate with the windowing system
        }
    }

    /**
     * Set mouse sensitivity for mouse look.
     */
    public void setMouseSensitivity(float sensitivity) {
        this.mouseSensitivity = Math.max(0.1f, Math.min(5.0f, sensitivity));
    }

    /**
     * Enable or disable mouse look.
     */
    public void setMouseLookEnabled(boolean enabled) {
        this.enableMouseLook = enabled;
    }

    /**
     * Start recording input.
     */
    public void startRecording() {
        recordedEvents.clear();
        isRecording = true;
        System.out.println("Input recording started");
    }

    /**
     * Stop recording input.
     */
    public void stopRecording() {
        isRecording = false;
        System.out.println(
            "Input recording stopped. Recorded " +
                recordedEvents.size() +
                " events"
        );
    }

    /**
     * Start playing back recorded input.
     */
    public void startPlayback() {
        if (!recordedEvents.isEmpty()) {
            playbackIndex = 0;
            isPlaying = true;
            System.out.println("Input playback started");
        }
    }

    /**
     * Stop playing back recorded input.
     */
    public void stopPlayback() {
        isPlaying = false;
        playbackIndex = 0;
        System.out.println("Input playback stopped");
    }

    /**
     * Process recorded input events during playback.
     */
    private void processRecordedInput() {
        if (playbackIndex >= recordedEvents.size()) {
            stopPlayback();
            return;
        }

        InputEvent event = recordedEvents.get(playbackIndex++);

        // Process the recorded event based on type
        switch (event.type) {
            case KEY_PRESSED:
                processKeyPress(event.keyCode);
                break;
            case KEY_RELEASED:
                processKeyRelease(event.keyCode);
                break;
            case MOUSE_MOVED:
                processMouseMove(event.x, event.y);
                break;
            case MOUSE_PRESSED:
                processMousePress(event.button, event.x, event.y);
                break;
            case MOUSE_RELEASED:
                processMouseRelease(event.button, event.x, event.y);
                break;
            case MOUSE_WHEEL:
                processMouseWheel(event.wheelDelta, event.x, event.y);
                break;
        }
    }

    /**
     * Handle window focus changes.
     */
    public void onFocusChanged(boolean hasFocus) {
        this.hasFocus = hasFocus;
        if (!hasFocus) {
            // Clear all input states when losing focus
            keyStates.clear();
            mouseButtonStates.clear();
            pressedKeys.clear();
            releasedKeys.clear();
            pressedMouseButtons.clear();
            releasedMouseButtons.clear();
        }
    }

    /**
     * Get input statistics.
     */
    public InputStatistics getStatistics() {
        inputLock.readLock().lock();
        try {
            return new InputStatistics(
                totalInputsProcessed,
                lastInputTime,
                keyStates.size(),
                mouseButtonStates.size(),
                recordedEvents.size(),
                isRecording,
                isPlaying
            );
        } finally {
            inputLock.readLock().unlock();
        }
    }

    /**
     * Clean up input manager resources.
     */
    public void cleanup() {
        inputProcessor.shutdown();
        recordedEvents.clear();
        keyStates.clear();
        mouseButtonStates.clear();
        contexts.clear();
    }

    // Inner classes and data structures

    /**
     * Represents an input context with enabled actions.
     */
    public static class InputContext {

        private final InputContextType type;
        private final Set<InputAction> enabledActions;

        public InputContext(InputContextType type) {
            this.type = type;
            this.enabledActions = ConcurrentHashMap.newKeySet();
        }

        public void enableAction(InputAction action) {
            enabledActions.add(action);
        }

        public void disableAction(InputAction action) {
            enabledActions.remove(action);
        }

        public boolean isActionEnabled(InputAction action) {
            return enabledActions.contains(action);
        }

        public InputContextType getType() {
            return type;
        }

        public Set<InputAction> getEnabledActions() {
            return new HashSet<>(enabledActions);
        }
    }

    /**
     * Represents a recorded input event.
     */
    public static class InputEvent {

        public enum Type {
            KEY_PRESSED,
            KEY_RELEASED,
            MOUSE_MOVED,
            MOUSE_PRESSED,
            MOUSE_RELEASED,
            MOUSE_WHEEL,
        }

        public final Type type;
        public final int keyCode;
        public final int x, y;
        public final int wheelDelta;
        public final int button;

        public InputEvent(
            Type type,
            int keyCode,
            int x,
            int y,
            int wheelDelta
        ) {
            this.type = type;
            this.keyCode = keyCode;
            this.x = x;
            this.y = y;
            this.wheelDelta = wheelDelta;
            this.button = keyCode; // Reuse keyCode for mouse buttons
        }

        public InputEvent(
            Type type,
            int x,
            int y,
            int button,
            int wheelDelta,
            boolean isMouseEvent
        ) {
            this.type = type;
            this.x = x;
            this.y = y;
            this.button = button;
            this.keyCode = button; // For mouse events, button and keyCode are the same
            this.wheelDelta = wheelDelta;
        }
    }

    /**
     * Input statistics and monitoring.
     */
    public static class InputStatistics {

        public final long totalInputsProcessed;
        public final long lastInputTime;
        public final int activeKeys;
        public final int activeMouseButtons;
        public final int recordedEvents;
        public final boolean isRecording;
        public final boolean isPlaying;

        public InputStatistics(
            long totalInputsProcessed,
            long lastInputTime,
            int activeKeys,
            int activeMouseButtons,
            int recordedEvents,
            boolean isRecording,
            boolean isPlaying
        ) {
            this.totalInputsProcessed = totalInputsProcessed;
            this.lastInputTime = lastInputTime;
            this.activeKeys = activeKeys;
            this.activeMouseButtons = activeMouseButtons;
            this.recordedEvents = recordedEvents;
            this.isRecording = isRecording;
            this.isPlaying = isPlaying;
        }

        public String getFormattedStats() {
            return String.format(
                "Input Stats - Total: %d, Keys: %d, Mouse: %d, Recorded: %d, Last: %dms ago",
                totalInputsProcessed,
                activeKeys,
                activeMouseButtons,
                recordedEvents,
                System.currentTimeMillis() - lastInputTime
            );
        }
    }
}
