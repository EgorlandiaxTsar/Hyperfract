package com.egorgoncharov.hyperfract.rendering.state.bidimensional;

import com.egorgoncharov.hyperfract.rendering.state.ViewState;
import com.egorgoncharov.hyperfract.rendering.writer.AbstractBytesWriter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Getter
@RequiredArgsConstructor
public class ViewState2D implements ViewState {
    protected final BigDecimal centerX;
    protected final BigDecimal centerY;
    protected final BigDecimal rotation;
    protected final BigDecimal zoom;

    public ViewState2D() {
        this(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    public ViewState2D withCenter(BigDecimal newCenterX, BigDecimal newCenterY) {
        return new ViewState2D(newCenterX, newCenterY, rotation, zoom);
    }

    public ViewState2D withRotation(BigDecimal newRotation) {
        return new ViewState2D(centerX, centerY, newRotation, zoom);
    }

    public ViewState2D withZoom(BigDecimal newZoom) {
        return new ViewState2D(centerX, centerY, rotation, newZoom);
    }

    @Override
    public void dumpBytes(AbstractBytesWriter writer) {
        writer.putBigDouble(centerX)
                .putBigDouble(centerY)
                .putBigDouble(rotation)
                .putBigDouble(zoom);
    }
}
