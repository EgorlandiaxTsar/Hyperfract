package com.egorgoncharov.hyperfract.injection.listener.singleton;

import com.egorgoncharov.hyperfract.config.Configuration;
import com.egorgoncharov.hyperfract.injection.annotation.InjectConfiguration;

public class SingletonConfigurationDIListener extends AbstractSingletonDIListener {
    public SingletonConfigurationDIListener() {
        super(Configuration.class, InjectConfiguration.class);
    }
}
