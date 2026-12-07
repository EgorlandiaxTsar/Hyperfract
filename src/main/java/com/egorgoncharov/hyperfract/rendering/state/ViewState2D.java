package com.egorgoncharov.hyperfract.rendering.state;

import com.egorgoncharov.hyperfract.rendering.writer.AbstractBytesWriter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.With;
import org.joml.Vector2dc;

import java.math.BigDecimal;

@Getter
@RequiredArgsConstructor
public class ViewState2D implements ViewState {
    @With
    private final Vector2dc center;
    @With
    private final BigDecimal rotation; // radians
    @With
    private final BigDecimal zoom;

    @Override
    public void dumpBytes(AbstractBytesWriter writer) {
        writer.putVec2((float) center.x(), (float) center.y())
                .putBigDouble(rotation)
                .putBigDouble(zoom);
    }
}
