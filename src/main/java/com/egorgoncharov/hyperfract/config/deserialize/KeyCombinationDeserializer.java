package com.egorgoncharov.hyperfract.config.deserialize;

import com.egorgoncharov.hyperfract.util.KeyCombination;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;

import java.io.IOException;

public class KeyCombinationDeserializer extends StdDeserializer<KeyCombination> {
    public KeyCombinationDeserializer() {
        super(KeyCombination.class);
    }

    @Override
    public KeyCombination deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        String combo = parser.getValueAsString();
        if (combo == null || combo.isBlank()) return null;
        try {
            return KeyCombination.parse(combo);
        } catch (IllegalArgumentException e) {
            throw InvalidFormatException.from(parser, e.getMessage(), combo, KeyCombination.class);
        }
    }
}
