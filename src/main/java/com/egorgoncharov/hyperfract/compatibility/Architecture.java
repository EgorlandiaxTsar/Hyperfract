package com.egorgoncharov.hyperfract.compatibility;

public enum Architecture {
    X86_64,  // Intel/AMD 64-bit
    ARM64,   // Apple Silicon (M1/M2/M3/M4), AWS Graviton, modern Android (also known as aarch64)

    // 32-bit (Legacy / Embedded)
    X86,     // Intel/AMD 32-bit (i386, i686)
    ARM32,   // Older Raspberry Pi, legacy mobile, embedded devices (armv7)

    // Specialized / Enterprise / Emerging
    RISCV64, // Emerging open-source architecture
    PPC64LE, // IBM Power (enterprise Linux servers)
    S390X;   // IBM Z mainframes

    public static Architecture current() {
        String arch = System.getProperty("os.arch").toLowerCase();
        return switch (arch) {
            case "x86_64", "amd64" -> X86_64;
            case "aarch64", "arm64" -> ARM64;
            case "x86", "i386", "i686" -> X86;
            case "arm", "armv7", "armv7l" -> ARM32;
            case "riscv64" -> RISCV64;
            case "ppc64le" -> PPC64LE;
            case "s390x" -> S390X;
            default -> throw new UnsupportedOperationException("Unknown architecture: " + arch);
        };
    }
}
