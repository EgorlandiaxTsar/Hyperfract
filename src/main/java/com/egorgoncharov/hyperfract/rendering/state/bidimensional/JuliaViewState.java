package com.egorgoncharov.hyperfract.rendering.state.bidimensional;

import com.egorgoncharov.hyperfract.rendering.perturbation.ReferenceOrbit;
import com.egorgoncharov.hyperfract.rendering.writer.AbstractBytesWriter;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class JuliaViewState extends MandelbrotViewState {
    protected final BigDecimal cx;
    protected final BigDecimal cy;

    public JuliaViewState() {
        super();
        this.cx = BigDecimal.ZERO;
        this.cy = BigDecimal.ZERO;
    }

    public JuliaViewState(BigDecimal centerX, BigDecimal centerY, BigDecimal rotation, BigDecimal zoom, BigDecimal cx, BigDecimal cy) {
        this(centerX, centerY, rotation, zoom, cx, cy, null);
    }

    private JuliaViewState(BigDecimal centerX, BigDecimal centerY, BigDecimal rotation, BigDecimal zoom, BigDecimal cx, BigDecimal cy, ReferenceOrbit cachedOrbit) {
        super(centerX, centerY, rotation, zoom, cachedOrbit);
        this.cx = cx;
        this.cy = cy;
    }

    @Override
    protected ReferenceOrbit computeOrbit(int neededIter) {
        return computeQuadraticOrbit(centerX, centerY, cx, cy, zoom, neededIter);
    }

    @Override
    public JuliaViewState withCenter(BigDecimal newCenterX, BigDecimal newCenterY) {
        if (centerX.compareTo(newCenterX) == 0 && centerY.compareTo(newCenterY) == 0) return this;
        return new JuliaViewState(newCenterX, newCenterY, rotation, zoom, cx, cy, null);
    }

    @Override
    public JuliaViewState withRotation(BigDecimal newRotation) {
        return new JuliaViewState(centerX, centerY, newRotation, zoom, cx, cy, getReferenceOrbit());
    }

    @Override
    public JuliaViewState withZoom(BigDecimal newZoom) {
        return new JuliaViewState(centerX, centerY, rotation, newZoom, cx, cy, getReferenceOrbit());
    }

    public JuliaViewState withJuliaConstant(BigDecimal newJuliaCx, BigDecimal newJuliaCy) {
        if (cx.compareTo(newJuliaCx) == 0 && cy.compareTo(newJuliaCy) == 0) return this;
        return new JuliaViewState(centerX, centerY, rotation, zoom, newJuliaCx, newJuliaCy, null);
    }

    @Override
    public void dumpBytes(AbstractBytesWriter writer) {
        super.dumpBytes(writer);
        writer.putVec2(cx.floatValue(), cy.floatValue());
    }
}
