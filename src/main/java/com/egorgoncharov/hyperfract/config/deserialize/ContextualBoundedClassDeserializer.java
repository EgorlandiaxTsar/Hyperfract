package com.egorgoncharov.hyperfract.config.deserialize;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;

import java.io.IOException;

public class ContextualBoundedClassDeserializer extends StdDeserializer<Class<?>> implements ContextualDeserializer {
    private final Class<?> baseType;

    public ContextualBoundedClassDeserializer() {
        this(Object.class);
    }

    private ContextualBoundedClassDeserializer(Class<?> baseType) {
        super(Class.class);
        this.baseType = baseType;
    }

    @Override
    public JsonDeserializer<?> createContextual(DeserializationContext context, BeanProperty property) {
        JavaType contextualType = context.getContextualType();
        if (contextualType != null && contextualType.containedTypeCount() > 0) {
            Class<?> upperBound = contextualType.containedType(0).getRawClass();
            return new ContextualBoundedClassDeserializer(upperBound);
        }
        return this;
    }

    @Override
    public Class<?> deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        String className = parser.getValueAsString();
        if (className == null || className.isBlank()) return null;
        try {
            ClassLoader loader = Thread.currentThread().getContextClassLoader();
            if (loader == null) loader = getClass().getClassLoader();
            Class<?> rawClass = Class.forName(className.trim(), false, loader);
            if (!baseType.isAssignableFrom(rawClass)) {
                throw MismatchedInputException.from(parser, baseType, "Class " + className + " must extend or implement " + baseType.getName());
            }
            return rawClass;
        } catch (ClassNotFoundException e) {
            throw InvalidFormatException.from(parser, "Class not found on classpath: " + className, className, Class.class);
        }
    }
}
