package com.egorgoncharov.hyperfract.fractal.bidimensional;

import com.egorgoncharov.hyperfract.injection.annotation.EventsResolver;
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
    public JuliaFractal() {
        super(
                new JuliaViewState(
                        BigDecimal.ZERO,
                        BigDecimal.ZERO,
                        BigDecimal.ZERO,
                        BigDecimal.valueOf(0.25),
                        new BigDecimal("-0.7321"),
                        new BigDecimal("0.1895")
                ),
                new ShaderList(List.of(
                        new Shader("/shaders/spirv/fullscreen.vert.spv", ShaderType.VERTEX, ShaderFormat.SPIRV),
                        new Shader("/shaders/spirv/julia.frag.spv", ShaderType.FRAGMENT, ShaderFormat.SPIRV)
                ))
        );
    }

    public void morphConstantBy(double dx, double dy) {
        JuliaViewState state = this.currentState.get();
        BigDecimal newCx = state.getCx().add(BigDecimal.valueOf(dx));
        BigDecimal newCy = state.getCy().subtract(BigDecimal.valueOf(dy));
        log.trace("Morphing Julia constant to: cx={}, cy={}", newCx, newCy);
        pushEvent(state.withJuliaConstant(newCx, newCy));
    }
}