package com.egorgoncharov.hyperfract.window.event;

import com.egorgoncharov.hyperfract.fractal.tridimensional.Fractal3D;
import org.joml.Quaterniond;
import org.joml.Vector3d;

import java.math.BigDecimal;

import static org.lwjgl.glfw.GLFW.*;

public class EventsResolver3D<T extends Fractal3D<?>> extends AbstractEventsResolver<T> {
    private double scrollSensitivity = 0;
    private double sensitivity = 0;
    private double movementSpeed = 0;

    @Override
    protected void onMousePressed(int button, int mods) {
        if (button == GLFW_MOUSE_BUTTON_LEFT) lockCursor();
    }

    @Override
    protected void onMouseMove(double x, double y, double dx, double dy) {
        if (!isCursorLocked()) return;
        Quaterniond deltaRot = new Quaterniond().rotateY(-dx * sensitivity).rotateX(-dy * sensitivity);
        target.rotateBy(deltaRot);
    }

    @Override
    protected void onUpdate(double delta) {
        double speed = movementSpeed * delta;
        Vector3d move = new Vector3d();
        if (isKeyDown(GLFW_KEY_W)) move.z -= speed;
        if (isKeyDown(GLFW_KEY_S)) move.z += speed;
        if (isKeyDown(GLFW_KEY_A)) move.x -= speed;
        if (isKeyDown(GLFW_KEY_D)) move.x += speed;
        if (isKeyDown(GLFW_KEY_SPACE)) move.y += speed;
        if (isKeyDown(GLFW_KEY_LEFT_SHIFT)) move.y -= speed;
        if (move.lengthSquared() > 0) target.moveBy(move);
    }

    @Override
    protected void onKeyPressed(int key, int mods) {
        if (key == GLFW_KEY_ESCAPE) unlockCursor();
        if (key == GLFW_KEY_R) target.resetView();
    }

    @Override
    public void onScroll(double offsetX, double offsetY) {
        target.stepBy(BigDecimal.valueOf(offsetY * scrollSensitivity));
    }

    @Override
    public void loadConfiguration() {
        scrollSensitivity = configuration.getControls().getTridimensional().getScrollSensitivity();
        sensitivity = configuration.getControls().getTridimensional().getSensitivity();
        movementSpeed = configuration.getControls().getTridimensional().getMovementSpeed();
    }
}
