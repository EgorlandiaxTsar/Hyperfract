package com.egorgoncharov.hyperfract.fractal.tridimensional;

import com.egorgoncharov.hyperfract.injection.annotation.EventsResolver;
import com.egorgoncharov.hyperfract.rendering.shader.Shader;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderFormat;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderList;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderType;
import com.egorgoncharov.hyperfract.rendering.state.tridimensional.ViewState3D;
import com.egorgoncharov.hyperfract.window.event.EventsResolver3D;
import org.joml.Quaterniond;

import java.math.BigDecimal;
import java.util.List;

@EventsResolver(EventsResolver3D.class)
public class PlaygroundFractal3D extends AbstractFractal3D<ViewState3D> {
    public PlaygroundFractal3D() {
        super(
                new ViewState3D(
                        BigDecimal.ZERO,
                        BigDecimal.ZERO,
                        BigDecimal.ZERO,
                        new Quaterniond(),
                        BigDecimal.ZERO,
                        BigDecimal.ONE,
                        BigDecimal.ZERO
                ),
                new ShaderList(List.of(
                        new Shader("/shaders/spirv/fullscreen.vert.spv", ShaderType.VERTEX, ShaderFormat.SPIRV),
                        new Shader("/shaders/spirv/playground3d.frag.spv", ShaderType.FRAGMENT, ShaderFormat.SPIRV)
                ))
        );
    }
}
