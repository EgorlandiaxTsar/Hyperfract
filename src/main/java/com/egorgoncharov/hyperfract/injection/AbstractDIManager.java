package com.egorgoncharov.hyperfract.injection;

import com.egorgoncharov.hyperfract.exception.DIException;
import com.egorgoncharov.hyperfract.injection.listener.DIListener;
import com.egorgoncharov.hyperfract.util.ErrorCollector;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Slf4j
public abstract class AbstractDIManager {
    protected final Map<Class<?>, Object> singletons = new ConcurrentHashMap<>();
    protected final List<DIListener> listeners = new CopyOnWriteArrayList<>();
    protected final Set<Object> instances = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));

    public <T> void makeSingleton(Class<T> klass, T instance) {
        singletons.put(klass, instance);
        addInstance(instance);
        log.debug("Made {} ({}) singleton", klass, System.identityHashCode(instance));
    }

    public void addInstance(Object instance) {
        instances.add(instance);
        log.trace("Added {} to managed instances", System.identityHashCode(instance));
    }

    public void wire(Object instance) throws DIException {
        log.trace("Wiring {}", System.identityHashCode(instance));
        try (ErrorCollector<DIException> errors = new ErrorCollector<>()) {
            for (DIListener listener : listeners) errors.run(() -> listener.onWire(instance, this));
        }
    }

    @SuppressWarnings("unchecked")
    public <T> T getSingleton(Class<T> klass) {
        return (T) singletons.get(klass);
    }

    public void addListener(DIListener listener) {
        listeners.add(listener);
        log.debug("Registered DI listener: {}", listener.getClass());
    }

    public void addListener(DIListener listener, int priority) {
        int index = Math.clamp(priority, 0, listeners.size());
        listeners.add(index, listener);
        log.debug("Registered DI listener: {} with priority {}", listener.getClass(), index);
    }

    public void removeListener(DIListener listener) {
        listeners.remove(listener);
    }

    public void scan(Class<?> root) throws DIException {
        scan(root.getPackageName());
    }

    protected abstract void scan(String root) throws DIException;
}
