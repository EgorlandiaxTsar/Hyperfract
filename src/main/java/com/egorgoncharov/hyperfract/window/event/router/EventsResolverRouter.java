package com.egorgoncharov.hyperfract.window.event.router;

import com.egorgoncharov.hyperfract.fractal.Fractal;
import com.egorgoncharov.hyperfract.injection.AbstractDIManager;
import com.egorgoncharov.hyperfract.util.KeyCombination;
import com.egorgoncharov.hyperfract.util.ReflectionUtils;
import com.egorgoncharov.hyperfract.window.event.AbstractEventsResolver;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static org.lwjgl.glfw.GLFW.*;

@Slf4j
public class EventsResolverRouter extends AbstractEventsResolverRouter {
    private final AbstractDIManager di;

    public EventsResolverRouter(AbstractDIManager di) {
        this.di = di;
    }

    @SuppressWarnings("resource")
    public void initialize() {
        Objects.requireNonNull(glfwPointer, "GlfwPointer was not injected into " + getClass().getCanonicalName());
        Objects.requireNonNull(resolversRegistry, "Resolver registry was not injected into " + getClass().getCanonicalName());
        Objects.requireNonNull(configuration, "Configuration was not injected into " + getClass().getCanonicalName());
        if (callbacksBound) return;
        long window = glfwPointer.pointer();
        glfwSetKeyCallback(window, (_, key, _, action, mods) -> {
            if (action == GLFW_PRESS && handleFractalSwitchHotkey(key, mods)) return;
            if (activeResolver != null) activeResolver.onKey(key, action, mods);
        });
        glfwSetCharCallback(window, (_, codepoint) -> {
            if (activeResolver != null) activeResolver.onChar(codepoint);
        });
        glfwSetMouseButtonCallback(window, (_, button, action, mods) -> {
            if (activeResolver != null) activeResolver.onMouseButton(button, action, mods);
        });
        glfwSetCursorPosCallback(window, (_, x, y) -> {
            if (activeResolver != null) activeResolver.onCursorMove(x, y);
        });
        glfwSetCursorEnterCallback(window, (_, entered) -> {
            if (activeResolver != null) activeResolver.onCursorEnter(entered);
        });
        glfwSetScrollCallback(window, (_, offsetX, offsetY) -> {
            if (activeResolver != null) activeResolver.onScroll(offsetX, offsetY);
        });
        callbacksBound = true;
        log.info("Initialized events resolver router {}", getClass());
    }

    @SuppressWarnings("unchecked")
    public <T extends Fractal<?>> void switchFractal(T nextFractal) {
        Objects.requireNonNull(nextFractal, "Next fractal cannot be null");
        if (this.activeFractal == nextFractal) return;
        if (activeFractal != null) activeFractal.stop();
        log.info("Switching fractal to {}", nextFractal.getClass());
        if (this.activeResolver != null) this.activeResolver.unlockCursor();
        Class<? extends Fractal<?>> fractalClass = (Class<? extends Fractal<?>>) nextFractal.getClass();
        AbstractEventsResolver<T> resolver = (AbstractEventsResolver<T>) resolversRegistry.get(fractalClass);
        if (resolver == null) throw new IllegalStateException("No @EventsResolver registered for fractal: " + fractalClass.getCanonicalName());
        fractalCache.putIfAbsent(fractalClass, nextFractal);
        resolver.bindTarget(nextFractal);
        this.activeFractal = nextFractal;
        this.activeResolver = (AbstractEventsResolver<Fractal<?>>) resolver;
        nextFractal.start();
    }

    @Override
    public void tick(double delta) {
        if (activeResolver != null) activeResolver.onTick(delta);
    }

    @Override
    protected <T extends Fractal<?>> T instantiateFractal(Class<T> fractalClass) {
        log.debug("Instantiating and wiring fractal {}", fractalClass);
        try {
            T instance = ReflectionUtils.instantiate(fractalClass);
            di.wire(instance);
            return instance;
        } catch (Exception e) {
            throw new RuntimeException("Failed to instantiate fractal " + fractalClass.getCanonicalName() + ". Ensure it declares a no-args constructor.", e);
        }
    }

    private boolean handleFractalSwitchHotkey(int key, int mods) {
        Map<Class<? extends Fractal<?>>, KeyCombination> mapping = configuration.getControls().getFractals()
                .entrySet()
                .stream()
                .map(e -> {
                    try {
                        return Map.entry(e.getKey(), KeyCombination.parse(e.getValue().get("activation-key")));
                    } catch (Exception ex) {
                        //noinspection DataFlowIssue
                        return Map.<Class<? extends Fractal<?>>, KeyCombination>entry(e.getKey(), null);
                    }
                })
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue
                ));
        if (mapping.isEmpty()) return false;
        return mapping.entrySet()
                .stream()
                .anyMatch(entry -> {
                    if (entry.getValue().matches(key, mods)) {
                        log.debug("Fractal switch key detected: key={}, mods={}", key, mods);
                        switchFractal(entry.getKey());
                        return true;
                    }
                    return false;
                });
    }
}
