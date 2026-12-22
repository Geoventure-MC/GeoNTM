#version 330
#extension GL_ARB_separate_shader_objects : require

// old-geontm shaders/crucible_lightning.vert, ported: the per-particle time rides UV0.y, the sample coordinate is UV0.x
// (the old "tex"), and the object-space offset is mapped to render space by TextureMat (GeoCore NoiseDisplacedRenderType).
#include <minecraft:dynamictransforms.glsl>
#include <minecraft:projection.glsl>

uniform sampler2D Sampler0;

layout(location = 0) in vec3 Position;
layout(location = 1) in vec2 UV0;
layout(location = 2) in vec4 Color;

layout(location = 0) out vec4 vertexColor;

void main() {
    vertexColor = Color;
    float time = UV0.y;
    vec3 noise_a = textureLod(Sampler0, UV0.xx + vec2(time * 0.001, time * -0.02), 0.0).xyz;
    vec3 noise_b = textureLod(Sampler0, UV0.xx + vec2(time * 0.01, time * 0.015), 0.0).xyz;
    vec3 offset = (noise_a.xyz * noise_b.zxy - vec3(0.5)) * 0.1;
    gl_Position = ProjMat * ModelViewMat * vec4(Position + (TextureMat * vec4(offset, 0.0)).xyz, 1.0);
}
