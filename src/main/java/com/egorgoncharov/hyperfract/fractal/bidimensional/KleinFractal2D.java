package com.egorgoncharov.hyperfract.fractal.bidimensional;

import com.egorgoncharov.hyperfract.injection.annotation.EventsResolver;
import com.egorgoncharov.hyperfract.rendering.shader.Shader;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderFormat;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderList;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderType;
import com.egorgoncharov.hyperfract.rendering.state.bidimensional.KleinViewState2D;
import com.egorgoncharov.hyperfract.window.event.Klein2DEventsResolver;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;

@EventsResolver(Klein2DEventsResolver.class)
@Slf4j
public class KleinFractal2D extends AbstractFractal2D<KleinViewState2D> {
    public KleinFractal2D() {
        super(
                new KleinViewState2D(
                        BigDecimal.ZERO,
                        new BigDecimal("0.95"),
                        BigDecimal.ZERO,
                        new BigDecimal("0.1"),
                        new BigDecimal("1.8462756"),
                        new BigDecimal("0.0962758")
                ),
                new ShaderList(List.of(
                        new Shader("/shaders/spirv/fullscreen.vert.spv", ShaderType.VERTEX, ShaderFormat.SPIRV),
                        new Shader("/shaders/spirv/klein2d.frag.spv", ShaderType.FRAGMENT, ShaderFormat.SPIRV)
                )));
    }

    public void morphConstantBy(double dx, double dy) {
        KleinViewState2D state = this.currentState.get();
        BigDecimal newRe = state.getRe().subtract(BigDecimal.valueOf(dy));
        BigDecimal newIm = state.getIm().add(BigDecimal.valueOf(dx));
        log.trace("Morphing Klein2D constant to: cx={}, cy={}", newIm, newRe);
        pushEvent(state.withKleinParam(newRe, newIm));
    }
}
