package com.egorgoncharov.hyperfract.fractal.tridimensional;

import com.egorgoncharov.hyperfract.config.Configuration;
import com.egorgoncharov.hyperfract.injection.annotation.EventsResolver;
import com.egorgoncharov.hyperfract.rendering.palette.CosinePaletteStrategy;
import com.egorgoncharov.hyperfract.rendering.shader.Shader;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderFormat;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderList;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderType;
import com.egorgoncharov.hyperfract.rendering.state.tridimensional.QuaternionJuliaViewState;
import com.egorgoncharov.hyperfract.window.event.QuaternionJuliaEventsResolver;
import org.joml.Vector4d;
import org.joml.Vector4dc;

import java.math.BigDecimal;
import java.util.List;

@EventsResolver(QuaternionJuliaEventsResolver.class)
public class QuaternionJuliaFractal extends AbstractFractal3D<QuaternionJuliaViewState> {
    protected static final String DEFAULT_CX_KEY = "cx";
    protected static final String DEFAULT_CY_KEY = "cy";
    protected static final String DEFAULT_CZ_KEY = "cz";
    protected static final String DEFAULT_CW_KEY = "cw";
    protected static final String DEFAULT_SLICE_W_KEY = "slice-w";

    public QuaternionJuliaFractal() {
        super(QuaternionJuliaFractal.class, new QuaternionJuliaViewState(), new ShaderList(List.of(
                new Shader("/shaders/spirv/fullscreen.vert.spv", ShaderType.VERTEX, ShaderFormat.SPIRV),
                new Shader("/shaders/spirv/quaternion-julia.frag.spv", ShaderType.FRAGMENT, ShaderFormat.SPIRV)
        )));
    }

    @Override
    public void loadConfiguration() {
        super.loadConfiguration();
        double cx = configuration.getFractalConfigurationAttribute(
                fractalClass, DEFAULT_CX_KEY,
                Double::parseDouble,
                Configuration.reportMalformedConfigurationKey(DEFAULT_CX_KEY, -0.2)
        );
        double cy = configuration.getFractalConfigurationAttribute(
                fractalClass, DEFAULT_CY_KEY,
                Double::parseDouble,
                Configuration.reportMalformedConfigurationKey(DEFAULT_CY_KEY, 0.6)
        );
        double cz = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_CZ_KEY,
                Double::parseDouble,
                Configuration.reportMalformedConfigurationKey(DEFAULT_CZ_KEY, 0.2)
        );
        double cw = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_CW_KEY,
                Double::parseDouble,
                Configuration.reportMalformedConfigurationKey(DEFAULT_CW_KEY, 0.2)
        );
        BigDecimal sliceW = configuration.getFractalConfigurationAttribute(
                fractalClass,
                DEFAULT_SLICE_W_KEY,
                BigDecimal::new,
                Configuration.reportMalformedConfigurationKey(DEFAULT_SLICE_W_KEY, BigDecimal.ZERO)
        );
        setDefaultView(defaultView
                .withJuliaC(new Vector4d(cx, cy, cz, cw))
                .withSliceW(sliceW)
                .withPalette((CosinePaletteStrategy) configuration.getConfiguredPalette(QuaternionJuliaFractal.class)));
    }

    public void morphPrimaryBy(double dCx, double dCy) {
        QuaternionJuliaViewState state = this.currentState.get();
        Vector4dc c = state.getJuliaC();
        pushEvent(state.withJuliaC(new Vector4d(c.x() + dCx, c.y() - dCy, c.z(), c.w())));
    }

    public void morphSecondaryBy(double dCz, double dCw) {
        QuaternionJuliaViewState state = this.currentState.get();
        Vector4dc c = state.getJuliaC();
        pushEvent(state.withJuliaC(new Vector4d(c.x(), c.y(), c.z() + dCz, c.w() - dCw)));
    }

    public void shiftSliceWBy(BigDecimal delta) {
        QuaternionJuliaViewState state = this.currentState.get();
        BigDecimal clamped = state.getSliceW().add(delta).max(new BigDecimal("-1.5")).min(new BigDecimal("1.5"));
        pushEvent(state.withSliceW(clamped));
    }
}

