#version 450
layout(location = 0) out vec4 outColor;

layout(std140, binding = 0) uniform UBO2D {
    vec2 uResolution;
    float uTime;
    float _pad0;
    vec2 uLocalCenter;
    vec2 uRotation;
    float uLocalZoom;
    int uZoomLevel;
    vec3 uPalA;
    float uPalGamma;
    vec3 uPalB;
    float uPalCycleSpeed;
    vec3 uPalC;
    vec3 uPalD;
};

vec3 palette(float t) {
    vec3 col = uPalA + uPalB * cos(6.28318 * (uPalC * t + uPalD));
    return pow(max(col, vec3(0.0)), vec3(uPalGamma));
}

void main() {
    vec2 uv = (gl_FragCoord.xy - 0.5 * uResolution) / uResolution.y;
    uv.y = -uv.y;
    float angle = uRotation.x + uRotation.y;
    float c = cos(angle), s = sin(angle);
    vec2 rotUv = mat2(c, -s, s, c) * uv;
    vec2 p = fract(uLocalCenter + rotUv / max(0.001, uLocalZoom) + 0.5);
    int maxLevels = clamp(int(ceil(log(uLocalZoom * uResolution.y) / log(3.0))) + 2, 8, 24);
    int holeDepth = -1;
    for (int i = 0; i < maxLevels; i++) {
        p *= 3.0;
        ivec2 cell = ivec2(floor(p));
        if (cell.x == 1 && cell.y == 1) {
            holeDepth = i;
            break;
        }
        p = fract(p);
    }
    if (holeDepth >= 0) {
        float totalDepth = float(holeDepth + uZoomLevel);
        vec3 col = palette(totalDepth * 0.14 + uTime * uPalCycleSpeed);
        outColor = vec4(col, 1.0);
    } else {
        outColor = vec4(0.06, 0.08, 0.14, 1.0);
    }
}
