package com.egorgoncharov.hyperfract.fractal.bidimensional;

import com.egorgoncharov.hyperfract.fractal.AbstractFractal;
import com.egorgoncharov.hyperfract.rendering.state.ViewState2D;
import lombok.extern.slf4j.Slf4j;
import org.joml.Vector2d;
import org.joml.Vector2dc;
import org.lwjgl.system.MemoryStack;

import java.math.BigDecimal;
import java.nio.IntBuffer;

import static org.lwjgl.glfw.GLFW.glfwGetWindowSize;

@Slf4j
public abstract class AbstractFractal2D<T extends ViewState2D> extends AbstractFractal<T> implements Fractal2D<T> {
    public AbstractFractal2D(T initialState) {
        super(initialState);
    }

    @Override
    public void panBy(Vector2dc delta) {
        log.trace("Panning by: deltaX={}, deltaY={}", delta.x(), delta.y());
        T state = this.currentState.get();
        double height = getWindowHeight();
        double invZoom = 1.0 / (state.getZoom().doubleValue() * height);
        double angle = state.getRotation().doubleValue();
        double dx = -delta.x() * invZoom;
        double dy = delta.y() * invZoom;
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        Vector2d newCenter = new Vector2d(state.getCenter().x() + (dx * cos - dy * sin), state.getCenter().y() + (dx * sin + dy * cos));
        //noinspection unchecked
        pushEvent((T) state.withCenter(newCenter));
    }

    @Override
    public void zoomBy(BigDecimal factor, Vector2dc zoomHook) {
        log.trace("Zooming by: factor={}, relative({};{})", factor, zoomHook.x(), zoomHook.y());
        T state = this.currentState.get();
        double normX;
        double normY;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer width = stack.mallocInt(1);
            IntBuffer height = stack.mallocInt(1);
            glfwGetWindowSize(glfwPointer.pointer(), width, height);
            double w = Math.max(1, width.get(0));
            double h = Math.max(1, height.get(0));
            normX = (zoomHook.x() - w / 2.0) / h;
            normY = (h / 2.0 - zoomHook.y()) / h;
        }
        double oldZoom = state.getZoom().doubleValue();
        BigDecimal newZoom = state.getZoom().multiply(factor);
        double newZoomDouble = newZoom.doubleValue();
        double angle = state.getRotation().doubleValue();
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        double rx = normX * cos - normY * sin;
        double ry = normX * sin + normY * cos;
        double scaleShift = (1.0 / oldZoom) - (1.0 / newZoomDouble);
        Vector2d newCenter = new Vector2d(state.getCenter().x() + rx * scaleShift, state.getCenter().y() + ry * scaleShift);
        //noinspection unchecked
        pushEvent((T) state.withZoom(newZoom).withCenter(newCenter));
    }

    @Override
    public void rotateBy(BigDecimal delta) {
        log.trace("Rotating by: delta={}", delta);
        T currentState = this.currentState.get();
        //noinspection unchecked
        pushEvent((T) currentState.withRotation(currentState.getRotation().add(delta)));
    }

    private double getWindowHeight() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer width = stack.mallocInt(1);
            IntBuffer height = stack.mallocInt(1);
            glfwGetWindowSize(glfwPointer.pointer(), width, height);
            return Math.max(1, height.get(0));
        }
    }
}
