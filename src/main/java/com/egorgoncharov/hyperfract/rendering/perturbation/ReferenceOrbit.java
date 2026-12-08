package com.egorgoncharov.hyperfract.rendering.perturbation;

import java.math.BigDecimal;

public record ReferenceOrbit(
        BigDecimal cx,
        BigDecimal cy,
        int computedMaxIter,
        int validSteps,
        float[] packedPairs
) {
    public static final ReferenceOrbit EMPTY = new ReferenceOrbit(
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            0,
            0,
            new float[PerturbationSupport.MAX_ORBIT_STEPS * 2]
    );

    public boolean matches(BigDecimal targetX, BigDecimal targetY, int requiredIter) {
        return computedMaxIter >= requiredIter && cx.compareTo(targetX) == 0 && cy.compareTo(targetY) == 0;
    }
}