package com.egorgoncharov.hyperfract.fractal.test;

import com.egorgoncharov.hyperfract.fractal.bidimensional.AbstractFractal2D;
import com.egorgoncharov.hyperfract.injection.annotation.EventsResolver;
import com.egorgoncharov.hyperfract.injection.annotation.RenderingRouter;
import com.egorgoncharov.hyperfract.rendering.AbstractRenderingRouter;
import com.egorgoncharov.hyperfract.rendering.state.ViewState2D;
import com.egorgoncharov.hyperfract.shader.Shader;
import com.egorgoncharov.hyperfract.shader.ShaderFormat;
import com.egorgoncharov.hyperfract.shader.ShaderList;
import com.egorgoncharov.hyperfract.shader.ShaderType;
import com.egorgoncharov.hyperfract.window.event.EventsResolver2D;
import lombok.extern.slf4j.Slf4j;
import org.joml.Vector2d;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@EventsResolver(EventsResolver2D.class)
public class Mock2Fractal extends AbstractFractal2D<ViewState2D> {
    private static final ShaderList shaders = new ShaderList(List.of(new Shader("resources/mock2-shader.test", ShaderType.VERTEX, ShaderFormat.OTHER)));

    @RenderingRouter
    private AbstractRenderingRouter renderingRouter;

    public Mock2Fractal() {
        super(new ViewState2D(new Vector2d(), BigDecimal.valueOf(0), BigDecimal.valueOf(0)));
    }

    @Override
    public void start() {
        log.info("Started fractal {}", getClass());
        acknowledge();
        pushEvent(currentState.get());
    }

    @Override
    public void resetView() {
        log.info("Shader {} reset view", getClass());
    }

    @Override
    public AbstractRenderingRouter renderingRouter() {
        return renderingRouter;
    }

    @Override
    public ShaderList shaders() {
        return shaders;
    }
}
