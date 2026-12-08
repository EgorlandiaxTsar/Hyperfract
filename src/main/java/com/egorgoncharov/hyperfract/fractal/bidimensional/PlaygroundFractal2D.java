package com.egorgoncharov.hyperfract.fractal.bidimensional;

import com.egorgoncharov.hyperfract.injection.annotation.EventsResolver;
import com.egorgoncharov.hyperfract.rendering.shader.Shader;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderFormat;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderList;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderType;
import com.egorgoncharov.hyperfract.rendering.state.bidimensional.ViewState2D;
import com.egorgoncharov.hyperfract.window.event.EventsResolver2D;

import java.math.BigDecimal;
import java.util.List;

@EventsResolver(EventsResolver2D.class)
public class PlaygroundFractal2D extends AbstractFractal2D<ViewState2D> {
    public PlaygroundFractal2D() {
        super(
                new ViewState2D(
                        BigDecimal.ZERO,
                        BigDecimal.ZERO,
                        BigDecimal.ZERO,
                        BigDecimal.ONE
                ),
                new ShaderList(List.of(
                        new Shader("/shaders/spirv/fullscreen.vert.spv", ShaderType.VERTEX, ShaderFormat.SPIRV),
                        new Shader("/shaders/spirv/playground2d.frag.spv", ShaderType.FRAGMENT, ShaderFormat.SPIRV)
                ))
        );
    }
}
