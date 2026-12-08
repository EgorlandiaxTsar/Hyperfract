package com.egorgoncharov.hyperfract.rendering.renderer;

import com.egorgoncharov.hyperfract.compatibility.CompatibilityVerificationModule;
import com.egorgoncharov.hyperfract.exception.RendererException;
import com.egorgoncharov.hyperfract.rendering.shader.ShaderList;
import com.egorgoncharov.hyperfract.rendering.state.ViewState;

public interface Renderer extends CompatibilityVerificationModule {
    void init() throws RendererException;

    void acknowledge(ShaderList shaders) throws RendererException;

    void render(ViewState state) throws RendererException;

    void destroy() throws RendererException;
}
