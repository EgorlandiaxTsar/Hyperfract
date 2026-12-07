package com.egorgoncharov.hyperfract.compatibility;

import com.egorgoncharov.hyperfract.exception.PlatformUnsupportedException;
import com.egorgoncharov.hyperfract.injection.annotation.PlatformSupport;

import java.util.Arrays;

public interface CompatibilityVerificationModule {
    default boolean isSupported() {
        PlatformSupport[] rules = getClass().getAnnotationsByType(PlatformSupport.class);
        if (rules.length == 0) return true;
        OperatingSystem currentOs = HostEnvironment.currentOs();
        Architecture currentArch = HostEnvironment.currentArch();
        int currentVersion = HostEnvironment.currentOsVersion();
        return Arrays.stream(rules).anyMatch(rule -> matchesRule(rule, currentOs, currentArch, currentVersion));
    }

    default void throwOnUnsupported() throws PlatformUnsupportedException {
        if (!isSupported()) throw new PlatformUnsupportedException("Current platform cannot run " + getClass().getCanonicalName());
    }

    default PlatformSupport getPlatformSupport() {
        return getClass().getAnnotation(PlatformSupport.class);
    }

    private boolean matchesRule(PlatformSupport rule, OperatingSystem os, Architecture arch, int version) {
        if (rule.os() != os) return false;
        Architecture[] allowedArches = rule.architectures();
        if (allowedArches.length > 0 && Arrays.stream(allowedArches).noneMatch(a -> a == arch)) return false;
        if (rule.minOsVersion() != OsVersion.ANY && version < rule.minOsVersion()) return false;
        //noinspection RedundantIfStatement
        if (rule.maxOsVersion() != OsVersion.LATEST && version > rule.maxOsVersion()) return false;
        return true;
    }
}
