package com.egorgoncharov.hyperfract.rendering.state.tridimensional;

import com.egorgoncharov.hyperfract.rendering.palette.CosinePaletteStrategy;
import com.egorgoncharov.hyperfract.rendering.palette.PaletteSupport;
import com.egorgoncharov.hyperfract.rendering.writer.AbstractBytesWriter;
import lombok.Getter;
import org.joml.Quaterniondc;

import java.math.BigDecimal;

@Getter
public class KleinViewState3D extends ViewState3D implements PaletteSupport<CosinePaletteStrategy> {
    protected final BigDecimal foldFactor;
    protected final CosinePaletteStrategy palette;

    public KleinViewState3D() {
        super();
        this.foldFactor = BigDecimal.ZERO;
        this.palette = new CosinePaletteStrategy();
    }

    public KleinViewState3D(BigDecimal posX, BigDecimal posY, BigDecimal posZ, Quaterniondc orientation, BigDecimal fov, BigDecimal maxRayDistance, BigDecimal step, BigDecimal foldFactor, CosinePaletteStrategy palette) {
        super(posX, posY, posZ, orientation, fov, maxRayDistance, step);
        this.foldFactor = foldFactor;
        this.palette = palette;
    }

    @Override
    public KleinViewState3D withPosition(BigDecimal newPosX, BigDecimal newPosY, BigDecimal newPosZ) {
        return new KleinViewState3D(newPosX, newPosY, newPosZ, orientation, fov, maxRayDistance, step, foldFactor, palette);
    }

    @Override
    public KleinViewState3D withOrientation(Quaterniondc newOrientation) {
        return new KleinViewState3D(posX, posY, posZ, newOrientation, fov, maxRayDistance, step, foldFactor, palette);
    }

    @Override
    public KleinViewState3D withFov(BigDecimal newFov) {
        return new KleinViewState3D(posX, posY, posZ, orientation, newFov, maxRayDistance, step, foldFactor, palette);
    }

    @Override
    public KleinViewState3D withMaxRayDistance(BigDecimal newMaxRayDistance) {
        return new KleinViewState3D(posX, posY, posZ, orientation, fov, newMaxRayDistance, step, foldFactor, palette);
    }

    @Override
    public KleinViewState3D withStep(BigDecimal newStep) {
        return new KleinViewState3D(posX, posY, posZ, orientation, fov, maxRayDistance, newStep, foldFactor, palette);
    }

    public KleinViewState3D withFoldFactor(BigDecimal newFoldFactor) {
        return new KleinViewState3D(posX, posY, posZ, orientation, fov, maxRayDistance, step, newFoldFactor, palette);
    }

    public KleinViewState3D withPalette(CosinePaletteStrategy newPalette) {
        return new KleinViewState3D(posX, posY, posZ, orientation, fov, maxRayDistance, step, foldFactor, newPalette);
    }

    @Override
    public void dumpBytes(AbstractBytesWriter writer) {
        super.dumpBytes(writer);
        writer.putBigDouble(foldFactor);
        dumpPaletteBytes(writer);
    }
}
