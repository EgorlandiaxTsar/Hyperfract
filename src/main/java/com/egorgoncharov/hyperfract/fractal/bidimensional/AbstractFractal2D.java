package com.egorgoncharov.hyperfract.fractal.bidimensional;

import com.egorgoncharov.hyperfract.config.Configuration;
import com.egorgoncharov.hyperfract.fractal.AbstractFractal;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderList;
import com.egorgoncharov.hyperfract.rendering.state.bidimensional.ViewState2D;
import lombok.extern.slf4j.Slf4j;
import org.joml.Vector2dc;
import org.lwjgl.system.MemoryStack;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.nio.IntBuffer;

import static org.lwjgl.glfw.GLFW.glfwGetWindowSize;

@Slf4j
public abstract class AbstractFractal2D<T extends ViewState2D> extends AbstractFractal<T> implements Fractal2D<T> {
    protected static final MathContext MATH_CTX = MathContext.DECIMAL128;
    protected static final BigDecimal MIN_ZOOM = new BigDecimal("1E-10");
    protected static final BigDecimal MAX_ZOOM = new BigDecimal("1E36");
    protected static final BigDecimal TWO_PI = BigDecimal.valueOf(Math.PI * 2.0);

    protected static String DEFAULT_CENTER_X_KEY = "x";
    protected static String DEFAULT_CENTER_Y_KEY = "y";
    protected static String DEFAULT_ROTATION_KEY = "rotation";
    protected static String DEFAULT_ZOOM_KEY = "zoom";

    protected BigDecimal defaultCenterX;
    protected BigDecimal defaultCenterY;
    protected BigDecimal defaultRotation;
    protected BigDecimal defaultZoom;

    protected AbstractFractal2D(Class<? extends Fractal2D<?>> fractalClass, T defaultView, ShaderList shaders) {
        super(fractalClass, defaultView, shaders);
    }

    @Override
    public void panBy(Vector2dc delta) {
        log.trace("Panning by: deltaX={}, deltaY={}", delta.x(), delta.y());
        T state = this.currentState.get();
        MathContext mc = dynamicMathContext(state.getZoom());
        BigDecimal height = BigDecimal.valueOf(Math.max(1, getWindowHeight()));
        BigDecimal denominator = state.getZoom().multiply(height, mc);
        if (denominator.compareTo(BigDecimal.ZERO) == 0) return;
        BigDecimal invZoom = BigDecimal.ONE.divide(denominator, mc);
        BigDecimal dx = BigDecimal.valueOf(-delta.x()).multiply(invZoom, mc);
        BigDecimal dy = BigDecimal.valueOf(delta.y()).multiply(invZoom, mc);
        double angle = state.getRotation().doubleValue();
        BigDecimal rotX = rotateX(-angle, dx, dy);
        BigDecimal rotY = rotateY(-angle, dx, dy);
        //noinspection unchecked
        pushEvent((T) state.withCenter(state.getCenterX().add(rotX, mc), state.getCenterY().add(rotY, mc)));
    }

