#version 450
layout(location = 0) out vec4 outColor;

layout(std140, binding = 0) uniform UBO2D {
    vec2 uResolution;
    float uTime;
    float _pad0;
    vec2 uCenterX;
    vec2 uCenterY;
    vec2 uRotation;
    vec2 uZoom;
};

void main() {
    vec2 uv = (gl_FragCoord.xy - 0.5 * uResolution) / uResolution.y;
    uv.y = -uv.y;
    float angle = uRotation.x + uRotation.y;
    float c = cos(angle), s = sin(angle);
    vec2 rotUv = mat2(c, -s, s, c) * uv;
    float zoom = max(0.0001, uZoom.x + uZoom.y);
    vec2 center = vec2(uCenterX.x + uCenterX.y, uCenterY.x + uCenterY.y);
    vec2 worldPos = center + rotUv / zoom;
    bool insideSquare = abs(worldPos.x) < 0.25 && abs(worldPos.y) < 0.25;
    outColor = insideSquare ? vec4(0.95, 0.15, 0.15, 1.0) : vec4(0.12, 0.72, 0.22, 1.0);
}