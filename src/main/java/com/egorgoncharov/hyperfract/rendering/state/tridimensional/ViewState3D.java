package com.egorgoncharov.hyperfract.rendering.state.tridimensional;

import com.egorgoncharov.hyperfract.rendering.state.ViewState;
import com.egorgoncharov.hyperfract.rendering.writer.AbstractBytesWriter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.With;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;

import java.math.BigDecimal;

@Getter
@RequiredArgsConstructor
public class ViewState3D implements ViewState {
    protected final BigDecimal posX;
    protected final BigDecimal posY;
    protected final BigDecimal posZ;
    @With
    protected final Quaterniondc orientation;
    @With
    protected final BigDecimal fov;
    @With
    protected final BigDecimal maxRayDistance;
    @With
    protected final BigDecimal step;

    public ViewState3D() {
        this(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, new Quaterniond(), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    public ViewState3D withPosition(BigDecimal newPosX, BigDecimal newPosY, BigDecimal newPosZ) {
        return new ViewState3D(newPosX, newPosY, newPosZ, orientation, fov, maxRayDistance, step);
    }

    @Override
    public void dumpBytes(AbstractBytesWriter writer) {
        writer.putBigDouble(posX)
                .putBigDouble(posY)
                .putBigDouble(posZ)
                .putVec4(
                        (float) orientation.x(),
                        (float) orientation.y(),
                        (float) orientation.z(),
                        (float) orientation.w()
                )
                .putBigDouble(fov)
                .putBigDouble(maxRayDistance)
                .putBigDouble(step);
    }
}
