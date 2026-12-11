#version 450
layout(location = 0) out vec4 outColor;

layout(std140, binding = 0) uniform UBO3D {
    vec2 uResolution;
    float uTime;
    float _pad0;
    vec2 uPosX;          // (hi, lo)
    vec2 uPosY;          // (hi, lo)
    vec2 uPosZ;          // (hi, lo)
    vec4 uOrientation;   // (x, y, z, w)
    vec2 uFov;
    vec2 uMaxRayDistance;
    vec2 uStep;
    vec4 uJuliaC;        // 4D quaternion constant (cx, cy, cz, cw)
    vec2 uSliceW;        // (hi, lo) -> 4D hyperplane slice coordinate
    vec3 uPalA;
    float uPalGamma;
    vec3 uPalB;
    float uPalCycleSpeed;
    vec3 uPalC;
    vec3 uPalD;
};

const float CELL_SPACING = 3.8;
const float INV_CELL_SPACING = 1.0 / 3.8;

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

// Wraps camera coordinates ONCE per pixel in full df64 precision
vec2 df_wrapCell(vec2 coord) {
    float approx = coord.x + coord.y;
    float cellIndex = floor((approx + 0.5 * CELL_SPACING) * INV_CELL_SPACING);
    return df_sub(coord, df_mul(vec2(cellIndex, 0.0), vec2(CELL_SPACING, 0.0)));
}

vec3 rotateByQuat(vec3 v, vec4 q) {
    return v + 2.0 * cross(q.xyz, cross(q.xyz, v) + q.w * v);
}

vec3 palette(float t) {
    vec3 col = uPalA + uPalB * cos(6.28318 * (uPalC * t + uPalD));
    return pow(max(col, vec3(0.0)), vec3(uPalGamma));
}

vec3 repeatRelative(vec3 camCellPos, vec3 pRel) {
    vec3 p = camCellPos + pRel;
    return p - CELL_SPACING * floor((p + 0.5 * CELL_SPACING) * INV_CELL_SPACING);
}

// Fast quaternion squaring: q^2 where q = (x, y, z, w) with w = real part
vec4 qSq(vec4 q) {
    return vec4(
            2.0 * q.w * q.xyz,
            q.w * q.w - dot(q.xyz, q.xyz)
    );
}

float deQuaternionJuliaFast(vec3 camCellPos, vec3 pRel, int fractalIters, float sliceW, out float orbitTrap) {
    vec3 cellPos = repeatRelative(camCellPos, pRel);

    // Per-cell bounding sphere (4D Julia set always lies within |z| <= 2.0)
    // +0.05 safety margin ensures rays step cleanly inside before hit testing
    float cellR2 = dot(cellPos, cellPos) + sliceW * sliceW;
    if (cellR2 > 3.61) { // 1.9^2 = 3.61
        orbitTrap = 0.0;
        return sqrt(cellR2) - 1.9 + 0.05;
    }

    vec4 z = vec4(cellPos, sliceW);
    float dr = 1.0;
    float r2 = cellR2;
    orbitTrap = 1e10;

    for (int i = 0; i < fractalIters; i++) {
        orbitTrap = min(orbitTrap, r2);
        if (r2 > 16.0) break;

        // Exact scalar running derivative |dz| = 2 * |z| * |dz| (faster & isotropically accurate!)
        dr = 2.0 * sqrt(r2) * dr;
        z = qSq(z) + uJuliaC;
        r2 = dot(z, z);
    }

    float r = sqrt(r2);
    return 0.5 * r * log(max(r, 1.0001)) / max(dr, 1e-12);
}

// 4-tap tetrahedron surface normal for crisp 3D relief
vec3 calcNormal(vec3 camCellPos, vec3 pRel, float eps, int iters, float sliceW) {
    float dummy;
    vec2 e = vec2(1.0, -1.0) * 0.57735027 * eps;
    return normalize(
            e.xyy * deQuaternionJuliaFast(camCellPos, pRel + e.xyy, iters, sliceW, dummy) +
            e.yyx * deQuaternionJuliaFast(camCellPos, pRel + e.yyx, iters, sliceW, dummy) +
            e.yxy * deQuaternionJuliaFast(camCellPos, pRel + e.yxy, iters, sliceW, dummy) +
            e.xxx * deQuaternionJuliaFast(camCellPos, pRel + e.xxx, iters, sliceW, dummy)
    );
}

