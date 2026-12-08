package com.egorgoncharov.hyperfract.rendering.shader;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

public class ShaderList extends CopyOnWriteArrayList<Shader> {
    public ShaderList(List<Shader> shaders) {
        super();
        addAll(shaders);
    }

    public ShaderList shaderGroup(ShaderType type, ShaderFormat format) {
        return new ShaderList(stream()
                .filter(shader -> (type == null || shader.type().equals(type)) && (format == null || shader.format().equals(format)))
                .collect(Collectors.toList()));
    }

    public ShaderList shaderGroup(ShaderType type) {
        return shaderGroup(type, null);
    }

    public ShaderList shaderGroup(ShaderFormat format) {
        return shaderGroup(null, format);
    }
}
