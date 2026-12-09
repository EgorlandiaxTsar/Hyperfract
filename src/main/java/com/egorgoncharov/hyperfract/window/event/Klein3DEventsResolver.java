package com.egorgoncharov.hyperfract.window.event;

import com.egorgoncharov.hyperfract.config.Configuration;
import com.egorgoncharov.hyperfract.fractal.tridimensional.KleinFractal3D;
import com.egorgoncharov.hyperfract.util.KeyCombination;

import java.math.BigDecimal;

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
        foldModifier = configuration.getFractalConfigurationAttribute(
                KleinFractal3D.class,
                FOLD_MODIFIER_KEY,
                KeyCombination::parse,
                Configuration.reportMalformedConfigurationKey(FOLD_MODIFIER_KEY, KeyCombination.parse("X"))
        );
    }
}

