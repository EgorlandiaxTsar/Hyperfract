package com.egorgoncharov.hyperfract.fractal;

import com.egorgoncharov.hyperfract.MainThreadDispatcher;
import com.egorgoncharov.hyperfract.injection.annotation.GlfwWindowHandle;
import com.egorgoncharov.hyperfract.injection.annotation.RenderingRouter;
import com.egorgoncharov.hyperfract.rendering.router.AbstractRenderingRouter;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderList;
import com.egorgoncharov.hyperfract.rendering.state.ViewState;
import com.egorgoncharov.hyperfract.window.GlfwPointer;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.LockSupport;

@Slf4j
public abstract class AbstractFractal<T extends ViewState> implements Fractal<T> {
    private final AtomicBoolean dirty = new AtomicBoolean(true);
    protected final AtomicReference<T> currentState = new AtomicReference<>();
    protected final T defaultView;
    protected final ShaderList shaders;

    private volatile boolean running = false;

    @GlfwWindowHandle
    protected GlfwPointer glfwPointer;
    @RenderingRouter
    protected AbstractRenderingRouter renderingRouter;

    public AbstractFractal(T defaultView, ShaderList shaders) {
        this.defaultView = defaultView;
        this.shaders = shaders;
        currentState.set(defaultView);
    }

    @Override
    public void start() {
        if (running) return;
        running = true;
        dirty.set(true);
        Thread.ofVirtual().name("fractal-render-ticker").start(() -> {
            while (running) {
                if (dirty.compareAndSet(true, false)) {
                    T snapshot = currentState.get();
                    if (snapshot != null) {
                        MainThreadDispatcher.runOnMainThread(() -> Fractal.super.pushEvent(snapshot));
                    }
                }
                LockSupport.parkNanos(16_000_000L); // ~60 Hz max
            }
        });
        log.info("Starting {} fractal", getClass());
        acknowledge();
        pushEvent(currentState.get());
    }

    @Override
    public void resetView() {
        log.debug("Resetting view on {} fractal", getClass());
        pushEvent(defaultView);
    }

    @Override
    public void pushEvent(T event) {
        currentState.set(event);
        dirty.set(true);
    }

    @Override
    public void stop() {
        running = false;
    }

    @Override
    public ShaderList shaders() {
        return shaders;
    }

    @Override
    public AbstractRenderingRouter renderingRouter() {
        return renderingRouter;
    }
}
