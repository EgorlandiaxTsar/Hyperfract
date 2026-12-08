package com.egorgoncharov.hyperfract.window.event;

import com.egorgoncharov.hyperfract.fractal.tridimensional.MandelbulbFractal;
import com.egorgoncharov.hyperfract.util.KeyCombination;

import java.math.BigDecimal;
import java.util.Map;

public class MandelbulbEventsResolver extends EventsResolver3D<MandelbulbFractal> {
    protected static final String POWER_MODIFIER_KEY = "power-modifier";

    protected KeyCombination powerModifier;

    @Override
    public void onScroll(double offsetX, double offsetY) {
        if (powerModifier.isDown(pressedKeys)) {
            target.changePowerBy(BigDecimal.valueOf(offsetY * 0.5));
        } else {
            super.onScroll(offsetX, offsetY);
        }
    }

    @Override
    public void loadConfiguration() {
        super.loadConfiguration();
        Map<String, String> localConfig = configuration.getControls().getFractals().get(MandelbulbFractal.class);
        powerModifier = localConfig == null || !localConfig.containsKey(POWER_MODIFIER_KEY) ? KeyCombination.parse("Ctrl+Alt") : KeyCombination.parse(localConfig.get(POWER_MODIFIER_KEY));
    }
}

