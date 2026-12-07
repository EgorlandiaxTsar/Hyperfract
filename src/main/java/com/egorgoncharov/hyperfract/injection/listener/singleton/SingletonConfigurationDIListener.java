package com.egorgoncharov.hyperfract.injection.listener.singleton;

import com.egorgoncharov.hyperfract.config.Configuration;

public class SingletonConfigurationDIListener extends AbstractSingletonDIListener {
    public SingletonConfigurationDIListener() {
        super(Configuration.class, com.egorgoncharov.hyperfract.injection.annotation.Configuration.class);
    }
}
