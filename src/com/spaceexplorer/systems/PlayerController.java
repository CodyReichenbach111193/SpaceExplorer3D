package com.spaceexplorer.systems;

import com.spaceexplorer.util.Vector3f;
import com.spaceexplorer.input.InputManager;

/**
 * Basic player controller for the space exploration game.
 * Handles player movement, controls, and interaction.
 *
 * Minimal stub implementation for compilation.
 *
 * @author Space Explorer Development Team
 */
public class PlayerController {

    private Vector3f position;
    private Vector3f rotation;
    private float speed;
    private InputManager inputManager;
    private boolean isActive;

    public PlayerController(InputManager inputManager) {
        this.inputManager = inputManager;
        this.position = new Vector3f(0, 0, 0);
        this.rotation = new Vector3f(0, 0, 0);
        this.speed = 10.0f;
        this.isActive = true;
    }

    public void update(float deltaTime) {
        if (!isActive) return;

        // Basic movement control
        handleMovement(deltaTime);

        // Basic rotation control
        handleRotation(deltaTime);
    }

    private void handleMovement(float deltaTime) {
        Vector3f moveDirection = new Vector3f(0, 0, 0);

        // Forward/Backward movement
        if (inputManager.isActionActive(InputManager.InputAction.MOVE_FORWARD)) {
            moveDirection.z -= 1;
        }
        if (inputManager.isActionActive(InputManager.InputAction.MOVE_BACKWARD)) {
            moveDirection.z += 1;
        }

        // Left/Right movement
        if (inputManager.isActionActive(InputManager.InputAction.MOVE_LEFT)) {
            moveDirection.x -= 1;
        }
        if (inputManager.isActionActive(InputManager.InputAction.MOVE_RIGHT)) {
            moveDirection.x += 1;
        }

        // Up/Down movement
        if (inputManager.isActionActive(InputManager.InputAction.MOVE_UP)) {
            moveDirection.y += 1;
        }
        if (inputManager.isActionActive(InputManager.InputAction.MOVE_DOWN)) {
            moveDirection.y -= 1;
        }

        // Apply movement
        if (moveDirection.x != 0 || moveDirection.y != 0 || moveDirection.z != 0) {
            moveDirection.normalizeLocal();
            moveDirection.multiplyLocal(speed * deltaTime);
            position.addLocal(moveDirection);
        }
    }

    private void handleRotation(float deltaTime) {
        // Basic mouse look rotation
        Vector3f mouseDelta = inputManager.getMouseDelta();
        if (mouseDelta.x != 0) {
            rotation.y += mouseDelta.x * 0.1f; // Yaw
        }
        if (mouseDelta.y != 0) {
            rotation.x -= mouseDelta.y * 0.1f; // Pitch
        }

        // Clamp pitch to prevent over-rotation
        rotation.x = Math.max(-Math.PI/2, Math.min(Math.PI/2, rotation.x));
    }

    public Vector3f getPosition() {
        return new Vector3f(position);
    }

    public void setPosition(Vector3f position) {
        this.position.set(position);
    }

    public Vector3f getRotation() {
        return new Vector3f(rotation);
    }

    public void setRotation(Vector3f rotation) {
        this.rotation.set(rotation);
    }

    public float getSpeed() {
        return speed;
    }

    public void setSpeed(float speed) {
        this.speed = Math.max(0.1f, speed);
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }

    public boolean isActive() {
        return isActive;
    }

    public void performAction(InputManager.InputAction action) {
        if (!isActive) return;

        switch (action) {
            case PRIMARY_ACTION:
                // Basic primary action stub
                break;
            case SECONDARY_ACTION:
                // Basic secondary action stub
                break;
            case INTERACT:
                // Basic interact stub
                break;
            case USE_ITEM:
                // Basic use item stub
                break;
        }
    }

    public void cleanup() {
        // Basic cleanup stub
        isActive = false;
    }
}
