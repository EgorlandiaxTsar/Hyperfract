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
    vec2 uHoleRatio;
    vec2 uTwistAngle;
    vec3 uPalA;
    float uPalGamma;
    vec3 uPalB;
    float uPalCycleSpeed;
    vec3 uPalC;
    vec3 uPalD;
};
const float CELL_SPACING = 10.0;
const float INV_CELL_SPACING = 1.0 / 10.0;
const float BOX_HALF_SIZE = 3.0;
const float INV_BOX_HALF_SIZE = 1.0 / 3.0;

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

float sdBox(vec3 p, float b) {
    vec3 q = abs(p) - b;
    return length(max(q, 0.0)) + min(max(q.x, max(q.y, q.z)), 0.0);
}

float sdCrossSigned(vec3 p, float h) {
    vec3 a = abs(p);
    vec2 dxy2 = a.xy - h;
    float dxy = length(max(dxy2, 0.0)) + min(max(dxy2.x, dxy2.y), 0.0);
    vec2 dyz2 = a.yz - h;
    float dyz = length(max(dyz2, 0.0)) + min(max(dyz2.x, dyz2.y), 0.0);
    vec2 dzx2 = a.zx - h;
    float dzx = length(max(dzx2, 0.0)) + min(max(dzx2.x, dzx2.y), 0.0);
    return -min(dxy, min(dyz, dzx));
}

float deMengerSigned(vec3 camCellPos, vec3 pRel, int fractalIters, float holeRatio, bool hasTwist, mat3 rotMat, out float orbitTrap) {
    vec3 p = repeatRelative(camCellPos, pRel);
    float outerBox = sdBox(p, BOX_HALF_SIZE);
    if (outerBox > 0.15) {
        orbitTrap = 0.0;
        return outerBox + 0.05;
    }
    vec3 q = p * INV_BOX_HALF_SIZE;
    float h = holeRatio;
    float holes = sdCrossSigned(q, h);
    float scale = h;
    orbitTrap = 1e10;
    if (hasTwist) {
        for (int i = 0; i < fractalIters; i++) {
            float twoScale = 2.0 * scale;
            float invTwoScale = 0.5 / scale;
            q = rotMat * q - vec3(twoScale);
            vec3 folded = q - twoScale * floor((q + vec3(scale)) * invTwoScale);
            orbitTrap = min(orbitTrap, dot(folded, folded));
            float subHole = sdCrossSigned(folded, h * scale);
            holes = max(holes, subHole);
            scale *= h;
        }
    } else {
        for (int i = 0; i < fractalIters; i++) {
            float twoScale = 2.0 * scale;
            float invTwoScale = 0.5 / scale;
            q -= vec3(twoScale);
            vec3 folded = q - twoScale * floor((q + vec3(scale)) * invTwoScale);
            orbitTrap = min(orbitTrap, dot(folded, folded));
            float subHole = sdCrossSigned(folded, h * scale);
            holes = max(holes, subHole);
            scale *= h;
        }
    }
    return max(outerBox, holes * BOX_HALF_SIZE);
}

float deMengerFast(vec3 camCellPos, vec3 pRel, int fractalIters, float holeRatio, bool hasTwist, mat3 rotMat, float signMul, out float orbitTrap) {
    return deMengerSigned(camCellPos, pRel, fractalIters, holeRatio, hasTwist, rotMat, orbitTrap) * signMul;
}

vec3 calcNormal(vec3 camCellPos, vec3 pRel, float eps, int iters, float holeRatio, bool hasTwist, mat3 rotMat, float signMul) {
    float dummy;
    vec2 e = vec2(1.0, -1.0) * 0.57735027 * eps;
    return normalize(
            e.xyy * deMengerFast(camCellPos, pRel + e.xyy, iters, holeRatio, hasTwist, rotMat, signMul, dummy) +
            e.yyx * deMengerFast(camCellPos, pRel + e.yyx, iters, holeRatio, hasTwist, rotMat, signMul, dummy) +
            e.yxy * deMengerFast(camCellPos, pRel + e.yxy, iters, holeRatio, hasTwist, rotMat, signMul, dummy) +
            e.xxx * deMengerFast(camCellPos, pRel + e.xxx, iters, holeRatio, hasTwist, rotMat, signMul, dummy)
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
    float maxDist = max(60.0, uMaxRayDistance.x + uMaxRayDistance.y);
    float stepVal = clamp(uStep.x + uStep.y, -4.0, 32.0);
    float pixelCone = (fov / uResolution.y) * 0.70;
    float qualityMult = clamp(exp(-stepVal * 0.15), 0.25, 1.5);
    float baseHitThreshold = pixelCone * qualityMult;
    int fractalIters = clamp(int(6.0 + stepVal * 0.30), 5, 9);
    float holeRatio = clamp(uHoleRatio.x + uHoleRatio.y, 0.05, 0.48);
    float twist = uTwistAngle.x + uTwistAngle.y;
    bool hasTwist = (abs(twist) > 1e-5);
    float ct = cos(twist), st = sin(twist);
    mat3 rotMat = mat3(
            1.0, 0.0, 0.0,
            0.0, ct,  st,
            0.0, -st, ct
    );
    float startTrap;
    float startD = deMengerSigned(camCellPos, vec3(0.0), fractalIters, holeRatio, hasTwist, rotMat, startTrap);
    float signMul = startD < 0.0 ? -1.0 : 1.0;
    float t = 0.002;
    int iter = 0;
    const int MAX_ITER = 115;
    bool hit = false;
    float trap = 0.0;
    for (; iter < MAX_ITER; iter++) {
        vec3 pRel = rayDir * t;
        float d = deMengerFast(camCellPos, pRel, fractalIters, holeRatio, hasTwist, rotMat, signMul, trap);
        if (d < baseHitThreshold * max(1e-7, t)) {
            hit = true;
            break;
        }
        t += max(d * (signMul < 0.0 ? 0.55 : (hasTwist ? 0.85 : 0.95)), 1e-5);
        if (t > maxDist) break;
    }
    vec3 bg = signMul < 0.0 ? vec3(0.05, 0.07, 0.12) : vec3(0.95, 0.96, 0.98);
    if (hit) {
        vec3 hitPRel = rayDir * t;
        float normalEps = max(1e-6, t * pixelCone * 1.1);
        vec3 n = calcNormal(camCellPos, hitPRel, normalEps, fractalIters, holeRatio, hasTwist, rotMat, signMul);
        vec3 lightDir = normalize(rotateByQuat(normalize(vec3(0.55, 0.80, 0.50)), uOrientation));
        float diff = max(dot(n, lightDir), 0.0);
        float fill = max(dot(n, -lightDir), 0.0) * 0.24;
        float headLight = max(dot(n, -rayDir), 0.0) * exp(-t * 1.4) * 0.65;
        float rim = pow(1.0 - max(dot(n, -rayDir), 0.0), 3.0);
        float ao = pow(clamp(1.0 - float(iter) / float(MAX_ITER), 0.0, 1.0), 1.3);
        vec3 baseCol = palette(sqrt(trap) * 1.6 + uTime * uPalCycleSpeed);
        vec3 col = baseCol * (0.18 + 0.72 * diff + fill + headLight) * (0.25 + 0.75 * ao) + vec3(0.16, 0.18, 0.22) * rim * ao;
        float fog = exp(-t * 0.018);
        outColor = vec4(mix(bg, col, fog), 1.0);
    } else {
        float edgeShade = pow(float(iter) / float(MAX_ITER), 2.2) * 0.18;
        outColor = vec4(bg - vec3(edgeShade), 1.0);
    }
}