    @Override
    public void zoomBy(BigDecimal factor, Vector2dc zoomHook) {
        log.trace("Zooming by: factor={}, relative({};{})", factor, zoomHook.x(), zoomHook.y());
        if (factor == null || factor.compareTo(BigDecimal.ZERO) <= 0) return;
        T state = this.currentState.get();
        MathContext mc = dynamicMathContext(state.getZoom());
        BigDecimal oldZoom = state.getZoom();
        BigDecimal newZoom = oldZoom.multiply(factor, mc);
        if (newZoom.compareTo(MAX_ZOOM) > 0) newZoom = MAX_ZOOM;
        if (newZoom.compareTo(MIN_ZOOM) < 0) newZoom = MIN_ZOOM;
        if (newZoom.compareTo(oldZoom) == 0) return;
        BigDecimal normX;
        BigDecimal normY;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer width = stack.mallocInt(1);
            IntBuffer height = stack.mallocInt(1);
            glfwGetWindowSize(glfwPointer.pointer(), width, height);
            BigDecimal w = BigDecimal.valueOf(Math.max(1, width.get(0)));
            BigDecimal h = BigDecimal.valueOf(Math.max(1, height.get(0)));
            BigDecimal half = new BigDecimal("0.5");
            normX = BigDecimal.valueOf(zoomHook.x()).subtract(w.multiply(half, mc), mc).divide(h, mc);
            normY = h.multiply(half, mc).subtract(BigDecimal.valueOf(zoomHook.y()), mc).divide(h, mc);
        }
        double angle = state.getRotation().doubleValue();
        BigDecimal rx = rotateX(-angle, normX, normY);
        BigDecimal ry = rotateY(-angle, normX, normY);
        BigDecimal invOld = BigDecimal.ONE.divide(oldZoom, mc);
        BigDecimal invNew = BigDecimal.ONE.divide(newZoom, mc);
        BigDecimal scaleShift = invOld.subtract(invNew, mc);
        //noinspection unchecked
        pushEvent((T) state.withZoom(newZoom).withCenter(state.getCenterX().add(rx.multiply(scaleShift, mc)), state.getCenterY().add(ry.multiply(scaleShift, mc))));
    }

    @Override
    public void rotateBy(BigDecimal delta) {
        log.trace("Rotating by: delta={}", delta);
        T currentState = this.currentState.get();
        BigDecimal wrapped = currentState.getRotation().add(delta, MATH_CTX).remainder(TWO_PI, MATH_CTX);
        //noinspection unchecked
        pushEvent((T) currentState.withRotation(wrapped));
    }

    @Override
    public void loadConfiguration() {
        super.loadConfiguration();
        defaultCenterX = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_CENTER_X_KEY,
                BigDecimal::new,
                Configuration.reportMalformedConfigurationKey(DEFAULT_CENTER_X_KEY, BigDecimal.ZERO)
        );
        defaultCenterY = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_CENTER_Y_KEY,
                BigDecimal::new,
                Configuration.reportMalformedConfigurationKey(DEFAULT_CENTER_Y_KEY, BigDecimal.ZERO)
        );
        defaultRotation = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_ROTATION_KEY,
                v -> new BigDecimal(Math.toRadians(Double.parseDouble(v))),
                Configuration.reportMalformedConfigurationKey(DEFAULT_ROTATION_KEY, BigDecimal.ZERO)
        );
        defaultZoom = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_ZOOM_KEY,
                BigDecimal::new,
                Configuration.reportMalformedConfigurationKey(DEFAULT_ZOOM_KEY, new BigDecimal("0.1"))
        );
        //noinspection unchecked
        setDefaultView((T) defaultView
                .withCenter(defaultCenterX, defaultCenterY)
                .withRotation(defaultRotation)
                .withZoom(defaultZoom));
    }

    protected double getWindowHeight() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer width = stack.mallocInt(1);
            IntBuffer height = stack.mallocInt(1);
            glfwGetWindowSize(glfwPointer.pointer(), width, height);
            return Math.max(1, height.get(0));
        }
    }

    protected BigDecimal rotateX(double angle, BigDecimal normX, BigDecimal normY) {
        BigDecimal cos = BigDecimal.valueOf(Math.cos(angle));
        BigDecimal sin = BigDecimal.valueOf(Math.sin(angle));
        return normX.multiply(cos, MATH_CTX).subtract(normY.multiply(sin, MATH_CTX), MATH_CTX);
    }

    protected BigDecimal rotateY(double angle, BigDecimal normX, BigDecimal normY) {
        BigDecimal cos = BigDecimal.valueOf(Math.cos(angle));
        BigDecimal sin = BigDecimal.valueOf(Math.sin(angle));
        return normX.multiply(sin, MATH_CTX).add(normY.multiply(cos, MATH_CTX), MATH_CTX);
    }

    protected static MathContext dynamicMathContext(BigDecimal zoom) {
        int zoomDigits = Math.max(0, zoom.precision() - zoom.scale());
        return new MathContext(Math.max(34, zoomDigits + 30), RoundingMode.HALF_EVEN);
    }
}
