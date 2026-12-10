package com.egorgoncharov.hyperfract.fractal.tridimensional;

import com.egorgoncharov.hyperfract.config.Configuration;
import com.egorgoncharov.hyperfract.injection.annotation.EventsResolver;
import com.egorgoncharov.hyperfract.rendering.palette.CosinePaletteStrategy;
import com.egorgoncharov.hyperfract.rendering.shader.Shader;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderFormat;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderList;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderType;
import com.egorgoncharov.hyperfract.rendering.state.tridimensional.KleinViewState3D;
import com.egorgoncharov.hyperfract.window.event.Klein3DEventsResolver;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;

@EventsResolver(Klein3DEventsResolver.class)
@Slf4j
public class KleinFractal3D extends AbstractFractal3D<KleinViewState3D> {
    private static final BigDecimal MIN_FOLD = new BigDecimal("1.50");
    private static final BigDecimal MAX_FOLD = new BigDecimal("2.15");

    protected static final String DEFAULT_FOLD_FACTOR_KEY = "fold-factor";

    protected BigDecimal foldFactor;

    public KleinFractal3D() {
        super(KleinFractal3D.class, new KleinViewState3D(), new ShaderList(List.of(
                new Shader("/shaders/spirv/fullscreen.vert.spv", ShaderType.VERTEX, ShaderFormat.SPIRV),
                new Shader("/shaders/spirv/klein3d.frag.spv", ShaderType.FRAGMENT, ShaderFormat.SPIRV)
        )));
    }

    @Override
    public void loadConfiguration() {
        super.loadConfiguration();
        foldFactor = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_FOLD_FACTOR_KEY,
                BigDecimal::new,
                Configuration.reportMalformedConfigurationKey(DEFAULT_FOLD_FACTOR_KEY, new BigDecimal("1.95"))
        );
        setDefaultView(defaultView
                .withFoldFactor(foldFactor)
                .withPalette((CosinePaletteStrategy) configuration.getConfiguredPalette(KleinFractal3D.class)));
    }


    public void changeFoldFactorBy(BigDecimal delta) {
        KleinViewState3D state = this.currentState.get();
        BigDecimal clamped = state.getFoldFactor().add(delta).max(MIN_FOLD).min(MAX_FOLD);
        log.trace("Changing Klein3D fold factor to: {}", clamped);
        pushEvent(state.withFoldFactor(clamped));
    }
}

