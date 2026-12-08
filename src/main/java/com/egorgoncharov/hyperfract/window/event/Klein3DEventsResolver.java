package com.egorgoncharov.hyperfract.window.event;

import com.egorgoncharov.hyperfract.fractal.tridimensional.KleinFractal3D;
import com.egorgoncharov.hyperfract.util.KeyCombination;

import java.math.BigDecimal;
import java.util.Map;

public class Klein3DEventsResolver extends EventsResolver3D<KleinFractal3D> {
    protected static final String FOLD_MODIFIER_KEY = "fold-modifier";

    protected KeyCombination foldModifier;

    @Override
    public void onScroll(double offsetX, double offsetY) {
        if (foldModifier.isDown(pressedKeys)) {
            target.changeFoldFactorBy(BigDecimal.valueOf(offsetY * 0.01));
        } else {
            super.onScroll(offsetX, offsetY);
        }
    }

    @Override
    public void loadConfiguration() {
        super.loadConfiguration();
        Map<String, String> localConfig = configuration.getControls().getFractals().get(KleinFractal3D.class);
        foldModifier = (localConfig == null || !localConfig.containsKey(FOLD_MODIFIER_KEY)) ? KeyCombination.parse("X") : KeyCombination.parse(localConfig.get(FOLD_MODIFIER_KEY));
    }
}

