package com.egorgoncharov.hyperfract.fractal.tridimensional;

import com.egorgoncharov.hyperfract.injection.annotation.EventsResolver;
import com.egorgoncharov.hyperfract.rendering.shader.Shader;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderFormat;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderList;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderType;
import com.egorgoncharov.hyperfract.rendering.state.tridimensional.MandelbulbViewState;
import com.egorgoncharov.hyperfract.window.event.MandelbulbEventsResolver;
import lombok.extern.slf4j.Slf4j;
import org.joml.Quaterniond;

import java.math.BigDecimal;
import java.util.List;

@EventsResolver(MandelbulbEventsResolver.class)
@Slf4j
public class MandelbulbFractal extends AbstractFractal3D<MandelbulbViewState> {
    private static final BigDecimal MIN_POWER = new BigDecimal("2.0");
    private static final BigDecimal MAX_POWER = new BigDecimal("24.0");

    public MandelbulbFractal() {
        super(
                new MandelbulbViewState(
                        BigDecimal.ZERO,
                        BigDecimal.ZERO,
                        new BigDecimal("-300"),
                        new Quaterniond(),
                        new BigDecimal("0.85"),
                        new BigDecimal("50.0"),
                        BigDecimal.ZERO,
                        new BigDecimal("8.0")
                ),
                new ShaderList(List.of(
                        new Shader("/shaders/spirv/fullscreen.vert.spv", ShaderType.VERTEX, ShaderFormat.SPIRV),
                        new Shader("/shaders/spirv/mandelbulb.frag.spv", ShaderType.FRAGMENT, ShaderFormat.SPIRV)
                ))
        );
    }

    public void changePowerBy(BigDecimal delta) {
        MandelbulbViewState state = this.currentState.get();
        BigDecimal clamped = state.getPower().add(delta).max(MIN_POWER).min(MAX_POWER);
        log.trace("Changing Mandelbulb power to: {}", clamped);
        pushEvent(state.withPower(clamped));
    }
}