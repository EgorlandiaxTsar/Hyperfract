package com.egorgoncharov.hyperfract.fractal.test;

import com.egorgoncharov.hyperfract.fractal.tridimensional.AbstractFractal3D;
import com.egorgoncharov.hyperfract.injection.annotation.EventsResolver;
import com.egorgoncharov.hyperfract.injection.annotation.RenderingRouter;
import com.egorgoncharov.hyperfract.rendering.AbstractRenderingRouter;
import com.egorgoncharov.hyperfract.rendering.state.ViewState3D;
import com.egorgoncharov.hyperfract.shader.Shader;
import com.egorgoncharov.hyperfract.shader.ShaderFormat;
import com.egorgoncharov.hyperfract.shader.ShaderList;
import com.egorgoncharov.hyperfract.shader.ShaderType;
import com.egorgoncharov.hyperfract.window.event.EventsResolver3D;
import lombok.extern.slf4j.Slf4j;
import org.joml.Quaterniond;
import org.joml.Vector3d;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@EventsResolver(EventsResolver3D.class)
public class Mock3Fractal extends AbstractFractal3D<ViewState3D> {
    private static final ShaderList shaders = new ShaderList(List.of(new Shader("resources/mock1-shader.test", ShaderType.VERTEX, ShaderFormat.OTHER)));

    @RenderingRouter
    private AbstractRenderingRouter renderingRouter;

    public Mock3Fractal() {
        super(new ViewState3D(new Vector3d(), new Quaterniond(), BigDecimal.valueOf(0), BigDecimal.valueOf(0), BigDecimal.valueOf(0)));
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
