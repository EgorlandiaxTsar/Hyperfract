package com.egorgoncharov.hyperfract.rendering.state.tridimensional;

import com.egorgoncharov.hyperfract.rendering.palette.CosinePaletteStrategy;
import com.egorgoncharov.hyperfract.rendering.palette.PaletteSupport;
import com.egorgoncharov.hyperfract.rendering.writer.AbstractBytesWriter;
import lombok.Getter;
import org.joml.Quaterniondc;

import java.math.BigDecimal;

@Getter
public class MengerViewState extends ViewState3D implements PaletteSupport<CosinePaletteStrategy> {
    protected final BigDecimal holeRatio;
    protected final BigDecimal twistAngle;
    protected final CosinePaletteStrategy palette;

    public MengerViewState() {
        super();
        this.holeRatio = BigDecimal.ZERO;
        this.twistAngle = BigDecimal.ZERO;
        this.palette = new CosinePaletteStrategy();
    }

    public MengerViewState(BigDecimal posX, BigDecimal posY, BigDecimal posZ, Quaterniondc orientation, BigDecimal fov, BigDecimal maxRayDistance, BigDecimal step, BigDecimal holeRatio, BigDecimal twistAngle, CosinePaletteStrategy palette) {
        super(posX, posY, posZ, orientation, fov, maxRayDistance, step);
        this.holeRatio = holeRatio;
        this.twistAngle = twistAngle;
        this.palette = palette;
    }

    @Override
    public MengerViewState withPosition(BigDecimal newPosX, BigDecimal newPosY, BigDecimal newPosZ) {
        return new MengerViewState(newPosX, newPosY, newPosZ, orientation, fov, maxRayDistance, step, holeRatio, twistAngle, palette);
    }

    @Override
    public MengerViewState withOrientation(Quaterniondc newOrientation) {
        return new MengerViewState(posX, posY, posZ, newOrientation, fov, maxRayDistance, step, holeRatio, twistAngle, palette);
    }

    @Override
    public MengerViewState withFov(BigDecimal newFov) {
        return new MengerViewState(posX, posY, posZ, orientation, newFov, maxRayDistance, step, holeRatio, twistAngle, palette);
    }

    @Override
    public MengerViewState withMaxRayDistance(BigDecimal newMaxRayDistance) {
        return new MengerViewState(posX, posY, posZ, orientation, fov, newMaxRayDistance, step, holeRatio, twistAngle, palette);
    }

    @Override
    public MengerViewState withStep(BigDecimal newStep) {
        return new MengerViewState(posX, posY, posZ, orientation, fov, maxRayDistance, newStep, holeRatio, twistAngle, palette);
    }

    public MengerViewState withHoleRatio(BigDecimal newHoleRatio) {
        return new MengerViewState(posX, posY, posZ, orientation, fov, maxRayDistance, step, newHoleRatio, twistAngle, palette);
    }

    public MengerViewState withTwistAngle(BigDecimal newTwistAngle) {
        return new MengerViewState(posX, posY, posZ, orientation, fov, maxRayDistance, step, holeRatio, newTwistAngle, palette);
    }

    public MengerViewState withPalette(CosinePaletteStrategy newPalette) {
        return new MengerViewState(posX, posY, posZ, orientation, fov, maxRayDistance, step, holeRatio, twistAngle, newPalette);
    }

    @Override
    public void dumpBytes(AbstractBytesWriter writer) {
        super.dumpBytes(writer);
        writer.putBigDouble(holeRatio)
                .putBigDouble(twistAngle);
        dumpPaletteBytes(writer);
    }
}

