#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>
#include <minecraft:projection.glsl>
layout(location = 0) in vec3 Position;
layout(location = 1) in vec2 UV0;
layout(location = 2) in vec4 Color;
layout(location = 3) in ivec2 UV1;
layout(location = 0) out vec2 texCoord0;
layout(location = 1) out vec4 distortionParams;
layout(location = 2) flat out float distortionTime;
void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    texCoord0 = UV0;
    distortionParams = Color;
    float low = float(UV1.x);
    float high = float(UV1.y);
    if (low < 0.0) low += 65536.0;
    if (high < 0.0) high += 65536.0;
    distortionTime = (low + high * 65536.0) / 4294967295.0 * 16384.0;
}
