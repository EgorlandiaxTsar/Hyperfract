package com.egorgoncharov.hyperfract.window.event.router;

import com.egorgoncharov.hyperfract.fractal.Fractal;
import com.egorgoncharov.hyperfract.injection.annotation.Configuration;
import com.egorgoncharov.hyperfract.injection.annotation.FractalEventsResolvers;
import com.egorgoncharov.hyperfract.injection.annotation.GlfwWindowHandle;
import com.egorgoncharov.hyperfract.window.GlfwPointer;
import com.egorgoncharov.hyperfract.window.event.AbstractEventsResolver;
import lombok.Getter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public abstract class AbstractEventsResolverRouter {
    protected final Map<Class<? extends Fractal<?>>, Fractal<?>> fractalCache = new ConcurrentHashMap<>();

    @Configuration
    protected com.egorgoncharov.hyperfract.config.Configuration configuration;
    @GlfwWindowHandle
    protected GlfwPointer glfwPointer;
    @FractalEventsResolvers
    protected Map<Class<? extends Fractal<?>>, AbstractEventsResolver<?>> resolversRegistry;
    @Getter
    protected Fractal<?> activeFractal;
    @Getter
    protected AbstractEventsResolver<Fractal<?>> activeResolver;
    protected boolean callbacksBound = false;

    public abstract void initialize();

    @SuppressWarnings("unchecked")
    public <T extends Fractal<?>> void switchFractal(Class<T> fractalClass) {
        T fractal = (T) fractalCache.computeIfAbsent(fractalClass, this::instantiateFractal);
        switchFractal(fractal);
    }

    public abstract <T extends Fractal<?>> void switchFractal(T fractal);

    public abstract void tick(double delta);

    protected abstract <T extends Fractal<?>> T instantiateFractal(Class<T> fractalClass);
}
