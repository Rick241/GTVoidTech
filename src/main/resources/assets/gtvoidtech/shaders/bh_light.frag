#version 120

uniform sampler2D u_DepthTex;
uniform mat4 u_InvProjView;
uniform vec3 u_LightRelPos;
uniform float u_LightRadius;
uniform vec3 u_LightColor;
uniform float u_Intensity;

varying vec2 v_UV;

void main() {
    float depth = texture2D(u_DepthTex, v_UV).r;

    if (depth >= 0.9999) {
        discard;
    }

    vec4 ndc = vec4(v_UV * 2.0 - 1.0, depth * 2.0 - 1.0, 1.0);
    vec4 worldRel = u_InvProjView * ndc;
    worldRel /= worldRel.w;

    vec3 toLight = u_LightRelPos - worldRel.xyz;
    float dist = length(toLight);

    // 1. Ограничиваем радиус внутренней полостью сферы (R <= 14.8, чтобы не доставать до внешней обшивки R = 15.0)
    float innerMaxRadius = min(u_LightRadius, 14.8);
    if (dist > innerMaxRadius) {
        discard;
    }

    // 2. Восстанавливаем нормаль поверхности блока из 3D-позиции соседних пикселей
    vec3 dx = dFdx(worldRel.xyz);
    vec3 dy = dFdy(worldRel.xyz);
    vec3 surfaceNormal = normalize(cross(dx, dy));

    // Направление от поверхности блока к центру чёрной дыры
    vec3 lightDir = toLight / max(dist, 0.0001);

    // Если поверхность отвёрнута от чёрной дыры (внешняя обшивка или обратная сторона колонны) — свет не падает
    float ndotl = dot(surfaceNormal, lightDir);
    if (ndotl <= 0.05) {
        discard;
    }

    // Плавное затухание от центра к внутренним стенкам камеры
    float att = pow(1.0 - smoothstep(1.0, innerMaxRadius, dist), 1.2);
    vec3 coreHot = mix(u_LightColor, vec3(1.0, 0.92, 0.78), att * 0.65);

    // Учитываем угол падения света (ndotl) для объёмного рельефа внутренних блоков
    vec3 light = coreHot * att * ndotl * u_Intensity;
    gl_FragColor = vec4(light, 1.0);
}
