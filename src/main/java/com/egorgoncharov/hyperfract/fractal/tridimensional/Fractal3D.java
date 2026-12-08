package com.egorgoncharov.hyperfract.fractal.tridimensional;

import com.egorgoncharov.hyperfract.fractal.Fractal;
import com.egorgoncharov.hyperfract.rendering.state.tridimensional.ViewState3D;
import org.joml.Quaterniondc;
import org.joml.Vector3dc;

import java.math.BigDecimal;

public interface Fractal3D<T extends ViewState3D> extends Fractal<T> {
    void moveBy(Vector3dc delta);

    void rotateBy(Quaterniondc delta);

    void zoomFovBy(BigDecimal delta);

    void stepBy(BigDecimal delta);

    void scaleSpeedBy(double factor);
}
