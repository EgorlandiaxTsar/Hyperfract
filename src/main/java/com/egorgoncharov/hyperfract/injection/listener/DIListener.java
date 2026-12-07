package com.egorgoncharov.hyperfract.injection.listener;

import com.egorgoncharov.hyperfract.exception.DIException;
import com.egorgoncharov.hyperfract.injection.AbstractDIManager;

public interface DIListener {
    default void onDiscover(Class<?> klass, AbstractDIManager container) throws DIException {
    }

    default void onWire(Object instance, AbstractDIManager container) throws DIException {
    }
}
