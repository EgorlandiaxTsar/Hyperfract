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
};

vec3 rotateByQuat(vec3 v, vec4 q) {
    return v + 2.0 * cross(q.xyz, cross(q.xyz, v) + q.w * v);
}

float sdSphere(vec3 p, float radius) {
    return length(p) - radius;
}

void main() {
    vec2 uv = (gl_FragCoord.xy - 0.5 * uResolution) / uResolution.y;
    uv.y = -uv.y;
    float fov = max(0.2, uFov.x + uFov.y);
    vec3 rayDir = normalize(rotateByQuat(normalize(vec3(uv * fov, -1.0)), uOrientation));
    vec3 rayOrigin = vec3(uPosX.x + uPosX.y, uPosY.x + uPosY.y, uPosZ.x + uPosZ.y);
    float maxDist = max(10.0, uMaxRayDistance.x + uMaxRayDistance.y);
    float radius = clamp(1.0 + (uStep.x + uStep.y) * 0.2, 0.2, 3.0);
    float t = 0.0;
    bool hit = false;
    vec3 hitPos = vec3(0.0);
    for (int i = 0; i < 96; i++) {
        vec3 p = rayOrigin + rayDir * t;
        float d = sdSphere(p, radius);
        if (d < 0.001) {
            hit = true;
            hitPos = p;
            break;
        }
        t += d;
        if (t > maxDist) break;
    }
    if (hit) {
        vec3 normal = normalize(hitPos);
        vec3 lightDir = normalize(vec3(0.6, 0.8, 0.5));
        float diff = max(0.15, dot(normal, lightDir));
        vec3 sphereColor = mix(vec3(0.4, 0.02, 0.05), vec3(1.0, 0.25, 0.15), diff);
        outColor = vec4(sphereColor, 1.0);
    } else {
        outColor = vec4(0.12, 0.72, 0.22, 1.0);
    }
}
