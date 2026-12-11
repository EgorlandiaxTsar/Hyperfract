#version 450
layout(location = 0) out vec4 outColor;
layout(std140, binding = 0) uniform UBO3D {
    vec2 uResolution;
    float uTime;
    float _pad0;
    vec2 uPosX;
    vec2 uPosY;
    vec2 uPosZ;
    vec4 uOrientation;
    vec2 uFov;
    vec2 uMaxRayDistance;
    vec2 uStep;
    vec2 uFoldFactor;
    vec3 uPalA;
    float uPalGamma;
    vec3 uPalB;
    float uPalCycleSpeed;
    vec3 uPalC;
    vec3 uPalD;
};
const vec3 SPACE_REPETITION = vec3(12.0, 5.15, 6.0);
const vec3 INV_SPACE_REPETITION = 1.0 / vec3(12.0, 5.15, 6.0);
const vec3 WORLD_REPETITION = vec3(5.15, 6.0, 12.0);
const vec3 INV_WORLD_REPETITION = 1.0 / vec3(5.15, 6.0, 12.0);
const vec4 PARAM_MIN = vec4(-0.8323, -0.694, -0.1045, 0.8067);
const vec4 PARAM_MAX = vec4(0.85, 2.0, 0.9, 0.93);
const mat3 SCENE_ROT = mat3(
        0.0, 0.0, 1.0,
        1.0, 0.0, 0.0,
        0.0, 1.0, 0.0
);

vec2 df_add(vec2 a, vec2 b) {
    precise float s = a.x + b.x;
    precise float v = s - a.x;
    precise float e = (a.x - (s - v)) + (b.x - v);
    e += a.y + b.y;
    precise float z = s + e;
    return vec2(z, e - (z - s));
}

vec2 df_sub(vec2 a, vec2 b) {
    return df_add(a, -b);
}

vec2 df_mul(vec2 a, vec2 b) {
    const float SPLIT = 4097.0;
    precise float ca = a.x * SPLIT;
    precise float a_hi = ca - (ca - a.x);
    precise float a_lo = a.x - a_hi;
    precise float cb = b.x * SPLIT;
    precise float b_hi = cb - (cb - b.x);
    precise float b_lo = b.x - b_hi;
    precise float p = a.x * b.x;
    precise float e = ((a_hi * b_hi - p) + a_hi * b_lo + a_lo * b_hi) + a_lo * b_lo;
    e += a.x * b.y + a.y * b.x;
    precise float z = p + e;
    return vec2(z, e - (z - p));
}

vec2 df_wrapAxis(vec2 coord, float period, float invPeriod) {
    float approx = coord.x + coord.y;
    float cellIndex = floor((approx + 0.5 * period) * invPeriod);
    return df_sub(coord, df_mul(vec2(cellIndex, 0.0), vec2(period, 0.0)));
}

vec3 rotateByQuat(vec3 v, vec4 q) {
    return v + 2.0 * cross(q.xyz, cross(q.xyz, v) + q.w * v);
}

vec3 palette(float t) {
    vec3 col = uPalA + uPalB * cos(6.28318 * (uPalC * t + uPalD));
    return pow(max(col, vec3(0.0)), vec3(uPalGamma));
}

vec3 repeatRelative(vec3 rotCamCellPos, vec3 rotPRel) {
    vec3 p = rotCamCellPos + rotPRel;
    return p - SPACE_REPETITION * floor((p + 0.5 * SPACE_REPETITION) * INV_SPACE_REPETITION);
}

float deKleinSigned(vec3 rotCamCellPos, vec3 rotPRel, int foldingIters, float foldFactor, out float orbitTrap) {
    vec3 p = repeatRelative(rotCamCellPos, rotPRel);
    float scale = 1.0;
    float orb = 1e4;
    vec3 q = p;
    for (int i = 0; i < foldingIters; i++) {
        p = foldFactor * clamp(p, PARAM_MIN.xyz, PARAM_MAX.xyz) - p;
        q = 2.0 * fract(0.5 * q + 0.5) - 1.0;
        float rp2 = dot(p, p);
        float rq2 = dot(q, q);
        float k1 = max(PARAM_MIN.w / max(rp2, 1e-8), 1.0);
        float k2 = max(PARAM_MIN.w / max(rq2, 1e-8), 1.0);
        p *= k1;
        q *= k2;
        scale *= k1;
        orb = min(orb, rq2);
    }
    orbitTrap = orb;
    float lxy = length(p.xy);
    float invLenP = inversesqrt(max(dot(p, p), 1e-16));
    return 0.5 * max(PARAM_MAX.w - lxy, lxy * p.z * invLenP) / scale;
}

float deKleinFast(vec3 rotCamCellPos, vec3 rotPRel, int foldingIters, float foldFactor, float signMul, out float orbitTrap) {
    float d = deKleinSigned(rotCamCellPos, rotPRel, foldingIters, foldFactor, orbitTrap) * signMul;
    return d < 0.0 ? 0.02 : d;
}

