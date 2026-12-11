package com.egorgoncharov.hyperfract.rendering.state.tridimensional;

import com.egorgoncharov.hyperfract.rendering.palette.CosinePaletteStrategy;
import com.egorgoncharov.hyperfract.rendering.palette.PaletteSupport;
import com.egorgoncharov.hyperfract.rendering.writer.AbstractBytesWriter;
import lombok.Getter;
import org.joml.Quaterniondc;
import org.joml.Vector4d;
import org.joml.Vector4dc;

import java.math.BigDecimal;

@Getter
public class QuaternionJuliaViewState extends ViewState3D implements PaletteSupport<CosinePaletteStrategy> {
    protected final Vector4dc juliaC;
    protected final BigDecimal sliceW;
    protected final CosinePaletteStrategy palette;

    public QuaternionJuliaViewState() {
        super();
        this.juliaC = new Vector4d();
        this.sliceW = BigDecimal.ZERO;
        this.palette = new CosinePaletteStrategy();
    }

    public QuaternionJuliaViewState(BigDecimal posX, BigDecimal posY, BigDecimal posZ, Quaterniondc orientation, BigDecimal fov, BigDecimal maxRayDistance, BigDecimal step, Vector4dc juliaC, BigDecimal sliceW, CosinePaletteStrategy palette) {
        super(posX, posY, posZ, orientation, fov, maxRayDistance, step);
        this.juliaC = juliaC;
        this.sliceW = sliceW;
        this.palette = palette;
    }

    @Override
    public QuaternionJuliaViewState withPosition(BigDecimal newPosX, BigDecimal newPosY, BigDecimal newPosZ) {
        return new QuaternionJuliaViewState(newPosX, newPosY, newPosZ, orientation, fov, maxRayDistance, step, juliaC, sliceW, palette);
    }

    @Override
    public QuaternionJuliaViewState withOrientation(Quaterniondc newOrientation) {
        return new QuaternionJuliaViewState(posX, posY, posZ, newOrientation, fov, maxRayDistance, step, juliaC, sliceW, palette);
    }

    @Override
    public QuaternionJuliaViewState withFov(BigDecimal newFov) {
        return new QuaternionJuliaViewState(posX, posY, posZ, orientation, newFov, maxRayDistance, step, juliaC, sliceW, palette);
    }

    @Override
    public QuaternionJuliaViewState withMaxRayDistance(BigDecimal newMaxRayDistance) {
        return new QuaternionJuliaViewState(posX, posY, posZ, orientation, fov, newMaxRayDistance, step, juliaC, sliceW, palette);
    }

    @Override
    public QuaternionJuliaViewState withStep(BigDecimal newStep) {
        return new QuaternionJuliaViewState(posX, posY, posZ, orientation, fov, maxRayDistance, newStep, juliaC, sliceW, palette);
    }

    public QuaternionJuliaViewState withJuliaC(Vector4dc newJuliaC) {
        return new QuaternionJuliaViewState(posX, posY, posZ, orientation, fov, maxRayDistance, step, newJuliaC, sliceW, palette);
    }

    public QuaternionJuliaViewState withSliceW(BigDecimal newSliceW) {
        return new QuaternionJuliaViewState(posX, posY, posZ, orientation, fov, maxRayDistance, step, juliaC, newSliceW, palette);
    }

    public QuaternionJuliaViewState withPalette(CosinePaletteStrategy newPalette) {
        return new QuaternionJuliaViewState(posX, posY, posZ, orientation, fov, maxRayDistance, step, juliaC, sliceW, newPalette);
    }

    @Override
    public void dumpBytes(AbstractBytesWriter writer) {
        super.dumpBytes(writer);
        writer.putVec4(
                (float) juliaC.x(),
                (float) juliaC.y(),
                (float) juliaC.z(),
                (float) juliaC.w()
        ).putBigDouble(sliceW);
        dumpPaletteBytes(writer);
    }
}

