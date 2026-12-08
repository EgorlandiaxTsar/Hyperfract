package com.egorgoncharov.hyperfract.rendering.router;

import com.egorgoncharov.hyperfract.exception.PlatformUnsupportedException;
import com.egorgoncharov.hyperfract.exception.RendererException;
import com.egorgoncharov.hyperfract.injection.annotation.Renderers;
import com.egorgoncharov.hyperfract.rendering.renderer.Renderer;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderList;
import com.egorgoncharov.hyperfract.rendering.state.ViewState;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public abstract class AbstractRenderingRouter {
    protected Renderer currentRenderer;
    @Renderers
    protected List<Renderer> renderers;

    public AbstractRenderingRouter() {
    }

    public void initialize() throws PlatformUnsupportedException {
        currentRenderer = routingStrategy();
        log.info("Selected current renderer: {}", currentRenderer.getClass());
    }

    public void routeAcknowledge(ShaderList shaders) {
        try {
            currentRenderer.acknowledge(shaders);
        } catch (RendererException e) {
            log.warn("Failed to acknowledge {} renderer", currentRenderer.getClass(), e);
        }
    }

    public void routeState(ViewState state) {
        try {
            currentRenderer.render(state);
        } catch (RendererException e) {
            log.warn("Failed to push new state to {} renderer", currentRenderer.getClass(), e);
        }
    }

    public void destroy() {
        if (currentRenderer == null) return;
        try {
            currentRenderer.destroy();
        } catch (RendererException e) {
            log.warn("Failed to destroy {} renderer", currentRenderer.getClass(), e);
        }
    }

    protected abstract Renderer routingStrategy() throws PlatformUnsupportedException;
}
