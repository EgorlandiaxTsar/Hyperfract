package com.egorgoncharov.hyperfract.injection.annotation;

import com.egorgoncharov.hyperfract.window.event.AbstractEventsResolver;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface EventsResolver {
    @SuppressWarnings("rawtypes")
    Class<? extends AbstractEventsResolver> value();
}
