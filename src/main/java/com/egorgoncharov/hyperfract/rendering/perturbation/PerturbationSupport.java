package com.egorgoncharov.hyperfract.rendering.perturbation;

import com.egorgoncharov.hyperfract.rendering.writer.AbstractBytesWriter;

public interface PerturbationSupport {
    int MAX_ORBIT_STEPS = 2048;
    int ORBIT_VEC4_COUNT = MAX_ORBIT_STEPS / 2;

    ReferenceOrbit getReferenceOrbit();

    default void writePerturbationOrbit(AbstractBytesWriter writer) {
        ReferenceOrbit orbit = getReferenceOrbit();
        writer.putInt(orbit.validSteps());
        float[] packed = orbit.packedPairs();
        for (int i = 0; i < ORBIT_VEC4_COUNT; i++) {
            int base = i * 4;
            writer.putVec4(packed[base], packed[base + 1], packed[base + 2], packed[base + 3]);
        }
    }
}
