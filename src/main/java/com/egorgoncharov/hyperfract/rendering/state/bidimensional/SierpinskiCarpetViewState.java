package com.egorgoncharov.hyperfract.rendering.state.bidimensional;

import com.egorgoncharov.hyperfract.rendering.palette.CosinePaletteStrategy;
import com.egorgoncharov.hyperfract.rendering.palette.PaletteSupport;
import com.egorgoncharov.hyperfract.rendering.writer.AbstractBytesWriter;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

@Getter
public class SierpinskiCarpetViewState extends ViewState2D implements PaletteSupport<CosinePaletteStrategy> {
    protected static final BigDecimal THREE = new BigDecimal("3");
    protected static final double LN_3 = Math.log(3.0);

    protected final CosinePaletteStrategy palette;

    public SierpinskiCarpetViewState() {
        this.palette = new CosinePaletteStrategy();
    }

    public SierpinskiCarpetViewState(BigDecimal centerX, BigDecimal centerY, BigDecimal rotation, BigDecimal zoom, CosinePaletteStrategy palette) {
        super(centerX, centerY, rotation, zoom);
        this.palette = palette;
    }

    @Override
    public SierpinskiCarpetViewState withCenter(BigDecimal newCenterX, BigDecimal newCenterY) {
        return new SierpinskiCarpetViewState(newCenterX, newCenterY, rotation, zoom, palette);
    }

    @Override
    public SierpinskiCarpetViewState withRotation(BigDecimal newRotation) {
        return new SierpinskiCarpetViewState(centerX, centerY, newRotation, zoom, palette);
    }

    @Override
    public SierpinskiCarpetViewState withZoom(BigDecimal newZoom) {
        return new SierpinskiCarpetViewState(centerX, centerY, rotation, newZoom, palette);
    }

    public SierpinskiCarpetViewState withPalette(CosinePaletteStrategy newPalette) {
        return new SierpinskiCarpetViewState(centerX, centerY, rotation, zoom, newPalette);
    }

    @Override
    public void dumpBytes(AbstractBytesWriter writer) {
        double log10Zoom = (zoom.precision() - zoom.scale() - 1) + Math.log10(zoom.movePointLeft(zoom.precision() - zoom.scale() - 1).doubleValue());
        int k = (int) Math.floor((log10Zoom * Math.log(10.0)) / LN_3);
        int digits = Math.max(34, Math.abs(k) + 25);
        MathContext mc = new MathContext(digits, RoundingMode.HALF_EVEN);
        BigDecimal scale3k = (k >= 0) ? THREE.pow(k, mc) : BigDecimal.ONE.divide(THREE.pow(-k, mc), mc);
        float localZoom = zoom.divide(scale3k, mc).floatValue();
        BigDecimal scaledX = centerX.multiply(scale3k, mc);
        BigDecimal scaledY = centerY.multiply(scale3k, mc);
        float localCenterX = scaledX.remainder(BigDecimal.ONE, mc).floatValue();
        float localCenterY = scaledY.remainder(BigDecimal.ONE, mc).floatValue();
        writer.putVec2(localCenterX, localCenterY)
                .putBigDouble(rotation)
                .putFloat(localZoom)
                .putInt(k);
        dumpPaletteBytes(writer);
    }
}

