package com.egorgoncharov.hyperfract.injection.annotation;

import com.egorgoncharov.hyperfract.compatibility.Architecture;
import com.egorgoncharov.hyperfract.compatibility.OperatingSystem;
import com.egorgoncharov.hyperfract.compatibility.OsVersion;

import java.lang.annotation.*;

@Repeatable(MultiplePlatformSupport.class)
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface PlatformSupport {
    Architecture[] architectures() default {Architecture.X86_64, Architecture.X86, Architecture.ARM64};

    OperatingSystem os();

    int minOsVersion() default OsVersion.ANY;

    int maxOsVersion() default OsVersion.LATEST;
}
