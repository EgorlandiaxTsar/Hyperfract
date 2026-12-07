package com.egorgoncharov.hyperfract.rendering.state;

import com.egorgoncharov.hyperfract.rendering.writer.AbstractBytesWriter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.With;
import org.joml.Quaterniondc;
import org.joml.Vector3dc;

import java.math.BigDecimal;

@Getter
@RequiredArgsConstructor
public class ViewState3D implements ViewState {
    @With
    private final Vector3dc positon;
    @With
    private final Quaterniondc orientation;
    @With
    private final BigDecimal fov;
    @With
    private final BigDecimal maxRayDistance;
    @With
    private final BigDecimal step;

    @Override
    public void dumpBytes(AbstractBytesWriter writer) {
        writer.putVec3((float) positon.x(), (float) positon.y(), (float) positon.z())
                .putVec4((float) orientation.x(), (float) orientation.y(), (float) orientation.z(), (float) orientation.w())
                .putBigDouble(fov)
                .putBigDouble(maxRayDistance)
                .putBigDouble(step);
    }
}
