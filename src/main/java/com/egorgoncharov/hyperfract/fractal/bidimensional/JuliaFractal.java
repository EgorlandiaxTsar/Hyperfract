package com.egorgoncharov.hyperfract.fractal.bidimensional;

import com.egorgoncharov.hyperfract.config.Configuration;
import com.egorgoncharov.hyperfract.injection.annotation.EventsResolver;
import com.egorgoncharov.hyperfract.rendering.palette.CosinePaletteStrategy;
import com.egorgoncharov.hyperfract.rendering.shader.Shader;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderFormat;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderList;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderType;
import com.egorgoncharov.hyperfract.rendering.state.bidimensional.JuliaViewState;
import com.egorgoncharov.hyperfract.window.event.JuliaEventsResolver;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;

@EventsResolver(JuliaEventsResolver.class)
@Slf4j
public class JuliaFractal extends AbstractFractal2D<JuliaViewState> {
    protected static String DEFAULT_CX_KEY = "cx";
    protected static String DEFAULT_CY_KEY = "cy";

    protected BigDecimal defaultCx;
    protected BigDecimal defaultCy;

    public JuliaFractal() {
        super(JuliaFractal.class, new JuliaViewState(), new ShaderList(List.of(
                new Shader("/shaders/spirv/fullscreen.vert.spv", ShaderType.VERTEX, ShaderFormat.SPIRV),
                new Shader("/shaders/spirv/julia.frag.spv", ShaderType.FRAGMENT, ShaderFormat.SPIRV)
        )));
    }

    @Override
    public void loadConfiguration() {
        super.loadConfiguration();
        defaultCx = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_CX_KEY,
                BigDecimal::new,
                Configuration.reportMalformedConfigurationKey(DEFAULT_CX_KEY, new BigDecimal("-0.7321"))
        );
        defaultCy = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_CY_KEY,
                BigDecimal::new,
                Configuration.reportMalformedConfigurationKey(DEFAULT_CY_KEY, new BigDecimal("0.1895"))
        );
        setDefaultView(defaultView
                .withJuliaConstant(defaultCx, defaultCy)
                .withPalette((CosinePaletteStrategy) configuration.getConfiguredPalette(JuliaFractal.class)));
    }

    public void morphConstantBy(double dx, double dy) {
        JuliaViewState state = this.currentState.get();
        BigDecimal newCx = state.getCx().add(BigDecimal.valueOf(dx), MATH_CTX);
        BigDecimal newCy = state.getCy().subtract(BigDecimal.valueOf(dy), MATH_CTX);
        log.trace("Morphing Julia constant to: cx={}, cy={}", newCx, newCy);
        pushEvent(state.withJuliaConstant(newCx, newCy));
    }
}