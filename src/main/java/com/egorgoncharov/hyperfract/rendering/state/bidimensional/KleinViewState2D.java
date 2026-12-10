package com.egorgoncharov.hyperfract.rendering.state.bidimensional;

import com.egorgoncharov.hyperfract.rendering.palette.CosinePaletteStrategy;
import com.egorgoncharov.hyperfract.rendering.palette.PaletteSupport;
import com.egorgoncharov.hyperfract.rendering.writer.AbstractBytesWriter;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class KleinViewState2D extends ViewState2D implements PaletteSupport<CosinePaletteStrategy> {
    protected final BigDecimal re;
    protected final BigDecimal im;
    protected final CosinePaletteStrategy palette;

    public KleinViewState2D() {
        super();
        this.re = BigDecimal.ZERO;
        this.im = BigDecimal.ZERO;
        this.palette = new CosinePaletteStrategy();
    }

    public KleinViewState2D(BigDecimal centerX, BigDecimal centerY, BigDecimal rotation, BigDecimal zoom, BigDecimal re, BigDecimal im, CosinePaletteStrategy palette) {
        super(centerX, centerY, rotation, zoom);
        this.re = re;
        this.im = im;
        this.palette = palette;
    }

    @Override
    public KleinViewState2D withCenter(BigDecimal newCenterX, BigDecimal newCenterY) {
        return new KleinViewState2D(newCenterX, newCenterY, rotation, zoom, re, im, palette);
    }

    @Override
    public KleinViewState2D withRotation(BigDecimal newRotation) {
        return new KleinViewState2D(centerX, centerY, newRotation, zoom, re, im, palette);
    }

    @Override
    public KleinViewState2D withZoom(BigDecimal newZoom) {
        return new KleinViewState2D(centerX, centerY, rotation, newZoom, re, im, palette);
    }

    public KleinViewState2D withKleinParam(BigDecimal newRe, BigDecimal newIm) {
        return new KleinViewState2D(centerX, centerY, rotation, zoom, newRe, newIm, palette);
    }

    public KleinViewState2D withPalette(CosinePaletteStrategy newPalette) {
        return new KleinViewState2D(centerX, centerY, rotation, zoom, re, im, newPalette);
    }

    @Override
    public void dumpBytes(AbstractBytesWriter writer) {
        super.dumpBytes(writer);
        writer.putVec2(re.floatValue(), im.floatValue());
        dumpPaletteBytes(writer);
    }
}
