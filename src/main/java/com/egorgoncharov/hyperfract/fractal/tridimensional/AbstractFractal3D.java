package com.egorgoncharov.hyperfract.fractal.tridimensional;

import com.egorgoncharov.hyperfract.fractal.AbstractFractal;
import com.egorgoncharov.hyperfract.rendering.state.ViewState3D;
import lombok.extern.slf4j.Slf4j;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.math.BigDecimal;

@Slf4j
public abstract class AbstractFractal3D<T extends ViewState3D> extends AbstractFractal<T> implements Fractal3D<T> {
    public AbstractFractal3D(T initialState) {
        super(initialState);
    }

    @Override
    public void stepBy(BigDecimal delta) {
        log.trace("Stepping by: delta={}", delta);
        T currentState = this.currentState.get();
        //noinspection unchecked
        pushEvent((T) currentState.withStep(currentState.getStep().add(delta)));
    }

    @Override
    public void zoomFovBy(BigDecimal delta) {
        log.trace("Zoom FOV by: delta={}", delta);
        T currentState = this.currentState.get();
        //noinspection unchecked
        pushEvent((T) currentState.withFov(currentState.getFov().add(delta)));
    }

    @Override
    public void rotateBy(Quaterniondc delta) {
        log.trace("Rotate by: deltaX={}, deltaY={}, deltaZ={}, deltaW={}", delta.x(), delta.y(), delta.z(), delta.w());
        T currentState = this.currentState.get();
        Quaterniond newOrientation = new Quaterniond();
        currentState.getOrientation().mul(delta, newOrientation).normalize();
        //noinspection unchecked
        pushEvent((T) currentState.withOrientation(newOrientation));
    }

    @Override
    public void moveBy(Vector3dc delta) {
        log.trace("Move by: deltaX={}, deltaY={}, deltaZ={}", delta.x(), delta.y(), delta.z());
        T currentState = this.currentState.get();
        Vector3d rotatedDelta = currentState.getOrientation().transform(delta, new Vector3d());
        Vector3d newPosition = currentState.getPositon().add(rotatedDelta, new Vector3d());
        //noinspection unchecked
        pushEvent((T) currentState.withPositon(newPosition));
    }
}
