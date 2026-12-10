#version 450
layout(location = 0) out vec4 outColor;

layout(std140, binding = 0) uniform UBO2D {
    vec2 uResolution;
    float uTime;
    float _pad0;
    vec2 uRotation;
    vec2 uZoom;
    int uMaxIter;
    int uOrbitLen;
    vec4 uOrbit[1024];
    vec3 uPalA;
    float uPalGamma;
    vec3 uPalB;
    float uPalCycleSpeed;
    vec3 uPalC;
    vec3 uPalD;
    vec2 uJuliaC;
};

vec2 getZ(int idx) {
    vec4 pair = uOrbit[idx >> 1];
    return ((idx & 1) == 0) ? pair.xy : pair.zw;
}

vec2 cmul(vec2 a, vec2 b) {
    return vec2(a.x * b.x - a.y * b.y, a.x * b.y + a.y * b.x);
}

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
    float zoom = max(1e-10, uZoom.x + uZoom.y);
    vec2 dz = rotUv / zoom;
    int i = 0;
    float m2 = 0.0;
    bool escapedRef = (uOrbitLen <= 0);
    if (escapedRef) {
        dz = rotUv / zoom;
    }
    for (; i < uMaxIter; i++) {
        if (!escapedRef) {
            vec2 zRef = getZ(i);
            vec2 z = zRef + dz;
            m2 = dot(z, z);
            if (m2 > 256.0) break;
            if (dot(zRef, zRef) > 256.0 || i == uOrbitLen - 1) {
                dz = cmul(z, z) + uJuliaC;
                escapedRef = true;
            } else {
                dz = 2.0 * cmul(zRef, dz) + cmul(dz, dz);
            }
        } else {
            m2 = dot(dz, dz);
            if (m2 > 256.0) break;
            dz = cmul(dz, dz) + uJuliaC;
        }
    }
    if (i >= uMaxIter) {
        outColor = vec4(0.0, 0.0, 0.0, 1.0);
    } else {
        float smoothIter = float(i) - log2(log2(m2)) + 4.0;
        vec3 col = palette(smoothIter * 0.025 + uTime * uPalCycleSpeed);
        outColor = vec4(col, 1.0);
    }
}
