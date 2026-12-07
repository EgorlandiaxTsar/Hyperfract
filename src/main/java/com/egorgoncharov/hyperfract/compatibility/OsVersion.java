package com.egorgoncharov.hyperfract.compatibility;

public final class OsVersion {
    public static final int LATEST = 0; // no upper bound / latest
    public static final int ANY = -1;   // no lower bound

    // Windows (NT major*10 + minor for legacy; OS build number for Win 10/11)
    public static final int WIN_XP = 51;           // NT 5.1 (2001)
    public static final int WIN_VISTA = 60;        // NT 6.0 (2007)
    public static final int WIN_7 = 61;            // NT 6.1 (2009)
    public static final int WIN_8 = 62;            // NT 6.2 (2012)
    public static final int WIN_8_1 = 63;          // NT 6.3 (2013)
    public static final int WIN_10 = 100;          // Generic Win 10 baseline
    public static final int WIN_10_1507 = 10240;   // Initial release (TH1)
    public static final int WIN_10_1607 = 14393;   // Anniversary Update / Server 2016
    public static final int WIN_10_1809 = 17763;   // October 2018 Update / Server 2019 (DXR 1.0)
    public static final int WIN_10_1903 = 18362;   // May 2019 Update
    public static final int WIN_10_2004 = 19041;   // May 2020 Update (DX12 Ultimate / WDDM 2.7)
    public static final int WIN_10_21H2 = 19044;   // November 2021 Update / LTSC 2021
    public static final int WIN_10_22H2 = 19045;   // Final Windows 10 feature update
    public static final int WIN_11 = 22000;        // 21H2 initial release (2021)
    public static final int WIN_11_22H2 = 22621;   // 2022 Update
    public static final int WIN_11_23H2 = 22631;   // 2023 Update
    public static final int WIN_11_24H2 = 26100;   // 2024 Update / Server 2025 / LTSC 2024
    public static final int WIN_11_25H2 = 26200;   // 2025 Update
    public static final int WIN_11_26H2 = 26300;   // 2026 Update (note: 26H1 ARM-only is 28000)

    // macOS / OS X (Major.minor * 100: 10.15 = 1015, 11.0 = 1100, 26.0 = 2600, etc.)
    public static final int MACOS_CHEETAH = 1000;       // 10.0
    public static final int MACOS_PUMA = 1001;          // 10.1
    public static final int MACOS_JAGUAR = 1002;        // 10.2
    public static final int MACOS_PANTHER = 1003;       // 10.3
    public static final int MACOS_TIGER = 1004;         // 10.4 (First Intel support)
    public static final int MACOS_LEOPARD = 1005;       // 10.5
    public static final int MACOS_SNOW_LEOPARD = 1006;  // 10.6 (Intel-only begins)
    public static final int MACOS_LION = 1007;          // 10.7
    public static final int MACOS_MOUNTAIN_LION = 1008; // 10.8
    public static final int MACOS_MAVERICKS = 1009;     // 10.9
    public static final int MACOS_YOSEMITE = 1010;      // 10.10
    public static final int MACOS_EL_CAPITAN = 1011;    // 10.11 (Metal introduced)
    public static final int MACOS_SIERRA = 1012;        // 10.12
    public static final int MACOS_HIGH_SIERRA = 1013;   // 10.13 (Metal 2, APFS)
    public static final int MACOS_MOJAVE = 1014;        // 10.14 (Last 32-bit app support)
    public static final int MACOS_CATALINA = 1015;      // 10.15 (64-bit only, last Intel-only)
    public static final int MACOS_BIG_SUR = 1100;       // 11.0 (Apple Silicon & Metal 2.3+)
    public static final int MACOS_MONTEREY = 1200;      // 12.0 (Metal 2.4)
    public static final int MACOS_VENTURA = 1300;       // 13.0 (Metal 3: Mesh shaders, raytracing)
    public static final int MACOS_SONOMA = 1400;        // 14.0
    public static final int MACOS_SEQUOIA = 1500;       // 15.0
    public static final int MACOS_TAHOE = 2600;         // 26.0 (Metal 4, last Intel support)
    public static final int MACOS_GOLDEN_GATE = 2700;   // 27.0 (Apple Silicon only)

    // Linux (Kernel major.minor * 100, e.g., 5.15 = 515, 6.1 = 601, 7.0 = 700)
    public static final int LINUX_3_10 = 310;  // Legacy RHEL 7 / CentOS 7 baseline
    public static final int LINUX_4_4 = 404;   // Legacy LTS (Ubuntu 16.04)
    public static final int LINUX_4_9 = 409;   // Legacy LTS (Debian 9)
    public static final int LINUX_4_14 = 414;  // Legacy LTS
    public static final int LINUX_4_19 = 419;  // Legacy LTS (Debian 10)
    public static final int LINUX_5_4 = 504;   // Older LTS (Ubuntu 20.04)
    public static final int LINUX_5_10 = 510;  // LTS (Debian 11)
    public static final int LINUX_5_15 = 515;  // LTS / Modern Vulkan & Mesa baseline (Ubuntu 22.04)
    public static final int LINUX_6_1 = 601;   // LTS (Debian 12)
    public static final int LINUX_6_6 = 606;   // LTS (Ubuntu 24.04)
    public static final int LINUX_6_12 = 612;  // LTS (Debian 13, sched_ext, PREEMPT_RT)
    public static final int LINUX_6_18 = 618;  // LTS (2025)
    public static final int LINUX_7_0 = 700;   // Mainline 7.x baseline (2026)
    public static final int LINUX_7_3 = 703;   // Latest stable mainline (Oct 2026)

    // BSD (FreeBSD major.minor * 100)
    public static final int FREEBSD_10 = 1000;
    public static final int FREEBSD_11 = 1100;
    public static final int FREEBSD_12 = 1200;
    public static final int FREEBSD_13 = 1300; // Last release with 32-bit MIPS support
    public static final int FREEBSD_13_5 = 1305; // Final 13.x point release
    public static final int FREEBSD_14 = 1400; // Legacy supported branch
    public static final int FREEBSD_14_5 = 1405; // 14.5-RELEASE (Sep 2026)
    public static final int FREEBSD_15 = 1500; // Current major branch (64-bit & armv7 only)
    public static final int FREEBSD_15_1 = 1501; // 15.1-RELEASE (Jun 2026)

    // Solaris (Major.minor * 100)
    public static final int SOLARIS_8 = 800;     // SunOS 5.8
    public static final int SOLARIS_9 = 900;     // SunOS 5.9
    public static final int SOLARIS_10 = 1000;   // SunOS 5.10 (ZFS & DTrace introduced)
    public static final int SOLARIS_11 = 1100;   // SunOS 5.11 (IPS packaging)
    public static final int SOLARIS_11_1 = 1110;
    public static final int SOLARIS_11_2 = 1120;
    public static final int SOLARIS_11_3 = 1130;
    public static final int SOLARIS_11_4 = 1140; // Current continuous delivery release

    // Prevent instantiation
    private OsVersion() {
    }
}
