#version 120

uniform sampler2D screenTex;
uniform sampler2D u_DepthTex;
uniform vec2 screenSize;
uniform mat4 u_ProjView;
uniform mat4 u_InvProjView;
uniform vec3 u_BlackHolePos;
uniform float u_Scale;
uniform float u_BoxRadius;
uniform float time;

float hash21(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float noise2D(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float a = hash21(i);
    float b = hash21(i + vec2(1.0, 0.0));
    float c = hash21(i + vec2(0.0, 1.0));
    float d = hash21(i + vec2(1.0, 1.0));
    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

vec3 gargantuaReferencePalette(float t) {
    float st = max(t, 0.0);
    vec3 c1 = vec3(0.32, 0.16, 0.06);
    vec3 c2 = vec3(0.82, 0.56, 0.30);
    vec3 c3 = vec3(1.00, 0.90, 0.76);
    vec3 c4 = vec3(1.00, 0.99, 0.96);

    vec3 col = mix(vec3(0.0), c1, smoothstep(0.0, 0.14, st));
    col = mix(col, c2, smoothstep(0.12, 0.42, st));
    col = mix(col, c3, smoothstep(0.38, 0.78, st));
    col = mix(col, c4, smoothstep(0.74, 1.15, st));
    return col;
}

vec4 sampleAccretionDisk(vec3 hitPos, vec3 rayDir, vec3 diskNormal, vec3 diskRight, float rs, float innerR, float outerR, int crossingNum) {
    float dist = length(hitPos);
    if (dist < innerR || dist > outerR) {
        return vec4(0.0);
    }

    float radialT = (dist - innerR) / (outerR - innerR);
    float innerEdge = smoothstep(0.0, 0.03, radialT);
    float outerFade = pow(max(0.0, 1.0 - radialT), 2.5);
    float profile = innerEdge * outerFade;

    vec3 tangentX = diskRight;
    vec3 tangentZ = cross(diskNormal, diskRight);
    float angle = atan(dot(hitPos, tangentZ), dot(hitPos, tangentX));

    float angularVel = 1.8 / pow(max(0.5, dist / rs), 0.75);
    float rotAngle = angle + time * angularVel - log(max(dist / rs, 0.1)) * 3.5;

    float rCoord = (dist / rs) * 4.5;
    float f1 = noise2D(vec2(rCoord * 1.8, rotAngle * 3.0));
    float f2 = noise2D(vec2(rCoord * 3.6, rotAngle * 6.0 + 1.7));
    float ringFreqFade = 1.0 - smoothstep(0.35, 0.95, radialT);
    float rings = mix(0.85, 0.60 + 0.40 * sin(rCoord * 3.0 + f1 * 2.5), ringFreqFade);
    float striations = clamp((0.40 + 0.60 * f1) * (0.55 + 0.45 * f2) * rings * 1.4, 0.20, 1.35);

    vec3 orbitalVelDir = normalize(cross(diskNormal, hitPos));
    float dopplerFactor = dot(orbitalVelDir, -rayDir);
    float doppler = clamp(1.05 + dopplerFactor * 0.18, 0.85, 1.25);

    float orderBoost = (crossingNum == 1) ? 1.0 : 1.35;

    float intensity = profile * striations * doppler * orderBoost * 1.65;
    intensity += exp(-pow(radialT / 0.035, 2.0)) * 0.65 * doppler;

    vec3 rgb = gargantuaReferencePalette(intensity);
    float alpha = clamp(profile * striations * 2.4, 0.0, 1.0);
    return vec4(rgb, alpha);
}

void main() {
    vec2 uv = gl_FragCoord.xy / screenSize;
    vec2 ndc = uv * 2.0 - 1.0;

    vec4 nearPt = u_InvProjView * vec4(ndc, -1.0, 1.0);
    nearPt /= nearPt.w;
    vec4 farPt = u_InvProjView * vec4(ndc, 1.0, 1.0);
    farPt /= farPt.w;
    vec3 rayDir = normalize(farPt.xyz - nearPt.xyz);

    vec3 ro = -u_BlackHolePos;

    float tClosest = dot(-ro, rayDir);
    vec3 closestPt = ro + rayDir * tClosest;
    float impactParam = length(closestPt);

    float maxSphereR = u_BoxRadius;
    if (impactParam > maxSphereR && length(ro) > maxSphereR) {
        discard;
    }

    // Проверка глубины сцены: если перед чёрной дырой стоит стена реактора — не рисуем дыру
    float sceneDepth = texture2D(u_DepthTex, uv).r;
    if (sceneDepth < 0.9999) {
        vec4 sceneWorld = u_InvProjView * vec4(ndc, sceneDepth * 2.0 - 1.0, 1.0);
        sceneWorld /= sceneWorld.w;
        float sceneDist = length(sceneWorld.xyz - nearPt.xyz);
        if (tClosest > 0.0 && sceneDist < tClosest - 0.5) {
            discard;
        }
    }

    float rs = 0.16 * min(u_Scale, 2.0);
    float innerR = rs * 2.85;
    float outerR = rs * 22.0;

    float tilt = -0.05;
    vec3 diskNormal = normalize(vec3(sin(tilt), cos(tilt), 0.0));
    vec3 diskRight = normalize(vec3(cos(tilt), -sin(tilt), 0.0));

    float tStart = max(0.0, tClosest - maxSphereR);
    vec3 pos = ro + rayDir * tStart;
    vec3 dir = rayDir;

    vec3 accumColor = vec3(0.0);
    float accumAlpha = 0.0;
    bool captured = false;
    int crossings = 0;

    vec3 angMom = cross(pos, dir);
    float h2 = dot(angMom, angMom);
    float prevPlaneDist = dot(pos, diskNormal);

    for (int i = 0; i < 110; i++) {
        float r2 = dot(pos, pos);
        float r = sqrt(r2);

        if (r <= rs * 1.01) {
            captured = true;
            break;
        }

        if (r > maxSphereR * 1.15 && dot(pos, dir) > 0.0) {
            break;
        }

        float stepSize = clamp(r * 0.075, 0.018 * u_Scale, 0.35);
        vec3 accel = -1.5 * rs * h2 * pos / (r2 * r2 * r);
        vec3 nextDir = normalize(dir + accel * stepSize);
        vec3 nextPos = pos + (dir + nextDir) * (0.5 * stepSize);

        float nextPlaneDist = dot(nextPos, diskNormal);
        if (prevPlaneDist * nextPlaneDist <= 0.0) {
            crossings++;
            float frac = abs(prevPlaneDist) / max(abs(prevPlaneDist - nextPlaneDist), 0.00001);
            vec3 hitPos = mix(pos, nextPos, frac);
            vec3 hitDir = normalize(mix(dir, nextDir, frac));

            vec4 diskSample = sampleAccretionDisk(hitPos, hitDir, diskNormal, diskRight, rs, innerR, outerR, crossings);
            float weight = 1.0 - accumAlpha * 0.72;
            accumColor += diskSample.rgb * weight;
            accumAlpha = clamp(accumAlpha + diskSample.a * weight, 0.0, 1.0);
        }

        pos = nextPos;
        dir = nextDir;
        prevPlaneDist = nextPlaneDist;
    }

    float lensRadius = min(maxSphereR, 4.2);
    float sphereFade = pow(max(0.0, 1.0 - smoothstep(lensRadius * 0.25, lensRadius, impactParam)), 2.4);

    vec3 bg = vec3(0.0);
    if (!captured) {
        vec3 worldTarget = u_BlackHolePos + pos + dir * 14.0;
        vec4 clipTarget = u_ProjView * vec4(worldTarget, 1.0);
        vec2 bentUV = (clipTarget.xy / max(clipTarget.w, 0.0001)) * 0.5 + 0.5;
        bentUV = clamp(bentUV, 0.002, 0.998);

        float bentDepth = texture2D(u_DepthTex, bentUV).r;
        float frontWallMask = 1.0;
        if (bentDepth < 0.9999) {
            vec4 bentWorld = u_InvProjView * vec4(bentUV * 2.0 - 1.0, bentDepth * 2.0 - 1.0, 1.0);
            bentWorld /= bentWorld.w;
            float bentDist = length(bentWorld.xyz - nearPt.xyz);
            if (bentDist < tClosest - 0.5) {
                frontWallMask = 0.0;
            }
        }

        vec2 finalUV = mix(uv, bentUV, sphereFade * frontWallMask);
        bg = texture2D(screenTex, finalUV).rgb;
    }

    float bendAngle = acos(clamp(dot(rayDir, dir), -1.0, 1.0));
    float lensAlpha = sphereFade * smoothstep(0.015, 0.16, bendAngle);
    float diskBrightness = clamp(length(accumColor) * 2.5, 0.0, 1.0);
    float finalAlpha = captured ? 1.0 : max(lensAlpha, diskBrightness * sphereFade);

    if (finalAlpha < 0.01) {
        discard;
    }

    gl_FragColor = vec4(clamp(bg + accumColor, 0.0, 1.0), finalAlpha);
}
