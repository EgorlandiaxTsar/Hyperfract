package com.egorgoncharov.hyperfract.rendering.state.tridimensional;

import com.egorgoncharov.hyperfract.rendering.writer.AbstractBytesWriter;
import lombok.Getter;
import org.joml.Quaterniondc;

import java.math.BigDecimal;

@Getter
public class MandelbulbViewState extends ViewState3D {
    protected final BigDecimal power;

    public MandelbulbViewState() {
        super();
        this.power = BigDecimal.ZERO;
    }

    public MandelbulbViewState(BigDecimal posX, BigDecimal posY, BigDecimal posZ, Quaterniondc orientation, BigDecimal fov, BigDecimal maxRayDistance, BigDecimal step, BigDecimal power) {
        super(posX, posY, posZ, orientation, fov, maxRayDistance, step);
        this.power = power;
    }

    @Override
    public MandelbulbViewState withPosition(BigDecimal newPosX, BigDecimal newPosY, BigDecimal newPosZ) {
        return new MandelbulbViewState(newPosX, newPosY, newPosZ, orientation, fov, maxRayDistance, step, power);
    }

    @Override
    public MandelbulbViewState withOrientation(Quaterniondc newOrientation) {
        return new MandelbulbViewState(posX, posY, posZ, newOrientation, fov, maxRayDistance, step, power);
    }

    @Override
    public MandelbulbViewState withFov(BigDecimal newFov) {
        return new MandelbulbViewState(posX, posY, posZ, orientation, newFov, maxRayDistance, step, power);
    }

    @Override
    public MandelbulbViewState withMaxRayDistance(BigDecimal newMaxRayDistance) {
        return new MandelbulbViewState(posX, posY, posZ, orientation, fov, newMaxRayDistance, step, power);
    }

    @Override
    public MandelbulbViewState withStep(BigDecimal newStep) {
        return new MandelbulbViewState(posX, posY, posZ, orientation, fov, maxRayDistance, newStep, power);
    }

    public MandelbulbViewState withPower(BigDecimal newPower) {
        return new MandelbulbViewState(posX, posY, posZ, orientation, fov, maxRayDistance, step, newPower);
    }

    @Override
    public void dumpBytes(AbstractBytesWriter writer) {
        super.dumpBytes(writer);
        writer.putBigDouble(power);
    }
}

