package com.egorgoncharov.hyperfract.fractal.tridimensional;

import com.egorgoncharov.hyperfract.config.Configuration;
import com.egorgoncharov.hyperfract.injection.annotation.EventsResolver;
import com.egorgoncharov.hyperfract.rendering.palette.CosinePaletteStrategy;
import com.egorgoncharov.hyperfract.rendering.shader.Shader;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderFormat;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderList;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderType;
import com.egorgoncharov.hyperfract.rendering.state.tridimensional.MandelbulbViewState;
import com.egorgoncharov.hyperfract.window.event.MandelbulbEventsResolver;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;

@EventsResolver(MandelbulbEventsResolver.class)
@Slf4j
public class MandelbulbFractal extends AbstractFractal3D<MandelbulbViewState> {
    private static final BigDecimal MIN_POWER = new BigDecimal("2.0");
    private static final BigDecimal MAX_POWER = new BigDecimal("24.0");

    protected static final String DEFAULT_POWER_KEY = "power";

    protected BigDecimal defaultPower;

    public MandelbulbFractal() {
        super(MandelbulbFractal.class, new MandelbulbViewState(), new ShaderList(List.of(
                new Shader("/shaders/spirv/fullscreen.vert.spv", ShaderType.VERTEX, ShaderFormat.SPIRV),
                new Shader("/shaders/spirv/mandelbulb.frag.spv", ShaderType.FRAGMENT, ShaderFormat.SPIRV)
        )));
    }

    @Override
    public void loadConfiguration() {
        super.loadConfiguration();
        defaultPower = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_POWER_KEY,
                BigDecimal::new,
                Configuration.reportMalformedConfigurationKey(DEFAULT_POWER_KEY, new BigDecimal("8"))
        );
        setDefaultView(defaultView
                .withPower(defaultPower)
                .withPalette((CosinePaletteStrategy) configuration.getConfiguredPalette(MandelbulbFractal.class)));
    }

    public void changePowerBy(BigDecimal delta) {
        MandelbulbViewState state = this.currentState.get();
        BigDecimal clamped = state.getPower().add(delta).max(MIN_POWER).min(MAX_POWER);
        log.trace("Changing Mandelbulb power to: {}", clamped);
        pushEvent(state.withPower(clamped));
    }
}