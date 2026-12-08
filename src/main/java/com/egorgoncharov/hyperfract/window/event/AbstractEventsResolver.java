package com.egorgoncharov.hyperfract.window.event;

import com.egorgoncharov.hyperfract.config.Configuration;
import com.egorgoncharov.hyperfract.fractal.Fractal;
import com.egorgoncharov.hyperfract.injection.annotation.GlfwWindowHandle;
import com.egorgoncharov.hyperfract.window.GlfwPointer;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.BitSet;
import java.util.Map;
import java.util.Objects;

import static org.lwjgl.glfw.GLFW.*;

@Slf4j
public abstract class AbstractEventsResolver<T extends Fractal<?>> {
    protected final BitSet pressedKeys = new BitSet(512);
    protected final BitSet pressedButtons = new BitSet(16);
    @com.egorgoncharov.hyperfract.injection.annotation.Configuration
    protected Configuration configuration;
    @GlfwWindowHandle
    protected GlfwPointer glfwPointer;

    @Getter
    protected T target;
    protected double cursorX;
    protected double cursorY;

    @Getter
    protected boolean isCursorLocked = false;
    protected boolean firstCursor = true;

    public final void bindTarget(T target) {
        Objects.requireNonNull(configuration, "Configuration was not injected into " + getClass());
        this.target = Objects.requireNonNull(target, "Target fractal cannot be null");
        log.info("Binding fractal {}", target.getClass());
        resetInputState();
        onTargetBound(target);
    }

    protected void resetInputState() {
        pressedKeys.clear();
        pressedButtons.clear();
        firstCursor = true;
        log.debug("Input state has been reset");
    }

    public final void onKey(int key, int action, int mods) {
        log.trace("Raw GLFW key event -> key={}, action={}, mods={}", key, action, mods);
        if (key < 0 || key >= 512) return;
        if (action == GLFW_PRESS) {
            pressedKeys.set(key);
            onKeyPressed(key, mods);
        } else if (action == GLFW_RELEASE) {
            pressedKeys.clear(key);
            onKeyReleased(key, mods);
        }
    }

    public final void onMouseButton(int button, int action, int mods) {
        log.trace("Raw GLFW mouse button event -> button={}, action={}, mods={}", button, action, mods);
        if (button < 0 || button >= 16) return;
        if (action == GLFW_PRESS) {
            pressedButtons.set(button);
            if (button == GLFW_MOUSE_BUTTON_LEFT) firstCursor = true;
            onMousePressed(button, mods);
        } else {
            pressedButtons.clear(button);
            onMouseReleased(button, mods);
        }
    }

    public final void onCursorMove(double x, double y) {
        if (firstCursor) {
            log.trace("Raw GLFW cursor move event -> x={}, y={}, firstCursor", x, y);
            cursorX = x;
            cursorY = y;
            firstCursor = false;
            return;
        }
        double dx = x - cursorX;
        double dy = y - cursorY;
        cursorX = x;
        cursorY = y;
        log.trace("Raw GLFW cursor move event -> x={}, y={}, dx={}, dy={}", x, y, dx, dy);
        onMouseMove(x, y, dx, dy);
        if (isMouseDown(GLFW_MOUSE_BUTTON_LEFT)) {
            onMouseDrag(GLFW_MOUSE_BUTTON_LEFT, dx, dy);
        } else if (isMouseDown(GLFW_MOUSE_BUTTON_RIGHT)) {
            onMouseDrag(GLFW_MOUSE_BUTTON_RIGHT, dx, dy);
        }
    }

    public final void onCursorEnter(boolean entered) {
        if (!entered) {
            log.trace("Raw GLFW cursor left window");
            firstCursor = true;
        }
    }

    public final void onTick(double delta) {
        if (target != null) onUpdate(delta);
    }

    public final void lockCursor() {
        if (isCursorLocked) return;
        glfwSetInputMode(glfwPointer.pointer(), GLFW_CURSOR, GLFW_CURSOR_DISABLED);
        if (glfwRawMouseMotionSupported()) glfwSetInputMode(glfwPointer.pointer(), GLFW_RAW_MOUSE_MOTION, GLFW_TRUE);
        firstCursor = true;
        isCursorLocked = true;
        log.debug("Mouse cursor locked");
    }

    public final void unlockCursor() {
        if (!isCursorLocked) return;
        glfwSetInputMode(glfwPointer.pointer(), GLFW_CURSOR, GLFW_CURSOR_NORMAL);
        if (glfwRawMouseMotionSupported()) glfwSetInputMode(glfwPointer.pointer(), GLFW_RAW_MOUSE_MOTION, GLFW_FALSE);
        firstCursor = false;
        isCursorLocked = false;
        log.debug("Mouse cursor unlocked");
    }

    public void onScroll(double offsetX, double offsetY) {
    }

    public void onChar(int codepoint) {
    }

    public abstract void loadConfiguration();

    protected void onTargetBound(T target) {
    }

    protected void onKeyPressed(int key, int mods) {
    }

    protected void onKeyReleased(int key, int mods) {
    }

    protected void onMousePressed(int button, int mods) {
    }

    protected void onMouseReleased(int button, int mods) {
    }

    protected void onMouseMove(double x, double y, double dx, double dy) {
    }

    protected void onMouseDrag(int button, double dx, double dy) {
    }

    protected void onUpdate(double delta) {
    }

    protected final boolean isKeyDown(int key) {
        return key >= 0 && key < 512 && pressedKeys.get(key);
    }

    protected final boolean isMouseDown(int button) {
        return button >= 0 && button < 16 && pressedButtons.get(button);
    }

    protected final String extractConfigurationValue(Class<? extends Fractal<?>> fractalClass, String key, String def) {
        Map<String, String> localConfig = configuration.getControls().getFractals().get(fractalClass);
        return localConfig == null || !localConfig.containsKey(key) ? def : localConfig.get(key);
    }
}
