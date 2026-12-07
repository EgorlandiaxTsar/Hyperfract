package com.egorgoncharov.hyperfract.window.event;

import com.egorgoncharov.hyperfract.fractal.bidimensional.Fractal2D;
import org.joml.Vector2d;

import java.math.BigDecimal;

import static org.lwjgl.glfw.GLFW.*;

public class EventsResolver2D<T extends Fractal2D<?>> extends AbstractEventsResolver<T> {
    private double scrollSensitivity = 0;
    private double rotationSensitivity = 0;

    @Override
    public void onScroll(double offsetX, double offsetY) {
        double factor = Math.pow(scrollSensitivity, offsetY);
        target.zoomBy(BigDecimal.valueOf(factor), new Vector2d(cursorX, cursorY));
    }

    @Override
    public void loadConfiguration() {
        scrollSensitivity = configuration.getControls().getBidimensional().getScrollSensitivity();
        rotationSensitivity = configuration.getControls().getBidimensional().getRotationSensitivity();
    }

    @Override
    protected void onMouseDrag(int button, double dx, double dy) {
        if (button == GLFW_MOUSE_BUTTON_LEFT) target.panBy(new Vector2d(dx, dy));
    }

    @Override
    protected void onUpdate(double delta) {
        double rotationSpeed = rotationSensitivity * delta;
        if (isKeyDown(GLFW_KEY_Q)) target.rotateBy(BigDecimal.valueOf(-rotationSpeed));
        if (isKeyDown(GLFW_KEY_E)) target.rotateBy(BigDecimal.valueOf(rotationSpeed));
    }

    @Override
    protected void onKeyPressed(int key, int mods) {
        if (key == GLFW_KEY_R) target.resetView();
    }
}
