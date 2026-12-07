package com.egorgoncharov.hyperfract.injection.listener.manager;

import com.egorgoncharov.hyperfract.exception.DIException;
import com.egorgoncharov.hyperfract.injection.AbstractDIManager;
import com.egorgoncharov.hyperfract.injection.listener.DIListener;
import com.egorgoncharov.hyperfract.util.ErrorCollector;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

@Slf4j
@Getter
public abstract class AbstractEntityManagerDIListener implements DIListener {
    private final Class<?> entityClass;
    private final Class<?> entityRegistryClass;
    private final Class<? extends Annotation> entityMarker;
    private final Class<? extends Annotation> entityRegistryMarker;

    protected AbstractEntityManagerDIListener(Class<?> entityClass, Class<?> entityRegistryClass, Class<? extends Annotation> entityMarker, Class<? extends Annotation> entityRegistryMarker) {
        this.entityClass = entityClass;
        this.entityRegistryClass = entityRegistryClass;
        this.entityMarker = entityMarker;
        this.entityRegistryMarker = entityRegistryMarker;
    }

    @Override
    public void onDiscover(Class<?> klass, AbstractDIManager container) throws DIException {
        if (!klass.isAnnotationPresent(entityMarker)) return;
        if (klass.isInterface() || Modifier.isAbstract(klass.getModifiers())) throw new DIException(klass.getCanonicalName() + " is not a concrete implementation and cannot be annotated with " + entityMarker.getCanonicalName());
        if (!entityClass.isAssignableFrom(klass)) throw new DIException(klass.getCanonicalName() + " cannot be annotated with " + entityMarker.getCanonicalName() + " if it does not implement " + entityClass.getCanonicalName());
        log.debug("Creating instance of {} annotated with {}", klass, entityMarker);
        entityCreationHandler(klass, container);
    }

    @Override
    public void onWire(Object instance, AbstractDIManager container) throws DIException {
        try (ErrorCollector<DIException> errors = new ErrorCollector<>()) {
            Class<?> current = instance.getClass();
            while (current != null && current != Object.class) {
                for (Field field : current.getDeclaredFields()) {
                    if (!field.isAnnotationPresent(entityRegistryMarker)) continue;
                    if (!field.getType().isAssignableFrom(entityRegistryClass)) {
                        errors.add(new DIException("Field " + instance.getClass().getCanonicalName() + ":" + field.getName() + " is annotated with " + entityRegistryMarker.getCanonicalName() + " but does not have the correct datatype " + entityRegistryClass.getCanonicalName() + " (or its implementations)"));
                        continue;
                    }
                    log.debug("Found field {}:{} annotated with {}, injecting {}", current, field.getName(), entityRegistryMarker, entityRegistryClass);
                    entityRegistryInjectionHandler(instance, field, container, errors);
                }
                current = current.getSuperclass();
            }
        }
    }

    protected abstract void entityCreationHandler(Class<?> klass, AbstractDIManager container) throws DIException;

    protected abstract void entityRegistryInjectionHandler(Object instance, Field field, AbstractDIManager container, ErrorCollector<DIException> errorCollector);
}
