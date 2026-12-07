package com.egorgoncharov.hyperfract.injection.listener.manager;

import com.egorgoncharov.hyperfract.exception.DIException;
import com.egorgoncharov.hyperfract.fractal.Fractal;
import com.egorgoncharov.hyperfract.injection.AbstractDIManager;
import com.egorgoncharov.hyperfract.injection.annotation.FractalEventsResolvers;
import com.egorgoncharov.hyperfract.util.ErrorCollector;
import com.egorgoncharov.hyperfract.util.ReflectionUtils;
import com.egorgoncharov.hyperfract.window.event.AbstractEventsResolver;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class EventsResolverRegistryDIListener extends AbstractEntityManagerDIListener {
    private final Map<Class<? extends Fractal<?>>, AbstractEventsResolver<?>> registry = new ConcurrentHashMap<>();
    private final Map<Class<?>, AbstractEventsResolver<?>> resolverCache = new ConcurrentHashMap<>();

    public EventsResolverRegistryDIListener() {
        super(Fractal.class, Map.class, com.egorgoncharov.hyperfract.injection.annotation.EventsResolver.class, FractalEventsResolvers.class);
    }

    public Map<Class<? extends Fractal<?>>, AbstractEventsResolver<?>> getRegistry() {
        return Map.copyOf(registry);
    }

    @Override
    protected void entityCreationHandler(Class<?> klass, AbstractDIManager container) throws DIException {
        com.egorgoncharov.hyperfract.injection.annotation.EventsResolver marker = (com.egorgoncharov.hyperfract.injection.annotation.EventsResolver) klass.getAnnotation(getEntityMarker());
        @SuppressWarnings("unchecked") Class<? extends AbstractEventsResolver<?>> resolverClass = (Class<? extends AbstractEventsResolver<?>>) marker.value();
        if (resolverClass.isInterface() || Modifier.isAbstract(resolverClass.getModifiers())) throw new DIException(resolverClass.getCanonicalName() + " referenced by " + getEntityMarker().getCanonicalName() + " on " + klass.getCanonicalName() + " must be a concrete class");
        AbstractEventsResolver<?> resolverInstance = createResolver(resolverClass, container);
        @SuppressWarnings("unchecked") Class<? extends Fractal<?>> fractalClass = (Class<? extends Fractal<?>>) klass;
        registry.put(fractalClass, resolverInstance);
        log.trace("Bound fractal {} to resolver {}", fractalClass, resolverClass);
    }

    @Override
    protected void entityRegistryInjectionHandler(Object instance, Field field, AbstractDIManager container, ErrorCollector<DIException> errorCollector) {
        errorCollector.run(() -> ReflectionUtils.inject(instance, field, Map.copyOf(registry)));
    }

    private AbstractEventsResolver<?> createResolver(Class<? extends AbstractEventsResolver<?>> resolverClass, AbstractDIManager container) throws DIException {
        AbstractEventsResolver<?> existing = resolverCache.get(resolverClass);
        if (existing != null) return existing;
        synchronized (resolverCache) {
            existing = resolverCache.get(resolverClass);
            if (existing != null) {
                log.trace("Found cached {} resolver", resolverClass);
                return existing;
            }
            try {
                AbstractEventsResolver<?> instance = ReflectionUtils.instantiate(resolverClass);
                container.wire(instance);
                instance.loadConfiguration();
                resolverCache.put(resolverClass, instance);
                container.addInstance(instance);
                log.debug("Created {} resolver", resolverClass);
                return instance;
            } catch (NoSuchMethodException e) {
                throw new DIException(resolverClass.getCanonicalName() + ", a resolver class, must have a no-args constructor", e);
            } catch (InvocationTargetException | InstantiationException | IllegalAccessException e) {
                throw new DIException("Failed to instantiate resolver " + resolverClass.getCanonicalName(), e);
            }
        }
    }
}
