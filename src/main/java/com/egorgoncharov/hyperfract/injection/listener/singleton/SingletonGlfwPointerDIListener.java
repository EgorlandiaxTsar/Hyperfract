package com.egorgoncharov.hyperfract.injection.listener.singleton;

import com.egorgoncharov.hyperfract.injection.annotation.InjectGlfwPointer;
import com.egorgoncharov.hyperfract.window.GlfwPointer;

public class SingletonGlfwPointerDIListener extends AbstractSingletonDIListener {
    public SingletonGlfwPointerDIListener() {
        super(GlfwPointer.class, InjectGlfwPointer.class);
    }
}
