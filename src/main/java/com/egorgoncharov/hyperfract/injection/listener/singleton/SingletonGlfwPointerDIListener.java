package com.egorgoncharov.hyperfract.injection.listener.singleton;

import com.egorgoncharov.hyperfract.injection.annotation.GlfwWindowHandle;
import com.egorgoncharov.hyperfract.window.GlfwPointer;

public class SingletonGlfwPointerDIListener extends AbstractSingletonDIListener {
    public SingletonGlfwPointerDIListener() {
        super(GlfwPointer.class, GlfwWindowHandle.class);
    }
}
