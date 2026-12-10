package com.egorgoncharov.hyperfract.rendering.state.bidimensional;

import com.egorgoncharov.hyperfract.rendering.palette.CosinePaletteStrategy;
import com.egorgoncharov.hyperfract.rendering.perturbation.ReferenceOrbit;
import com.egorgoncharov.hyperfract.rendering.writer.AbstractBytesWriter;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class JuliaViewState extends MandelbrotViewState {
    protected final BigDecimal cx;
    protected final BigDecimal cy;

    public JuliaViewState() {
        this(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ONE, BigDecimal.ZERO, BigDecimal.ZERO, new CosinePaletteStrategy(), null);
    }

    public JuliaViewState(BigDecimal centerX, BigDecimal centerY, BigDecimal rotation, BigDecimal zoom, BigDecimal cx, BigDecimal cy, CosinePaletteStrategy palette) {
        this(centerX, centerY, rotation, zoom, cx, cy, palette, null);
    }

    private JuliaViewState(BigDecimal centerX, BigDecimal centerY, BigDecimal rotation, BigDecimal zoom, BigDecimal cx, BigDecimal cy, CosinePaletteStrategy palette, ReferenceOrbit cachedOrbit) {
        super(centerX, centerY, rotation, zoom, palette, resolveJuliaOrbit(centerX, centerY, cx, cy, zoom, cachedOrbit));
        this.cx = cx;
        this.cy = cy;
    }

    private static ReferenceOrbit resolveJuliaOrbit(BigDecimal z0x, BigDecimal z0y, BigDecimal jCx, BigDecimal jCy, BigDecimal zoom, ReferenceOrbit cached) {
        int neededIter = computeMaxIter(zoom);
        if (cached != null && cached.matches(z0x, z0y, neededIter)) return cached;
        return computeQuadraticOrbit(z0x, z0y, jCx, jCy, zoom, neededIter);
    }

    @Override
    public JuliaViewState withCenter(BigDecimal newCenterX, BigDecimal newCenterY) {
        if (centerX.compareTo(newCenterX) == 0 && centerY.compareTo(newCenterY) == 0) return this;
        return new JuliaViewState(newCenterX, newCenterY, rotation, zoom, cx, cy, palette, null);
    }

    @Override
    public JuliaViewState withRotation(BigDecimal newRotation) {
        return new JuliaViewState(centerX, centerY, newRotation, zoom, cx, cy, palette, getReferenceOrbit());
    }

    @Override
    public JuliaViewState withZoom(BigDecimal newZoom) {
        return new JuliaViewState(centerX, centerY, rotation, newZoom, cx, cy, palette, getReferenceOrbit());
    }

    @Override
    public JuliaViewState withPalette(CosinePaletteStrategy newPalette) {
        return new JuliaViewState(centerX, centerY, rotation, zoom, cx, cy, newPalette, getReferenceOrbit());
    }

    public JuliaViewState withJuliaConstant(BigDecimal newJuliaCx, BigDecimal newJuliaCy) {
        if (cx.compareTo(newJuliaCx) == 0 && cy.compareTo(newJuliaCy) == 0) return this;
        return new JuliaViewState(centerX, centerY, rotation, zoom, newJuliaCx, newJuliaCy, palette, null);
    }

    @Override
    public void dumpBytes(AbstractBytesWriter writer) {
        super.dumpBytes(writer);
        writer.putVec2(cx.floatValue(), cy.floatValue());
    }
}
