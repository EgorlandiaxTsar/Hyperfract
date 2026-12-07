package com.egorgoncharov.hyperfract.config.serialize;

import com.egorgoncharov.hyperfract.util.KeyCombination;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;

public class KeyCombinationSerializer extends StdSerializer<KeyCombination> {
    public KeyCombinationSerializer() {
        super(KeyCombination.class);
    }

    @Override
    public void serialize(KeyCombination value, JsonGenerator generator, SerializerProvider provider) throws IOException {
        generator.writeString(value.toString());
    }
}
