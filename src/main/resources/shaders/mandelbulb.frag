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
    vec2 uPower;
    vec3 uPalA;
    float uPalGamma;
    vec3 uPalB;
    float uPalCycleSpeed;
    vec3 uPalC;
    vec3 uPalD;
};
const float CELL_SPACING = 3.6;
const float INV_CELL_SPACING = 1.0 / 3.6;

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

float deMandelbulbPow8(vec3 c, int fractalIters, out float orbitTrap) {
    vec3 z = c;
    float dr = 1.0;
    float r2 = dot(z, z);
    orbitTrap = 1e10;
    bool escaped = false;
    for (int i = 0; i < fractalIters; i++) {
        if (r2 > 4.0) {
            escaped = true;
            break;
        }
        float r = sqrt(r2);
        orbitTrap = min(orbitTrap, r);
        float r4 = r2 * r2;
        float r7 = r4 * r2 * r;
        dr = 8.0 * r7 * dr + 1.0;
        float x = z.x, y = z.y, zz = z.z;
        float x2 = x * x, y2 = y * y, z2 = zz * zz;
        float x4 = x2 * x2, y4 = y2 * y2, z4 = z2 * z2;
        float k3 = x2 + z2;
        float k2 = inversesqrt(max(k3 * k3 * k3 * k3 * k3 * k3 * k3, 1e-30));
        float k1 = x4 + y4 + z4 - 6.0 * y2 * z2 - 6.0 * x2 * y2 + 2.0 * z2 * x2;
        float k4 = x2 - y2 + z2;
        z.x = c.x + 64.0 * x * y * zz * (x2 - z2) * k4 * (x4 - 6.0 * x2 * z2 + z4) * k1 * k2;
        z.y = c.y - 16.0 * y2 * k3 * k4 * k4 + k1 * k1;
        z.z = c.z - 8.0 * y * k4 * (x4 * x4 - 28.0 * x4 * x2 * z2 + 70.0 * x4 * z4 - 28.0 * x2 * z2 * z4 + z4 * z4) * k1 * k2;
        r2 = dot(z, z);
    }
    if (!escaped) {
        return -1.0;
    }
    float r = sqrt(r2);
    return 0.5 * log(max(r, 1.00001)) * r / dr;
}

float deMandelbulbGeneral(vec3 c, int fractalIters, float power, out float orbitTrap) {
    vec3 z = c;
    float dr = 1.0;
    float r = 0.0;
    orbitTrap = 1e10;
    bool escaped = false;
    for (int i = 0; i < fractalIters; i++) {
        float r2 = dot(z, z);
        if (r2 > 4.0) {
            r = sqrt(r2);
            escaped = true;
            break;
        }
        r = sqrt(r2);
        orbitTrap = min(orbitTrap, r);
        float invR = 1.0 / max(r, 1e-12);
        float theta = acos(clamp(z.z * invR, -1.0, 1.0)) * power;
        float phi = atan(z.y, z.x) * power;
        float rPow = pow(r, power - 1.0);
        dr = rPow * power * dr + 1.0;
        float zr = rPow * r;
        float sinTheta = sin(theta);
        z = zr * vec3(sinTheta * cos(phi), sinTheta * sin(phi), cos(theta)) + c;
    }
    if (!escaped) {
        return -1.0;
    }
    return 0.5 * log(max(r, 1.00001)) * r / dr;
}

float deMandelbulbRaw(vec3 camCellPos, vec3 pRel, int fractalIters, float power, bool isPow8, out float orbitTrap) {
    vec3 c = repeatRelative(camCellPos, pRel);
    float r2 = dot(c, c);
    if (r2 > 1.8225) {
        orbitTrap = 0.0;
        return sqrt(r2) - 1.35 + 0.05;
    }
    return isPow8 ? deMandelbulbPow8(c, fractalIters, orbitTrap) : deMandelbulbGeneral(c, fractalIters, power, orbitTrap);
}

float deMandelbulbFast(vec3 camCellPos, vec3 pRel, int fractalIters, float power, bool isPow8, float signMul, out float orbitTrap) {
    float d = deMandelbulbRaw(camCellPos, pRel, fractalIters, power, isPow8, orbitTrap);
    if (signMul < 0.0) {
        return d < 0.0 ? 0.025 : -d;
    }
    return d;
}

