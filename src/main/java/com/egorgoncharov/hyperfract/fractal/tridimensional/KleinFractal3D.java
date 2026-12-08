package com.egorgoncharov.hyperfract.fractal.tridimensional;

import com.egorgoncharov.hyperfract.injection.annotation.EventsResolver;
import com.egorgoncharov.hyperfract.rendering.shader.Shader;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderFormat;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderList;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderType;
import com.egorgoncharov.hyperfract.rendering.state.tridimensional.KleinViewState3D;
import com.egorgoncharov.hyperfract.window.event.Klein3DEventsResolver;
import lombok.extern.slf4j.Slf4j;
import org.joml.Quaterniond;

import java.math.BigDecimal;
import java.util.List;

@EventsResolver(Klein3DEventsResolver.class)
@Slf4j
public class KleinFractal3D extends AbstractFractal3D<KleinViewState3D> {
    private static final BigDecimal MIN_FOLD = new BigDecimal("1.50");
    private static final BigDecimal MAX_FOLD = new BigDecimal("2.15");

    public KleinFractal3D() {
        super(
                new KleinViewState3D(
                        BigDecimal.ZERO,
                        BigDecimal.ZERO,
                        new BigDecimal("2.2"),
                        new Quaterniond(),
                        new BigDecimal("0.85"),
                        new BigDecimal("250.0"),
                        BigDecimal.ZERO,
                        new BigDecimal("1.94")
                ),
                new ShaderList(List.of(
                        new Shader("/shaders/spirv/fullscreen.vert.spv", ShaderType.VERTEX, ShaderFormat.SPIRV),
                        new Shader("/shaders/spirv/klein3d.frag.spv", ShaderType.FRAGMENT, ShaderFormat.SPIRV)
                ))
        );
    }

    public void changeFoldFactorBy(BigDecimal delta) {
        KleinViewState3D state = this.currentState.get();
        BigDecimal clamped = state.getFoldFactor().add(delta).max(MIN_FOLD).min(MAX_FOLD);
        log.trace("Changing Klein3D fold factor to: {}", clamped);
        pushEvent(state.withFoldFactor(clamped));
    }
}