vec3 calcNormal(vec3 rotCamCellPos, vec3 rotPRel, float eps, int iters, float foldFactor, float signMul) {
    float dummy;
    vec2 e = vec2(1.0, -1.0) * 0.57735027 * eps;
    return normalize(
            e.xyy * deKleinFast(rotCamCellPos, rotPRel + e.xyy, iters, foldFactor, signMul, dummy) +
            e.yyx * deKleinFast(rotCamCellPos, rotPRel + e.yyx, iters, foldFactor, signMul, dummy) +
            e.yxy * deKleinFast(rotCamCellPos, rotPRel + e.yxy, iters, foldFactor, signMul, dummy) +
            e.xxx * deKleinFast(rotCamCellPos, rotPRel + e.xxx, iters, foldFactor, signMul, dummy)
    );
}

void main() {
    vec2 uv = (gl_FragCoord.xy - 0.5 * uResolution) / uResolution.y;
    uv.y = -uv.y;
    float fov = max(0.05, uFov.x + uFov.y);
    vec3 worldRayDir = normalize(rotateByQuat(normalize(vec3(uv * fov, -1.0)), uOrientation));
    vec2 wx = df_wrapAxis(uPosX, WORLD_REPETITION.x, INV_WORLD_REPETITION.x);
    vec2 wy = df_wrapAxis(uPosY, WORLD_REPETITION.y, INV_WORLD_REPETITION.y);
    vec2 wz = df_wrapAxis(uPosZ, WORLD_REPETITION.z, INV_WORLD_REPETITION.z);
    vec3 rotCamCellPos = SCENE_ROT * vec3(wx.x + wx.y, wy.x + wy.y, wz.x + wz.y);
    vec3 rotRayDir = SCENE_ROT * worldRayDir;
    float maxDist = max(50.0, uMaxRayDistance.x + uMaxRayDistance.y);
    float stepVal = clamp(uStep.x + uStep.y, -4.0, 32.0);
    float pixelCone = (fov / uResolution.y) * 0.70;
    float qualityMult = clamp(exp(-stepVal * 0.15), 0.25, 1.5);
    float baseHitThreshold = pixelCone * qualityMult;
    int foldingIters = clamp(int(9.0 + stepVal * 0.30), 8, 15);
    float foldFactor = clamp(uFoldFactor.x + uFoldFactor.y, 1.50, 2.15);
    float startTrap;
    float startD = deKleinSigned(rotCamCellPos, vec3(0.0), foldingIters, foldFactor, startTrap);
    float signMul = startD < 0.0 ? -1.0 : 1.0;
    float t = 0.002;
    int iter = 0;
    const int MAX_ITER = 135;
    bool hit = false;
    float trap = 0.0;
    for (; iter < MAX_ITER; iter++) {
        vec3 rotPRel = rotRayDir * t;
        float d = deKleinFast(rotCamCellPos, rotPRel, foldingIters, foldFactor, signMul, trap);
        if (d < baseHitThreshold * max(1e-7, t)) {
            hit = true;
            break;
        }
        t += max(d * (signMul < 0.0 ? 0.55 : 0.85), 1e-5);
        if (t > maxDist) break;
    }
    vec3 bg = signMul < 0.0 ? vec3(0.05, 0.07, 0.12) : vec3(0.95, 0.96, 0.98);
    if (hit) {
        vec3 hitRotPRel = rotRayDir * t;
        float normalEps = max(1e-6, t * pixelCone * 1.15);
        vec3 n = calcNormal(rotCamCellPos, hitRotPRel, normalEps, foldingIters, foldFactor, signMul);
        vec3 worldLightDir = normalize(rotateByQuat(normalize(vec3(0.55, 0.80, 0.50)), uOrientation));
        vec3 lightDir = SCENE_ROT * worldLightDir;
        float diff = max(dot(n, lightDir), 0.0);
        float fill = max(dot(n, -lightDir), 0.0) * 0.24;
        float headLight = max(dot(n, -rotRayDir), 0.0) * exp(-t * 1.6) * 0.65;
        float rim = pow(1.0 - max(dot(n, -rotRayDir), 0.0), 3.0);
        float ao = pow(clamp(1.0 - float(iter) / float(MAX_ITER), 0.0, 1.0), 1.3);
        vec3 baseCol = palette(sqrt(trap) * 0.65 + uTime * uPalCycleSpeed);
        vec3 col = baseCol * (0.18 + 0.72 * diff + fill + headLight) * (0.25 + 0.75 * ao) + vec3(0.16, 0.18, 0.22) * rim * ao;
        float fog = exp(-t * 0.022);
        outColor = vec4(mix(bg, col, fog), 1.0);
    } else {
        float edgeShade = pow(float(iter) / float(MAX_ITER), 2.2) * 0.20;
        outColor = vec4(bg - vec3(edgeShade), 1.0);
    }
}