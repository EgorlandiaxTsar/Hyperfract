package com.egorgoncharov.hyperfract.fractal;

import com.egorgoncharov.hyperfract.rendering.router.AbstractRenderingRouter;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderList;
import com.egorgoncharov.hyperfract.rendering.state.ViewState;

public interface Fractal<T extends ViewState> {
    default void pushEvent(T event) {
        renderingRouter().routeState(event);
    }

    default void acknowledge() {
        renderingRouter().routeAcknowledge(shaders());
    }

    void start();

    void resetView();

    void stop();

    AbstractRenderingRouter renderingRouter();

    ShaderList shaders();
}
