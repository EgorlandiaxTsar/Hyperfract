package com.egorgoncharov.hyperfract.fractal.tridimensional;

import com.egorgoncharov.hyperfract.fractal.AbstractFractal;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderList;
import com.egorgoncharov.hyperfract.rendering.state.tridimensional.ViewState3D;
import lombok.extern.slf4j.Slf4j;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.math.BigDecimal;
import java.math.MathContext;

@Slf4j
public abstract class AbstractFractal3D<T extends ViewState3D> extends AbstractFractal<T> implements Fractal3D<T> {
    protected static final MathContext MATH_CTX = MathContext.DECIMAL128;
    protected static final BigDecimal MIN_FOV = new BigDecimal("0.05");
    protected static final BigDecimal MAX_FOV = new BigDecimal("2.2");

    protected double speedScale = 1.0;

    public AbstractFractal3D(T defaultView, ShaderList shaders) {
        super(defaultView, shaders);
    }

    @Override
    public void resetView() {
        this.speedScale = 1.0;
        super.resetView();
    }

    @Override
    public void stepBy(BigDecimal delta) {
        log.trace("Stepping by: delta={}", delta);
        T currentState = this.currentState.get();
        //noinspection unchecked
        pushEvent((T) currentState.withStep(currentState.getStep().add(delta).max(new BigDecimal("-4")).min(new BigDecimal("48"))));
    }

    @Override
    public void zoomFovBy(BigDecimal delta) {
        log.trace("Zoom FOV by: delta={}", delta);
        T currentState = this.currentState.get();
        BigDecimal clamped = currentState.getFov().add(delta).max(MIN_FOV).min(MAX_FOV);
        //noinspection unchecked
        pushEvent((T) currentState.withFov(clamped));
    }

    @Override
    public void rotateBy(Quaterniondc delta) {
        log.trace("Rotate by: deltaX={}, deltaY={}, deltaZ={}, deltaW={}", delta.x(), delta.y(), delta.z(), delta.w());
        T currentState = this.currentState.get();
        Quaterniondc q = currentState.getOrientation();
        Vector3d forward = q.transform(new Vector3d(0.0, 0.0, -1.0));
        Vector3d deltaAngles = delta.getEulerAnglesYXZ(new Vector3d());
        double currentPitch = Math.asin(Math.clamp(forward.y, -1.0, 1.0));
        double clampedPitchDelta = Math.clamp(currentPitch + deltaAngles.x, -Math.toRadians(89.0), Math.toRadians(89.0)) - currentPitch;
        Quaterniond newOrientation = new Quaterniond()
                .rotateY(deltaAngles.y)
                .mul(q)
                .rotateX(clampedPitchDelta)
                .normalize();
        //noinspection unchecked
        pushEvent((T) currentState.withOrientation(newOrientation));
    }

    @Override
    public void moveBy(Vector3dc delta) {
        log.trace("Move by: deltaX={}, deltaY={}, deltaZ={}", delta.x(), delta.y(), delta.z());
        T currentState = this.currentState.get();
        Vector3d scaledDelta = new Vector3d(delta).mul(speedScale);
        Vector3d rotatedDelta = currentState.getOrientation().transform(scaledDelta, new Vector3d());
        BigDecimal newX = currentState.getPosX().add(BigDecimal.valueOf(rotatedDelta.x), MATH_CTX);
        BigDecimal newY = currentState.getPosY().add(BigDecimal.valueOf(rotatedDelta.y), MATH_CTX);
        BigDecimal newZ = currentState.getPosZ().add(BigDecimal.valueOf(rotatedDelta.z), MATH_CTX);
        //noinspection unchecked
        pushEvent((T) currentState.withPosition(newX, newY, newZ));
    }

    @Override
    public void scaleSpeedBy(double factor) {
        this.speedScale = Math.clamp(this.speedScale * factor, 1e-5, 10.0);
        log.trace("Updated 3D speedScale to: {}", speedScale);
    }
}
