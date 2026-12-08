package com.egorgoncharov.hyperfract.fractal.tridimensional;

import com.egorgoncharov.hyperfract.injection.annotation.EventsResolver;
import com.egorgoncharov.hyperfract.rendering.shader.Shader;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderFormat;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderList;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderType;
import com.egorgoncharov.hyperfract.rendering.state.tridimensional.MengerViewState;
import com.egorgoncharov.hyperfract.window.event.MengerEventsResolver;
import lombok.extern.slf4j.Slf4j;
import org.joml.Quaterniond;

import java.math.BigDecimal;
import java.util.List;

@EventsResolver(MengerEventsResolver.class)
@Slf4j
public class MengerFractal extends AbstractFractal3D<MengerViewState> {
    private static final BigDecimal MIN_HOLE_RATIO = new BigDecimal("0.05");
    private static final BigDecimal MAX_HOLE_RATIO = new BigDecimal("0.48");

    public MengerFractal() {
        super(
                new MengerViewState(
                        BigDecimal.ZERO,
                        BigDecimal.ZERO,
                        new BigDecimal("6.5"),
                        new Quaterniond(),
                        new BigDecimal("0.85"),
                        new BigDecimal("120.0"),
                        BigDecimal.ZERO,
                        new BigDecimal("0.3333333"),
                        BigDecimal.ZERO
                ),
                new ShaderList(List.of(
                        new Shader("/shaders/spirv/fullscreen.vert.spv", ShaderType.VERTEX, ShaderFormat.SPIRV),
                        new Shader("/shaders/spirv/menger.frag.spv", ShaderType.FRAGMENT, ShaderFormat.SPIRV)
                ))
        );
    }

    public void changeHoleRatioBy(BigDecimal delta) {
        MengerViewState state = this.currentState.get();
        BigDecimal clamped = state.getHoleRatio().add(delta).max(MIN_HOLE_RATIO).min(MAX_HOLE_RATIO);
        log.trace("Changing Menger holeRatio to: {}", clamped);
        pushEvent(state.withHoleRatio(clamped));
    }

    public void changeTwistAngleBy(BigDecimal delta) {
        MengerViewState state = this.currentState.get();
        BigDecimal next = state.getTwistAngle().add(delta);
        log.trace("Changing Menger twistAngle to: {}", next);
        pushEvent(state.withTwistAngle(next));
    }
}

