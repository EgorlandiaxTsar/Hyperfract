package com.egorgoncharov.hyperfract.fractal;

import com.egorgoncharov.hyperfract.injection.annotation.GlfwWindowHandle;
import com.egorgoncharov.hyperfract.rendering.state.ViewState;
import com.egorgoncharov.hyperfract.window.GlfwPointer;

import java.util.concurrent.atomic.AtomicReference;

public abstract class AbstractFractal<T extends ViewState> implements Fractal<T> {
    protected final AtomicReference<T> currentState = new AtomicReference<>();
    @GlfwWindowHandle
    protected GlfwPointer glfwPointer;

    public AbstractFractal(T initialState) {
        currentState.set(initialState);
    }

    @Override
    public void pushEvent(T event) {
        currentState.set(event);
        Fractal.super.pushEvent(event);
    }
}
