package com.egorgoncharov.hyperfract.rendering.palette;

import com.egorgoncharov.hyperfract.rendering.state.ViewState;

import java.util.Map;

public abstract class AbstractPaletteStrategy implements ViewState {
    public AbstractPaletteStrategy() {
    }

    public AbstractPaletteStrategy(Map<String, String> attributes) {
        loadConfiguration(attributes);
    }

    public abstract void loadConfiguration(Map<String, String> attributes);
}
