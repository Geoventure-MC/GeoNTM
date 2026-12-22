#version 330
#extension GL_ARB_separate_shader_objects : require

// A camera-facing quad: all four vertices sit at the ball's centre and are spread in view space. UV0.x is the corner
// (0..3) plus the radius in blocks as its fraction, UV0.y the time in seconds.
#include <minecraft:dynamictransforms.glsl>
#include <minecraft:projection.glsl>

layout(location = 0) in vec3 Position;
layout(location = 1) in vec2 UV0;
layout(location = 2) in vec4 Color;

layout(location = 0) out vec2 quad;
layout(location = 1) out float time;
layout(location = 2) out vec4 vertexColor;

const vec2 CORNERS[4] = vec2[](vec2(-1.0, -1.0), vec2(-1.0, 1.0), vec2(1.0, 1.0), vec2(1.0, -1.0));

void main() {
    quad = CORNERS[int(UV0.x)];
    time = UV0.y;
    vertexColor = Color;
    vec4 view = ModelViewMat * vec4(Position, 1.0);
    view.xy += quad * fract(UV0.x);
    gl_Position = ProjMat * view;
}
