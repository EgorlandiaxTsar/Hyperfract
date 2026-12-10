package com.egorgoncharov.hyperfract.fractal.bidimensional;

import com.egorgoncharov.hyperfract.config.Configuration;
import com.egorgoncharov.hyperfract.injection.annotation.EventsResolver;
import com.egorgoncharov.hyperfract.rendering.palette.CosinePaletteStrategy;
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
    protected static String DEFAULT_RE_KEY = "re";
    protected static String DEFAULT_IM_KEY = "im";

    protected BigDecimal defaultRe;
    protected BigDecimal defaultIm;

    public KleinFractal2D() {
        super(KleinFractal2D.class, new KleinViewState2D(), new ShaderList(List.of(
                new Shader("/shaders/spirv/fullscreen.vert.spv", ShaderType.VERTEX, ShaderFormat.SPIRV),
                new Shader("/shaders/spirv/klein2d.frag.spv", ShaderType.FRAGMENT, ShaderFormat.SPIRV)
        )));
    }

    @Override
    public void loadConfiguration() {
        super.loadConfiguration();
        defaultRe = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_RE_KEY,
                BigDecimal::new,
                Configuration.reportMalformedConfigurationKey(DEFAULT_RE_KEY, new BigDecimal("1.8462756"))
        );
        defaultIm = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_IM_KEY,
                BigDecimal::new,
                Configuration.reportMalformedConfigurationKey(DEFAULT_IM_KEY, new BigDecimal("0.0962758"))
        );
        setDefaultView(defaultView
                .withKleinParam(defaultRe, defaultIm)
                .withPalette((CosinePaletteStrategy) configuration.getConfiguredPalette(KleinFractal2D.class)));
    }

    public void morphConstantBy(double dx, double dy) {
        KleinViewState2D state = this.currentState.get();
        BigDecimal newRe = state.getRe().subtract(BigDecimal.valueOf(dy));
        BigDecimal newIm = state.getIm().add(BigDecimal.valueOf(dx));
        log.trace("Morphing Klein2D constant to: cx={}, cy={}", newIm, newRe);
        pushEvent(state.withKleinParam(newRe, newIm));
    }
}
