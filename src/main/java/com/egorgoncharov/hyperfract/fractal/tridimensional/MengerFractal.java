package com.egorgoncharov.hyperfract.fractal.tridimensional;

import com.egorgoncharov.hyperfract.config.Configuration;
import com.egorgoncharov.hyperfract.injection.annotation.EventsResolver;
import com.egorgoncharov.hyperfract.rendering.palette.CosinePaletteStrategy;
import com.egorgoncharov.hyperfract.rendering.shader.Shader;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderFormat;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderList;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderType;
import com.egorgoncharov.hyperfract.rendering.state.tridimensional.MengerViewState;
import com.egorgoncharov.hyperfract.window.event.MengerEventsResolver;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;

@EventsResolver(MengerEventsResolver.class)
@Slf4j
public class MengerFractal extends AbstractFractal3D<MengerViewState> {
    private static final BigDecimal MIN_HOLE_RATIO = new BigDecimal("0.05");
    private static final BigDecimal MAX_HOLE_RATIO = new BigDecimal("0.48");

    protected static final String DEFAULT_HOLE_RATIO_KEY = "hole-ratio";
    protected static final String DEFAULT_TWIST_ANGLE_KEY = "twist-angle";

    protected BigDecimal holeRatioKey;
    protected BigDecimal twistAngleKey;

    public MengerFractal() {
        super(MengerFractal.class, new MengerViewState(), new ShaderList(List.of(
                        new Shader("/shaders/spirv/fullscreen.vert.spv", ShaderType.VERTEX, ShaderFormat.SPIRV),
                        new Shader("/shaders/spirv/menger.frag.spv", ShaderType.FRAGMENT, ShaderFormat.SPIRV)
                ))
        );
    }

    @Override
    public void loadConfiguration() {
        super.loadConfiguration();
        holeRatioKey = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_HOLE_RATIO_KEY,
                BigDecimal::new,
                Configuration.reportMalformedConfigurationKey(DEFAULT_HOLE_RATIO_KEY, new BigDecimal("0.333"))
        );
        twistAngleKey = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_TWIST_ANGLE_KEY,
                v -> new BigDecimal(Math.toRadians(Double.parseDouble(v))),
                Configuration.reportMalformedConfigurationKey(DEFAULT_TWIST_ANGLE_KEY, new BigDecimal("0"))
        );
        setDefaultView(defaultView
                .withHoleRatio(holeRatioKey)
                .withTwistAngle(twistAngleKey)
                .withPalette((CosinePaletteStrategy) configuration.getConfiguredPalette(MengerFractal.class)));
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

