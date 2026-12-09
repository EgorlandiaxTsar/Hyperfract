package com.egorgoncharov.hyperfract.rendering.state.bidimensional;

import com.egorgoncharov.hyperfract.rendering.perturbation.PerturbationSupport;
import com.egorgoncharov.hyperfract.rendering.perturbation.ReferenceOrbit;
import com.egorgoncharov.hyperfract.rendering.writer.AbstractBytesWriter;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public abstract class PerturbatedViewState2D extends ViewState2D implements PerturbationSupport {
    private volatile ReferenceOrbit cachedOrbit;

    protected PerturbatedViewState2D() {
        super();
        this.cachedOrbit = null;
    }

    protected PerturbatedViewState2D(BigDecimal centerX, BigDecimal centerY, BigDecimal rotation, BigDecimal zoom, ReferenceOrbit cachedOrbit) {
        super(centerX, centerY, rotation, zoom);
        this.cachedOrbit = cachedOrbit;
    }

    protected abstract ReferenceOrbit computeOrbit(int neededIter);

    @Override
    public ReferenceOrbit getReferenceOrbit() {
        int neededIter = computeMaxIter(zoom);
        ReferenceOrbit orbit = this.cachedOrbit;
        if (orbit != null && orbit != ReferenceOrbit.EMPTY && orbit.matches(centerX, centerY, neededIter)) {
            return orbit;
        }
        ReferenceOrbit computed = computeOrbit(neededIter);
        this.cachedOrbit = computed;
        return computed;
    }

    @Override
    public void dumpBytes(AbstractBytesWriter writer) {
        writer.putBigDouble(rotation)
                .putBigDouble(zoom)
                .putInt(computeMaxIter(zoom));
        writePerturbationOrbit(writer);
    }

    public static int computeMaxIter(BigDecimal zoom) {
        double log10Zoom = Math.max(0.0, zoom.precision() - zoom.scale() - 1);
        return Math.clamp((int) (300 + log10Zoom * 120), 300, MAX_ORBIT_STEPS);
    }
}

