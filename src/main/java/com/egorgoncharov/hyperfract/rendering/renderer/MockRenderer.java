package com.egorgoncharov.hyperfract.rendering.renderer;

import com.egorgoncharov.hyperfract.compatibility.Architecture;
import com.egorgoncharov.hyperfract.compatibility.OperatingSystem;
import com.egorgoncharov.hyperfract.injection.annotation.PlatformSupport;
import com.egorgoncharov.hyperfract.injection.annotation.Renderer;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderList;
import com.egorgoncharov.hyperfract.rendering.state.ViewState;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Renderer
@PlatformSupport(
        architectures = {Architecture.X86_64, Architecture.ARM64, Architecture.X86, Architecture.ARM32, Architecture.RISCV64, Architecture.PPC64LE, Architecture.S390X},
        os = OperatingSystem.WINDOWS
)
@PlatformSupport(
        architectures = {Architecture.X86_64, Architecture.ARM64, Architecture.X86, Architecture.ARM32, Architecture.RISCV64, Architecture.PPC64LE, Architecture.S390X},
        os = OperatingSystem.OSX
)
@PlatformSupport(
        architectures = {Architecture.X86_64, Architecture.ARM64, Architecture.X86, Architecture.ARM32, Architecture.RISCV64, Architecture.PPC64LE, Architecture.S390X},
        os = OperatingSystem.LINUX
)
@PlatformSupport(
        architectures = {Architecture.X86_64, Architecture.ARM64, Architecture.X86, Architecture.ARM32, Architecture.RISCV64, Architecture.PPC64LE, Architecture.S390X},
        os = OperatingSystem.FREE_BSD
)
@PlatformSupport(
        architectures = {Architecture.X86_64, Architecture.ARM64, Architecture.X86, Architecture.ARM32, Architecture.RISCV64, Architecture.PPC64LE, Architecture.S390X},
        os = OperatingSystem.SOLARIS
)
public class MockRenderer implements com.egorgoncharov.hyperfract.rendering.renderer.Renderer {
    @Override
    public void init() {
        log.info("{} initialized", getClass());
    }

    @Override
    public void acknowledge(ShaderList shaders) {
        log.info("{} acknowledged {} shader(s): {}", getClass(), shaders.size(), shaders);
    }

    @Override
    public void render(ViewState state) {
        log.debug("{} received ViewState update: {}", getClass(), state);
    }

    @Override
    public void destroy() {
        log.info("{} destroyed", getClass());
    }
}
