package com.egorgoncharov.hyperfract.fractal.bidimensional;

import com.egorgoncharov.hyperfract.fractal.Fractal;
import com.egorgoncharov.hyperfract.rendering.state.bidimensional.ViewState2D;
import org.joml.Vector2dc;

import java.math.BigDecimal;

public interface Fractal2D<T extends ViewState2D> extends Fractal<T> {
    void panBy(Vector2dc delta);

    void zoomBy(BigDecimal factor, Vector2dc zoomHook);

    void rotateBy(BigDecimal delta);
}
