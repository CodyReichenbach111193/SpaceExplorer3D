package com.spaceexplorer.core;

import com.spaceexplorer.util.Vector3f;

/**
 * Interface for game state management system.
 * Defines the contract for different game states such as main menu, gameplay,
 * inventory management, and paused states. Each state handles its own
 * initialization, updates, rendering, and cleanup operations.
 *
 * @author Space Explorer Development Team
 */
public interface IGameState {
    /**
     * Initialize the game state. Called when the state becomes active.
     * Should set up all necessary resources, UI elements, and game objects.
     *
     * @param gameReference Reference to the main game instance
     */
    void initialize(Object gameReference);

    /**
     * Update the game state logic.
     * Called every frame while this state is active.
     *
     * @param deltaTime The time elapsed since the last frame in seconds
     * @param gameReference Reference to the main game instance
     */
    void update(float deltaTime, Object gameReference);

    /**
     * Render the game state.
     * Called every frame while this state is active.
     * Should handle all rendering operations for this state.
     *
     * @param gameReference Reference to the main game instance
     */
    void render(Object gameReference);

    /**
     * Handle input for this game state.
     * Called during input processing phase.
     *
     * @param gameReference Reference to the main game instance
     */
    void handleInput(Object gameReference);

    /**
     * Called when entering this game state from another state.
     * Use for state-specific setup that needs to happen on transition.
     *
     * @param previousState The state we are transitioning from
     * @param gameReference Reference to the main game instance
     */
    void onStateEnter(Object previousState, Object gameReference);

    /**
     * Called when exiting this game state to another state.
     * Use for state-specific cleanup or state preservation.
     *
     * @param nextState The state we are transitioning to
     * @param gameReference Reference to the main game instance
     */
    void onStateExit(Object nextState, Object gameReference);

    /**
     * Pause the game state. Called when transitioning to a paused state.
     *
     * @param gameReference Reference to the main game instance
     */
    void pause(Object gameReference);

    /**
     * Resume the game state. Called when returning from a paused state.
     *
     * @param gameReference Reference to the main game instance
     */
    void resume(Object gameReference);

    /**
     * Clean up resources used by this game state.
     * Called when the state is being disposed or the game is shutting down.
     *
     * @param gameReference Reference to the main game instance
     */
    void cleanup(Object gameReference);

    /**
     * Check if this game state requires a render update.
     * Optimization flag to skip rendering if not needed.
     *
     * @return true if this state should be rendered, false otherwise
     */
    boolean shouldRender();

    /**
     * Check if this game state should receive input events.
     * Optimization flag to skip input handling if not needed.
     *
     * @return true if this state should handle input, false otherwise
     */
    boolean shouldHandleInput();

    /**
     * Get the camera position for this game state.
     * Used for rendering and audio spatialization.
     *
     * @return The current camera position, or null if no camera
     */
    Vector3f getCameraPosition();

    /**
     * Get the camera rotation for this game state.
     * Used for rendering and input handling.
     *
     * @return The current camera rotation, or null if no camera
     */
    Vector3f getCameraRotation();

    /**
     * Handle window resize events for this game state.
     *
     * @param newWidth The new window width
     * @param newHeight The new window height
     * @param gameReference Reference to the main game instance
     */
    void onWindowResize(int newWidth, int newHeight, Object gameReference);

    /**
     * Handle focus gain/loss events for this game state.
     *
     * @param hasFocus true if window gained focus, false if lost focus
     * @param gameReference Reference to the main game instance
     */
    void onFocusChange(boolean hasFocus, Object gameReference);
}
