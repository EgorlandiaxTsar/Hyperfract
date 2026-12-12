package com.egorgoncharov.hyperfract.fractal;

import com.egorgoncharov.hyperfract.MainThreadDispatcher;
import com.egorgoncharov.hyperfract.config.Configuration;
import com.egorgoncharov.hyperfract.injection.annotation.InjectConfiguration;
import com.egorgoncharov.hyperfract.injection.annotation.InjectGlfwPointer;
import com.egorgoncharov.hyperfract.injection.annotation.InjectRenderingRouter;
import com.egorgoncharov.hyperfract.rendering.router.AbstractRenderingRouter;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderList;
import com.egorgoncharov.hyperfract.rendering.state.ViewState;
import com.egorgoncharov.hyperfract.window.GlfwPointer;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.LockSupport;

@Slf4j
public abstract class AbstractFractal<T extends ViewState> implements Fractal<T> {
    protected final Class<? extends Fractal<?>> fractalClass;
    protected final AtomicReference<T> currentState = new AtomicReference<>();
    protected final ShaderList shaders;

    private final AtomicBoolean dirty = new AtomicBoolean(true);
    private final AtomicBoolean running = new AtomicBoolean(false);

    @InjectGlfwPointer
    protected GlfwPointer glfwPointer;
    @InjectConfiguration
    protected Configuration configuration;
    @InjectRenderingRouter
    protected AbstractRenderingRouter renderingRouter;
    @Setter
    protected T defaultView;

    public AbstractFractal(Class<? extends Fractal<?>> fractalClass, T defaultView, ShaderList shaders) {
        this.fractalClass = fractalClass;
        this.defaultView = defaultView;
        this.shaders = shaders;
    }

    @Override
    public void start() {
        if (running.get()) return;
        loadConfiguration();
        currentState.set(defaultView);
        running.set(true);
        dirty.set(true);
        Thread.ofVirtual().name("fractal-render-ticker").start(() -> {
            while (running.get()) {
                if (dirty.compareAndSet(true, false)) {
                    T snapshot = currentState.get();
                    if (snapshot != null) MainThreadDispatcher.runOnMainThread(() -> renderingRouter.routeState(currentState.get()));
                }
                LockSupport.parkNanos(1_000_000_000L / Math.max(1, configuration.getMaxFps()));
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
    public void acknowledge() {
        renderingRouter.routeAcknowledge(shaders);
    }

    @Override
    public void stop() {
        running.set(false);
    }

    public void loadConfiguration() {
    }
}
