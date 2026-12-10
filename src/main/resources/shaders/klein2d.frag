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
    vec2 uKleinParam;
    vec3 uPalA;
    float uPalGamma;
    vec3 uPalB;
    float uPalCycleSpeed;
    vec3 uPalC;
    vec3 uPalD;
};

vec2 df_add(vec2 a, vec2 b) {
    float s = a.x + b.x;
    float v = s - a.x;
    float e = (a.x - (s - v)) + (b.x - v);
    e += a.y + b.y;
    float z = s + e;
    return vec2(z, e - (z - s));
}

vec3 palette(float t) {
    vec3 col = uPalA + uPalB * cos(6.28318 * (uPalC * t + uPalD));
    return pow(max(col, vec3(0.0)), vec3(uPalGamma));
}

float kleinLine(vec2 z, vec2 param) {
    float a = param.x;
    float b = param.y;
    float f = sign(b) * 1.0;
    float s = sin(3.14159265 * 0.5 * z.x);
    return 0.5 * a + 0.12 * b * s;
}

void main() {
    vec2 uv = (gl_FragCoord.xy - 0.5 * uResolution) / uResolution.y;
    uv.y = -uv.y;
    float angle = uRotation.x + uRotation.y;
    float c = cos(angle), s = sin(angle);
    vec2 rotUv = mat2(c, -s, s, c) * uv;
    float zoom = max(1e-10, uZoom.x + uZoom.y);
    vec2 offset = rotUv / zoom;
    vec2 z = vec2(
            df_add(uCenterX, vec2(offset.x, 0.0)).x,
            df_add(uCenterY, vec2(offset.y, 0.0)).x
    );
    float r2 = max(1e-8, dot(z, z));
    z = vec2(atan(z.y, z.x) / 3.14159265, 0.5 * log(r2) + 0.5 * uKleinParam.x);
    float a = uKleinParam.x;
    float b = uKleinParam.y;
    float scaleFactor = 1.0;
    float minTrap = 1e10;
    int maxIter = clamp(int(120.0 + 35.0 * log(max(1.0, zoom))), 120, 800);
    int i = 0;
    for (; i < maxIter; i++) {
        z.x += b * z.y / a;
        z.x = mod(z.x + 1.0, 2.0) - 1.0;
        z.x -= b * z.y / a;
        minTrap = min(minTrap, abs(z.y - 0.5 * a));
        if (z.y > a || z.y < 0.0) {
            break;
        }
        float mid = 0.5 * a + 0.08 * b * sin(3.14159265 * z.x);
        if (z.y < mid) {
            z.y = -z.y;
            z.x = -z.x;
        }
        vec2 shifted = vec2(z.x, z.y - a);
        float r2 = dot(shifted, shifted);
        if (r2 < 1e-12) break;
        z = vec2(-shifted.x, shifted.y) / r2;
        z.y += a;
        scaleFactor /= r2;
    }
    if (i >= maxIter) {
        float glow = exp(-minTrap * 8.0);
        vec3 col = palette(0.35 + glow * 0.4 + uTime * uPalCycleSpeed) * (0.4 + 0.9 * glow);
        outColor = vec4(col, 1.0);
    } else {
        float t = float(i) * 0.045 + log2(max(1e-4, minTrap)) * 0.05 + uTime * uPalCycleSpeed;
        vec3 col = palette(t) * smoothstep(0.0, 4.0, float(i));
        outColor = vec4(col, 1.0);
    }
}
