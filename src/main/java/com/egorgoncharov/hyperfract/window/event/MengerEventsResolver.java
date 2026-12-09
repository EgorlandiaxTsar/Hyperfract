package com.egorgoncharov.hyperfract.window.event;

import com.egorgoncharov.hyperfract.config.Configuration;
import com.egorgoncharov.hyperfract.fractal.tridimensional.MengerFractal;
import com.egorgoncharov.hyperfract.util.KeyCombination;

import java.math.BigDecimal;

public class MengerEventsResolver extends EventsResolver3D<MengerFractal> {
    protected static final String HOLE_MODIFIER_KEY = "hole-modifier";
    protected static final String TWIST_MODIFIER_KEY = "twist-modifier";

    protected KeyCombination holeModifier;
    protected KeyCombination twistModifier;

    @Override
    public void onScroll(double offsetX, double offsetY) {
        if (holeModifier.isDown(pressedKeys)) {
            target.changeHoleRatioBy(BigDecimal.valueOf(offsetY * 0.01));
        } else if (twistModifier.isDown(pressedKeys)) {
            target.changeTwistAngleBy(BigDecimal.valueOf(offsetY * 0.05));
        } else {
            super.onScroll(offsetX, offsetY);
        }
    }

    @Override
    public void loadConfiguration() {
        super.loadConfiguration();
        holeModifier = configuration.getFractalConfigurationAttribute(
                MengerFractal.class,
                HOLE_MODIFIER_KEY,
                KeyCombination::parse,
                Configuration.reportMalformedConfigurationKey(HOLE_MODIFIER_KEY, KeyCombination.parse("X"))
        );
        twistModifier = configuration.getFractalConfigurationAttribute(
                MengerFractal.class,
                TWIST_MODIFIER_KEY,
                KeyCombination::parse,
                Configuration.reportMalformedConfigurationKey(TWIST_MODIFIER_KEY, KeyCombination.parse("Z"))
        );
    }
}

