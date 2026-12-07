package com.egorgoncharov.hyperfract.compatibility;

public final class HostEnvironment {
    private static final OperatingSystem OS = detectOs();
    private static final Architecture ARCH = Architecture.current();
    private static final int VERSION = detectOsVersion();

    public static OperatingSystem currentOs() {
        return OS;
    }

    public static Architecture currentArch() {
        return ARCH;
    }

    public static int currentOsVersion() {
        return VERSION;
    }

    public static String summary() {
        return OS + " / " + ARCH + " / v" + VERSION;
    }

    private static OperatingSystem detectOs() {
        String name = System.getProperty("os.name").toLowerCase();
        if (name.contains("win")) return OperatingSystem.WINDOWS;
        if (name.contains("mac") || name.contains("darwin")) return OperatingSystem.OSX;
        if (name.contains("nux")) return OperatingSystem.LINUX;
        if (name.contains("sunos") || name.contains("solaris")) return OperatingSystem.SOLARIS;
        if (name.contains("bsd")) return OperatingSystem.FREE_BSD;
        throw new UnsupportedOperationException("Unrecognized OS: " + name);
    }

    private static int detectOsVersion() {
        String raw = System.getProperty("os.version");
        String[] parts = raw.split("[^0-9]+");
        int major = parts.length > 0 && !parts[0].isEmpty() ? Integer.parseInt(parts[0]) : 0;
        int minor = parts.length > 1 && !parts[1].isEmpty() ? Integer.parseInt(parts[1]) : 0;
        return switch (HostEnvironment.OS) {
            case OSX, LINUX, FREE_BSD -> (major * 100) + minor;
            case SOLARIS -> (major == 5 ? minor * 100 : (major * 100) + minor);
            case WINDOWS -> parseWindowsBuild(major, minor);
        };
    }

    private static int parseWindowsBuild(int major, int minor) {
        if (major < 10) return (major * 10) + minor;
        String osName = System.getProperty("os.name", "").toLowerCase();
        return osName.contains("11") ? OsVersion.WIN_11 : OsVersion.WIN_10;
    }

}
