package com.egorgoncharov.hyperfract.window.event;

import com.egorgoncharov.hyperfract.fractal.bidimensional.JuliaFractal;
import com.egorgoncharov.hyperfract.util.KeyCombination;

public class JuliaEventsResolver extends EventsResolver2D<JuliaFractal> {
    protected static final String MORPH_SENSITIVITY_KEY = "morph-sensitivity";
    protected static final String MORPH_MODIFIER_KEY = "morph-modifier";

    protected double morphSensitivity;
    protected KeyCombination morphModifier;

    @Override
    protected void onMouseDrag(int button, double dx, double dy) {
        if (morphModifier.isDown(pressedKeys)) {
            target.morphConstantBy(dx * morphSensitivity, dy * morphSensitivity);
        } else {
            super.onMouseDrag(button, dx, dy);
        }
    }

    @Override
    public void loadConfiguration() {
        super.loadConfiguration();
        morphSensitivity = Double.parseDouble(extractConfigurationValue(JuliaFractal.class, MORPH_SENSITIVITY_KEY, "0.0015"));
        morphModifier = KeyCombination.parse(extractConfigurationValue(JuliaFractal.class, MORPH_MODIFIER_KEY, "Shift"));
    }
}
