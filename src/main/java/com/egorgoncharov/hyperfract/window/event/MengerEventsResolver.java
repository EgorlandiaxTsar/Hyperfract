package com.egorgoncharov.hyperfract.window.event;

import com.egorgoncharov.hyperfract.fractal.tridimensional.MengerFractal;
import com.egorgoncharov.hyperfract.util.KeyCombination;

import java.math.BigDecimal;
import java.util.Map;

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
        Map<String, String> localConfig = configuration.getControls().getFractals().get(MengerFractal.class);
        holeModifier = (localConfig == null || !localConfig.containsKey(HOLE_MODIFIER_KEY)) ? KeyCombination.parse("X") : KeyCombination.parse(localConfig.get(HOLE_MODIFIER_KEY));
        twistModifier = (localConfig == null || !localConfig.containsKey(TWIST_MODIFIER_KEY)) ? KeyCombination.parse("Z") : KeyCombination.parse(localConfig.get(TWIST_MODIFIER_KEY));
    }
}

