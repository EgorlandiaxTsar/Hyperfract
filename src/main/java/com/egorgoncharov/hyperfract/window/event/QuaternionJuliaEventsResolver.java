package com.egorgoncharov.hyperfract.window.event;

import com.egorgoncharov.hyperfract.config.Configuration;
import com.egorgoncharov.hyperfract.fractal.tridimensional.QuaternionJuliaFractal;
import com.egorgoncharov.hyperfract.util.KeyCombination;

import java.math.BigDecimal;

public class QuaternionJuliaEventsResolver extends EventsResolver3D<QuaternionJuliaFractal> {
    protected static final String MORPH_MODIFIER_KEY = "morph-modifier";
    protected static final String HYPER_MODIFIER_KEY = "hyper-modifier";
    protected static final String SLICE_MODIFIER_KEY = "slice-modifier";
    protected static final String MORPH_SENSITIVITY_KEY = "morph-sensitivity";

    protected double morphSensitivity;
    protected KeyCombination morphModifier;
    protected KeyCombination hyperModifier;
    protected KeyCombination sliceModifier;

    @Override
    public void onScroll(double offsetX, double offsetY) {
        if (morphModifier.isDown(pressedKeys)) {
            target.morphPrimaryBy(offsetY * morphSensitivity, offsetX * morphSensitivity);
        } else if (hyperModifier.isDown(pressedKeys)) {
            target.morphSecondaryBy(offsetY * morphSensitivity, offsetX * morphSensitivity);
        } else if (sliceModifier.isDown(pressedKeys)) {
            target.shiftSliceWBy(BigDecimal.valueOf(offsetY * morphSensitivity));
        } else {
            super.onScroll(offsetX, offsetY);
        }
    }

    @Override
    public void loadConfiguration() {
        super.loadConfiguration();
        morphSensitivity = configuration.getFractalConfigurationAttribute(
                QuaternionJuliaFractal.class,
                MORPH_SENSITIVITY_KEY,
                Double::parseDouble,
                Configuration.reportMalformedConfigurationKey(MORPH_SENSITIVITY_KEY, 0.015)
        );
        morphModifier = configuration.getFractalConfigurationAttribute(
                QuaternionJuliaFractal.class,
                MORPH_MODIFIER_KEY,
                KeyCombination::parse,
                Configuration.reportMalformedConfigurationKey(MORPH_MODIFIER_KEY, KeyCombination.parse("X"))
        );
        hyperModifier = configuration.getFractalConfigurationAttribute(
                QuaternionJuliaFractal.class,
                HYPER_MODIFIER_KEY,
                KeyCombination::parse,
                Configuration.reportMalformedConfigurationKey(HYPER_MODIFIER_KEY, KeyCombination.parse("C"))
        );
        sliceModifier = configuration.getFractalConfigurationAttribute(
                QuaternionJuliaFractal.class,
                SLICE_MODIFIER_KEY,
                KeyCombination::parse,
                Configuration.reportMalformedConfigurationKey(SLICE_MODIFIER_KEY, KeyCombination.parse("Z"))
        );
    }
}
