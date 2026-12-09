package com.egorgoncharov.hyperfract.window.event;

import com.egorgoncharov.hyperfract.config.Configuration;
import com.egorgoncharov.hyperfract.fractal.tridimensional.MandelbulbFractal;
import com.egorgoncharov.hyperfract.util.KeyCombination;

import java.math.BigDecimal;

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
        powerModifier = configuration.getFractalConfigurationAttribute(
                MandelbulbFractal.class,
                POWER_MODIFIER_KEY,
                KeyCombination::parse,
                Configuration.reportMalformedConfigurationKey(POWER_MODIFIER_KEY, KeyCombination.parse("X"))
        );
    }
}

