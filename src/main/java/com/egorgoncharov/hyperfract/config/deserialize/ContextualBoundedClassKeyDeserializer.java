package com.egorgoncharov.hyperfract.config.deserialize;

import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.KeyDeserializer;
import com.fasterxml.jackson.databind.deser.ContextualKeyDeserializer;

import java.io.IOException;

public class ContextualBoundedClassKeyDeserializer extends KeyDeserializer implements ContextualKeyDeserializer {
    private final Class<?> baseType;

    public ContextualBoundedClassKeyDeserializer() {
        this(Object.class);
    }

    private ContextualBoundedClassKeyDeserializer(Class<?> baseType) {
        this.baseType = baseType;
    }

    @Override
    public KeyDeserializer createContextual(DeserializationContext context, BeanProperty property) {
        if (property != null) {
            JavaType keyType = property.getType().getKeyType();
            if (keyType != null && keyType.containedTypeCount() > 0) {
                Class<?> upperBound = keyType.containedType(0).getRawClass();
                return new ContextualBoundedClassKeyDeserializer(upperBound);
            }
        }
        return this;
    }

    @Override
    public Object deserializeKey(String key, DeserializationContext ctxt) throws IOException {
        if (key == null || key.isBlank()) return null;
        try {
            Class<?> rawClass = Class.forName(key.trim(), false, Thread.currentThread().getContextClassLoader());
            if (!baseType.isAssignableFrom(rawClass)) return ctxt.handleWeirdKey(Class.class, key, "Class must extend or implement " + baseType.getName());
            return rawClass;
        } catch (ClassNotFoundException e) {
            return ctxt.handleWeirdKey(Class.class, key, "Class not found on classpath");
        }
    }
}