vec3 calcNormal(vec3 camCellPos, vec3 pRel, float eps, int iters, float power, bool isPow8, float signMul) {
    float dummy;
    vec2 e = vec2(1.0, -1.0) * 0.57735027 * eps;
    return normalize(
            e.xyy * deMandelbulbFast(camCellPos, pRel + e.xyy, iters, power, isPow8, signMul, dummy) +
            e.yyx * deMandelbulbFast(camCellPos, pRel + e.yyx, iters, power, isPow8, signMul, dummy) +
            e.yxy * deMandelbulbFast(camCellPos, pRel + e.yxy, iters, power, isPow8, signMul, dummy) +
            e.xxx * deMandelbulbFast(camCellPos, pRel + e.xxx, iters, power, isPow8, signMul, dummy)
    );
}

void main() {
    vec2 uv = (gl_FragCoord.xy - 0.5 * uResolution) / uResolution.y;
    uv.y = -uv.y;
    float fov = max(0.05, uFov.x + uFov.y);
    vec3 rayDir = normalize(rotateByQuat(normalize(vec3(uv * fov, -1.0)), uOrientation));
    vec2 wx = df_wrapCell(uPosX);
    vec2 wy = df_wrapCell(uPosY);
    vec2 wz = df_wrapCell(uPosZ);
    vec3 camCellPos = vec3(wx.x + wx.y, wy.x + wy.y, wz.x + wz.y);
    float maxDist = max(20.0, uMaxRayDistance.x + uMaxRayDistance.y);
    float stepVal = clamp(uStep.x + uStep.y, -4.0, 48.0);
    float pixelCone = (fov / uResolution.y) * 0.75;
    float qualityMult = clamp(exp(-stepVal * 0.15), 0.25, 1.5);
    float baseHitThreshold = pixelCone * qualityMult;
    int maxIters = clamp(int(9.0 + stepVal * 0.45), 8, 22);
    float power = clamp(uPower.x + uPower.y, 2.0, 24.0);
    bool isPow8 = (abs(power - 8.0) < 1e-4);
    float invLogPower = 1.0 / log(max(2.0, power));
    float startTrap;
    float startD = deMandelbulbRaw(camCellPos, vec3(0.0), maxIters, power, isPow8, startTrap);
    float signMul = startD < 0.0 ? -1.0 : 1.0;
    float t = 0.002;
    int iter = 0;
    const int MAX_ITER = 120;
    bool hit = false;
    float trap = 0.0;
    int hitIters = maxIters;
    for (; iter < MAX_ITER; iter++) {
        vec3 pRel = rayDir * t;
        float pixelSizeAtT = max(1e-7, t * pixelCone);
        int lodIters = clamp(int(-log(pixelSizeAtT) * invLogPower) + 2, 7, maxIters);
        float d = deMandelbulbFast(camCellPos, pRel, lodIters, power, isPow8, signMul, trap);
        if (d < baseHitThreshold * max(1e-7, t)) {
            hit = true;
            hitIters = lodIters;
            break;
        }
        t += max(d * (signMul < 0.0 ? 0.5 : 0.9), 1e-5);
        if (t > maxDist) break;
    }
    vec3 bg = signMul < 0.0 ? vec3(0.05, 0.07, 0.12) : vec3(0.95, 0.96, 0.98);
    if (hit) {
        vec3 hitPRel = rayDir * t;
        float normalEps = max(1e-6, t * pixelCone * 1.2);
        vec3 n = calcNormal(camCellPos, hitPRel, normalEps, hitIters, power, isPow8, signMul);
        vec3 lightDir = normalize(rotateByQuat(normalize(vec3(0.50, 0.80, 0.60)), uOrientation));
        float diff = max(dot(n, lightDir), 0.0);
        float fill = max(dot(n, -lightDir), 0.0) * 0.22;
        float headLight = max(dot(n, -rayDir), 0.0) * exp(-t * 1.8) * 0.65;
        float rim = pow(1.0 - max(dot(n, -rayDir), 0.0), 3.0);
        float ao = pow(clamp(1.0 - float(iter) / float(MAX_ITER), 0.0, 1.0), 1.3);
        vec3 baseCol = palette(trap * 0.85 + uTime * uPalCycleSpeed);
        vec3 col = baseCol * (0.18 + 0.72 * diff + fill + headLight) * (0.25 + 0.75 * ao) + vec3(0.16, 0.18, 0.22) * rim * ao;
        float fog = exp(-t * 0.04);
        outColor = vec4(mix(bg, col, fog), 1.0);
    } else {
        float edgeShade = pow(float(iter) / float(MAX_ITER), 2.2) * 0.22;
        outColor = vec4(bg - vec3(edgeShade), 1.0);
    }
}