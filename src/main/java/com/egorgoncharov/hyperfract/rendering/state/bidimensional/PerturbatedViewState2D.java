package com.egorgoncharov.hyperfract.rendering.state.bidimensional;

import com.egorgoncharov.hyperfract.rendering.perturbation.PerturbationSupport;
import com.egorgoncharov.hyperfract.rendering.perturbation.ReferenceOrbit;
import com.egorgoncharov.hyperfract.rendering.writer.AbstractBytesWriter;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public abstract class PerturbatedViewState2D extends ViewState2D implements PerturbationSupport {
    protected final ReferenceOrbit orbit;

    protected PerturbatedViewState2D(BigDecimal centerX, BigDecimal centerY, BigDecimal rotation, BigDecimal zoom, ReferenceOrbit orbit) {
        super(centerX, centerY, rotation, zoom);
        this.orbit = orbit;
    }

    @Override
    public ReferenceOrbit getReferenceOrbit() {
        return orbit;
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
