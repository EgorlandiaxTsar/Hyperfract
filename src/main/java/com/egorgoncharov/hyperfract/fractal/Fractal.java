package com.egorgoncharov.hyperfract.fractal;

import com.egorgoncharov.hyperfract.rendering.AbstractRenderingRouter;
import com.egorgoncharov.hyperfract.rendering.state.ViewState;
import com.egorgoncharov.hyperfract.shader.ShaderList;

public interface Fractal<T extends ViewState> {
    default void pushEvent(T event) {
        renderingRouter().routeState(event);
    }

    default void acknowledge() {
        renderingRouter().routeAcknowledge(shaders());
    }

    void start();

    void resetView();

    AbstractRenderingRouter renderingRouter();

    ShaderList shaders();
}
