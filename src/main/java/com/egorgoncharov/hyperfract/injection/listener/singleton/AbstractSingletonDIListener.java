package com.egorgoncharov.hyperfract.injection.listener.singleton;

import com.egorgoncharov.hyperfract.exception.DIException;
import com.egorgoncharov.hyperfract.injection.AbstractDIManager;
import com.egorgoncharov.hyperfract.injection.listener.DIListener;
import com.egorgoncharov.hyperfract.util.ErrorCollector;
import com.egorgoncharov.hyperfract.util.ReflectionUtils;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;

@Slf4j
@Getter
public abstract class AbstractSingletonDIListener implements DIListener {
    private final Class<?> injectedType;
    private final Class<? extends Annotation> marker;

    protected AbstractSingletonDIListener(Class<?> injectedType, Class<? extends Annotation> marker) {
        this.injectedType = injectedType;
        this.marker = marker;
    }

    @Override
    public void onWire(Object instance, AbstractDIManager container) throws DIException {
        try (ErrorCollector<DIException> errors = new ErrorCollector<>()) {
            Class<?> current = instance.getClass();
            while (current != null && current != Object.class) {
                for (Field field : current.getDeclaredFields()) {
                    if (!field.isAnnotationPresent(marker)) continue;
                    if (!field.getType().isAssignableFrom(injectedType)) {
                        errors.add(new DIException("Field " + instance.getClass().getCanonicalName() + ":" + field.getName() + " is annotated with " + marker.getCanonicalName() + " but does not have the correct datatype " + injectedType.getCanonicalName()));
                        continue;
                    }
                    log.debug("Found field {}:{} annotated with {}, injecting {}", current, field.getName(), marker, injectedType);
                    Object singleton = container.getSingleton(field.getType());
                    if (singleton == null) {
                        errors.add(new DIException("Singleton of type " + field.getType() + " requested by " + instance.getClass().getCanonicalName() + ":" + field.getName() + " was not found"));
                        continue;
                    }
                    errors.run(() -> ReflectionUtils.inject(instance, field, singleton));
                }
                current = current.getSuperclass();
            }
        }
    }
}