void main() {
    vec2 uv = (gl_FragCoord.xy - 0.5 * uResolution) / uResolution.y;
    uv.y = -uv.y;

    float fov = max(0.05, uFov.x + uFov.y);
    vec3 rayDir = normalize(rotateByQuat(normalize(vec3(uv * fov, -1.0)), uOrientation));

    // Wrap camera coordinates ONCE per pixel in full df64 precision
    vec2 wx = df_wrapCell(uPosX);
    vec2 wy = df_wrapCell(uPosY);
    vec2 wz = df_wrapCell(uPosZ);
    vec3 camCellPos = vec3(wx.x + wx.y, wy.x + wy.y, wz.x + wz.y);

    float maxDist = max(25.0, uMaxRayDistance.x + uMaxRayDistance.y);
    float stepVal = clamp(uStep.x + uStep.y, -4.0, 32.0);

    // Pixel cone threshold locked to screen resolution so MAX_ITER never starves
    float pixelCone = (fov / uResolution.y) * 0.70;
    float qualityMult = clamp(exp(-stepVal * 0.15), 0.25, 1.5);
    float baseHitThreshold = pixelCone * qualityMult;

    // Constant iteration count prevents concentric LOD rings when flying toward a Julia bulb
    int fractalIters = clamp(int(10.0 + stepVal * 0.35), 9, 20);
    float sliceW = uSliceW.x + uSliceW.y;

    float t = 0.0;
    int iter = 0;
    const int MAX_ITER = 130;
    bool hit = false;
    float trap = 0.0;

    // Only enter volumetric interior mode when strictly inside solid Julia core
    float startD = deQuaternionJuliaFast(camCellPos, vec3(0.0), fractalIters, sliceW, trap);
    if (startD <= 1e-8) {
        vec3 accumCol = vec3(0.0);
        float accumAlpha = 0.0;
        float interiorStep = 0.06 * exp(-clamp(stepVal, 0.0, 20.0) * 0.55);

        for (int s = 0; s < 32; s++) {
            t += interiorStep;
            float d = deQuaternionJuliaFast(camCellPos, rayDir * t, fractalIters, sliceW, trap);
            float layerDensity = exp(-abs(d) * 160.0) * 0.14;
            vec3 sampleCol = palette(sqrt(trap) * 1.1 + t * 1.6 + uTime * uPalCycleSpeed);
            accumCol += (1.0 - accumAlpha) * sampleCol * layerDensity;
            accumAlpha += (1.0 - accumAlpha) * layerDensity;
            if (accumAlpha > 0.96) break;
        }
        vec3 coreBg = vec3(0.06, 0.09, 0.16);
        outColor = vec4(mix(coreBg, accumCol, accumAlpha), 1.0);
        return;
    }

    for (; iter < MAX_ITER; iter++) {
        vec3 pRel = rayDir * t;

        float d = deQuaternionJuliaFast(camCellPos, pRel, fractalIters, sliceW, trap);
        if (d < baseHitThreshold * max(1e-7, t)) {
            hit = true;
            break;
        }

        t += d * 0.90;
        if (t > maxDist) break;
    }

    vec3 bg = vec3(0.95, 0.96, 0.98);

    if (hit) {
        vec3 hitPRel = rayDir * t;
        float normalEps = max(1e-6, t * pixelCone * 1.15);
        vec3 n = calcNormal(camCellPos, hitPRel, normalEps, fractalIters, sliceW);

        // Camera-anchored key + fill + rim lighting so swirling 4D lobes read with crisp 3D depth
        vec3 lightDir = normalize(rotateByQuat(normalize(vec3(0.55, 0.80, 0.50)), uOrientation));
        float diff = max(dot(n, lightDir), 0.0);
        float fill = max(dot(n, -lightDir), 0.0) * 0.24;
        float rim = pow(1.0 - max(dot(n, -rayDir), 0.0), 3.0);

        float ao = pow(clamp(1.0 - float(iter) / float(MAX_ITER), 0.0, 1.0), 1.3);
        vec3 baseCol = palette(sqrt(trap) * 0.85 + uTime * uPalCycleSpeed);

        vec3 col = baseCol * (0.18 + 0.72 * diff + fill) * (0.25 + 0.75 * ao)
        + vec3(0.16, 0.18, 0.22) * rim * ao;

        float fog = exp(-t * 0.035);
        outColor = vec4(mix(bg, col, fog), 1.0);
    } else {
        float edgeShade = pow(float(iter) / float(MAX_ITER), 2.2) * 0.20;
        outColor = vec4(bg - vec3(edgeShade), 1.0);
    }
}