package com.egorgoncharov.hyperfract.window.event;

import com.egorgoncharov.hyperfract.config.Configuration;
import com.egorgoncharov.hyperfract.fractal.bidimensional.Fractal2D;
import com.egorgoncharov.hyperfract.util.KeyCombination;
import org.joml.Vector2d;

import java.math.BigDecimal;

import static org.lwjgl.glfw.GLFW.GLFW_KEY_R;
import static org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_LEFT;

public class EventsResolver2D<T extends Fractal2D<?>> extends AbstractEventsResolver<T> {
    protected double scrollSensitivity = 0;
    protected double rotationSensitivity = 0;
    protected KeyCombination rotateForwardModifier;
    protected KeyCombination rotateBackwardModifier;

    @Override
    public void loadConfiguration() {
        Configuration.BidimensionalConfig bidimensionalConfig = configuration.getControls().getBidimensional();
        scrollSensitivity = bidimensionalConfig.getScrollSensitivity();
        rotationSensitivity = bidimensionalConfig.getRotationSensitivity();
        rotateForwardModifier = bidimensionalConfig.getRotateForward();
        rotateBackwardModifier = bidimensionalConfig.getRotateBackward();
    }

    @Override
    public void onScroll(double offsetX, double offsetY) {
        double factor = Math.pow(scrollSensitivity, offsetY);
        target.zoomBy(BigDecimal.valueOf(factor), new Vector2d(cursorX, cursorY));
    }

    @Override
    protected void onMouseDrag(int button, double dx, double dy) {
        if (button == GLFW_MOUSE_BUTTON_LEFT) target.panBy(new Vector2d(dx, dy));
    }

    @Override
    protected void onUpdate(double delta) {
        double rotationSpeed = rotationSensitivity * delta;
        if (rotateForwardModifier.isDown(pressedKeys)) target.rotateBy(BigDecimal.valueOf(-rotationSpeed));
        if (rotateBackwardModifier.isDown(pressedKeys)) target.rotateBy(BigDecimal.valueOf(rotationSpeed));
    }

    @Override
    protected void onKeyPressed(int key, int mods) {
        if (key == GLFW_KEY_R) target.resetView();
    }
}
