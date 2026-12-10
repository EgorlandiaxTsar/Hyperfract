package com.egorgoncharov.hyperfract.fractal.bidimensional;

import com.egorgoncharov.hyperfract.injection.annotation.EventsResolver;
import com.egorgoncharov.hyperfract.rendering.palette.CosinePaletteStrategy;
import com.egorgoncharov.hyperfract.rendering.shader.Shader;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderFormat;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderList;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderType;
import com.egorgoncharov.hyperfract.rendering.state.bidimensional.SierpinskiCarpetViewState;
import com.egorgoncharov.hyperfract.window.event.EventsResolver2D;

import java.util.List;

@EventsResolver(EventsResolver2D.class)
public class SierpinskiCarpetFractal extends AbstractFractal2D<SierpinskiCarpetViewState> {
    public SierpinskiCarpetFractal() {
        super(SierpinskiCarpetFractal.class, new SierpinskiCarpetViewState(), new ShaderList(List.of(
                new Shader("/shaders/spirv/fullscreen.vert.spv", ShaderType.VERTEX, ShaderFormat.SPIRV),
                new Shader("/shaders/spirv/sierpinski-carpet.frag.spv", ShaderType.FRAGMENT, ShaderFormat.SPIRV)
        )));
    }

    @Override
    public void loadConfiguration() {
        super.loadConfiguration();
        setDefaultView(defaultView.withPalette((CosinePaletteStrategy) configuration.getConfiguredPalette(SierpinskiCarpetFractal.class)));
    }
}
