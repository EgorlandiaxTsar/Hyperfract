package com.egorgoncharov.hyperfract.fractal;

import com.egorgoncharov.hyperfract.rendering.state.ViewState;

public interface Fractal<T extends ViewState> {
    void pushEvent(T event);

    void acknowledge();

    void start();

    void resetView();

    void stop();
}
