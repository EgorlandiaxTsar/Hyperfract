package com.egorgoncharov.hyperfract.rendering.state.bidimensional;

import com.egorgoncharov.hyperfract.rendering.palette.CosinePaletteStrategy;
import com.egorgoncharov.hyperfract.rendering.palette.PaletteSupport;
import com.egorgoncharov.hyperfract.rendering.perturbation.ReferenceOrbit;
import com.egorgoncharov.hyperfract.rendering.writer.AbstractBytesWriter;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

@Getter
public class MandelbrotViewState extends PerturbatedViewState2D implements PaletteSupport<CosinePaletteStrategy> {
    protected final ReferenceOrbit orbit;
    protected final CosinePaletteStrategy palette;

    public MandelbrotViewState() {
        super(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ONE, null);
        this.palette = new CosinePaletteStrategy();
        this.orbit = resolveOrbit(centerX, centerY, zoom, null);
    }

    public MandelbrotViewState(BigDecimal centerX, BigDecimal centerY, BigDecimal rotation, BigDecimal zoom, CosinePaletteStrategy palette) {
        this(centerX, centerY, rotation, zoom, palette, null);
    }

    protected MandelbrotViewState(BigDecimal centerX, BigDecimal centerY, BigDecimal rotation, BigDecimal zoom, CosinePaletteStrategy palette, ReferenceOrbit orbit) {
        super(centerX, centerY, rotation, zoom, orbit);
        this.palette = palette;
        this.orbit = orbit != null ? orbit : resolveOrbit(centerX, centerY, zoom, null);
    }

    protected ReferenceOrbit resolveOrbit(BigDecimal cx, BigDecimal cy, BigDecimal z, ReferenceOrbit cached) {
        int neededIter = computeMaxIter(z);
        if (cached != null && cached.matches(cx, cy, neededIter)) return cached;
        return computeQuadraticOrbit(BigDecimal.ZERO, BigDecimal.ZERO, cx, cy, z, neededIter);
    }

    @Override
    public MandelbrotViewState withCenter(BigDecimal newCenterX, BigDecimal newCenterY) {
        if (centerX.compareTo(newCenterX) == 0 && centerY.compareTo(newCenterY) == 0) return this;
        return new MandelbrotViewState(newCenterX, newCenterY, rotation, zoom, palette, resolveOrbit(newCenterX, newCenterY, zoom, null));
    }

    @Override
    public MandelbrotViewState withRotation(BigDecimal newRotation) {
        return new MandelbrotViewState(centerX, centerY, newRotation, zoom, palette, orbit);
    }

    @Override
    public MandelbrotViewState withZoom(BigDecimal newZoom) {
        return new MandelbrotViewState(centerX, centerY, rotation, newZoom, palette, resolveOrbit(centerX, centerY, newZoom, orbit));
    }

    public MandelbrotViewState withPalette(CosinePaletteStrategy newPalette) {
        return new MandelbrotViewState(centerX, centerY, rotation, zoom, newPalette, orbit);
    }

    @Override
    public ReferenceOrbit getReferenceOrbit() {
        return orbit;
    }

    @Override
    public void dumpBytes(AbstractBytesWriter writer) {
        super.dumpBytes(writer);
        dumpPaletteBytes(writer);
    }

    protected static ReferenceOrbit computeQuadraticOrbit(BigDecimal z0x, BigDecimal z0y, BigDecimal cx, BigDecimal cy, BigDecimal zoom, int maxIter) {
        int digits = Math.max(34, (zoom.precision() - zoom.scale()) + 25);
        MathContext mc = new MathContext(digits, RoundingMode.HALF_EVEN);
        BigDecimal two = BigDecimal.valueOf(2);
        BigDecimal bailout = BigDecimal.valueOf(256);
        float[] packed = new float[MAX_ORBIT_STEPS * 2];
        BigDecimal zx = z0x;
        BigDecimal zy = z0y;
        int step = 0;
        for (; step < maxIter; step++) {
            packed[step * 2] = zx.floatValue();
            packed[step * 2 + 1] = zy.floatValue();
            BigDecimal zx2 = zx.multiply(zx, mc);
            BigDecimal zy2 = zy.multiply(zy, mc);
            if (zx2.add(zy2, mc).compareTo(bailout) > 0) {
                step++;
                break;
            }
            BigDecimal nextZy = two.multiply(zx, mc).multiply(zy, mc).add(cy, mc);
            BigDecimal nextZx = zx2.subtract(zy2, mc).add(cx, mc);
            zx = nextZx;
            zy = nextZy;
        }
        BigDecimal keyX = z0x.compareTo(BigDecimal.ZERO) == 0 && z0y.compareTo(BigDecimal.ZERO) == 0 ? cx : z0x;
        BigDecimal keyY = z0x.compareTo(BigDecimal.ZERO) == 0 && z0y.compareTo(BigDecimal.ZERO) == 0 ? cy : z0y;
        return new ReferenceOrbit(keyX, keyY, maxIter, step, packed);
    }
}
