package com.egorgoncharov.hyperfract.config.serialize;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;

public class BoundedClassSerializer<T> extends StdSerializer<Class<? extends T>> {
    private final Class<T> baseType;

    public BoundedClassSerializer(Class<T> baseType) {
        super(Class.class, false);
        this.baseType = baseType;
    }

    @Override
    public void serialize(Class<? extends T> value, JsonGenerator generator, SerializerProvider provider) throws IOException {
        if (value == null) {
            generator.writeNull();
            return;
        }
        if (!baseType.isAssignableFrom(value)) throw new IllegalArgumentException("Class " + value.getName() + " is not a subtype of " + baseType.getName());
        generator.writeString(value.getName());
    }
}
