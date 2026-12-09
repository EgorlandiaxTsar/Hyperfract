package com.egorgoncharov.hyperfract.fractal.tridimensional;

import com.egorgoncharov.hyperfract.config.Configuration;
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

    protected static String DEFAULT_POS_X_KEY = "x";
    protected static String DEFAULT_POS_Y_KEY = "y";
    protected static String DEFAULT_POS_Z_KEY = "z";
    protected static String DEFAULT_ORIENTATION_ALPHA_KEY = "alpha";
    protected static String DEFAULT_ORIENTATION_BETA_KEY = "beta";
    protected static String DEFAULT_ORIENTATION_THETA_KEY = "theta";
    protected static String DEFAULT_FOV_KEY = "fov";
    protected static String DEFAULT_MAX_RAY_DISTANCE_KEY = "max-ray-distance";
    protected static String DEFAULT_STEP_KEY = "step";

    protected BigDecimal defaultPosX;
    protected BigDecimal defaultPosY;
    protected BigDecimal defaultPosZ;
    protected double defaultOrientationAlpha;
    protected double defaultOrientationBeta;
    protected double defaultOrientationTheta;
    protected BigDecimal defaultFov;
    protected BigDecimal defaultMaxRayDistance;
    protected BigDecimal defaultStep;
    protected double speedScale = 1.0;

    protected AbstractFractal3D(Class<? extends Fractal3D<?>> fractalClass, T defaultView, ShaderList shaders) {
        super(fractalClass, defaultView, shaders);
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

    @Override
    public void loadConfiguration() {
        super.loadConfiguration();
        defaultPosX = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_POS_X_KEY,
                BigDecimal::new,
                Configuration.reportMalformedConfigurationKey(DEFAULT_POS_X_KEY, BigDecimal.ZERO)
        );
        defaultPosY = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_POS_Y_KEY,
                BigDecimal::new,
                Configuration.reportMalformedConfigurationKey(DEFAULT_POS_Y_KEY, BigDecimal.ZERO)
        );
        defaultPosZ = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_POS_Z_KEY,
                BigDecimal::new,
                Configuration.reportMalformedConfigurationKey(DEFAULT_POS_Z_KEY, BigDecimal.ZERO)
        );
        defaultOrientationAlpha = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_ORIENTATION_ALPHA_KEY,
                v -> Math.toRadians(Double.parseDouble(v)),
                Configuration.reportMalformedConfigurationKey(DEFAULT_ORIENTATION_ALPHA_KEY, .0)
        );
        defaultOrientationBeta = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_ORIENTATION_BETA_KEY,
                v -> Math.toRadians(Double.parseDouble(v)),
                Configuration.reportMalformedConfigurationKey(DEFAULT_ORIENTATION_BETA_KEY, .0)
        );
        defaultOrientationTheta = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_ORIENTATION_THETA_KEY,
                v -> Math.toRadians(Double.parseDouble(v)),
                Configuration.reportMalformedConfigurationKey(DEFAULT_ORIENTATION_THETA_KEY, .0)
        );
        defaultFov = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_FOV_KEY,
                v -> BigDecimal.valueOf(Math.tan(Math.toRadians(Double.parseDouble(v) * 0.5))),
                Configuration.reportMalformedConfigurationKey(DEFAULT_FOV_KEY, new BigDecimal("1.745"))
        );
        defaultMaxRayDistance = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_MAX_RAY_DISTANCE_KEY,
                BigDecimal::new,
                Configuration.reportMalformedConfigurationKey(DEFAULT_MAX_RAY_DISTANCE_KEY, new BigDecimal("100.0"))
        );
        defaultStep = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_STEP_KEY,
                BigDecimal::new,
                Configuration.reportMalformedConfigurationKey(DEFAULT_STEP_KEY, BigDecimal.ONE)
        );
        //noinspection unchecked
        setDefaultView((T) defaultView
                .withPosition(defaultPosX, defaultPosY, defaultPosZ)
                .withOrientation(new Quaterniond().rotationXYZ(defaultOrientationAlpha, defaultOrientationBeta, defaultOrientationTheta))
                .withFov(defaultFov)
                .withMaxRayDistance(defaultMaxRayDistance)
                .withStep(defaultStep));
    }
}
