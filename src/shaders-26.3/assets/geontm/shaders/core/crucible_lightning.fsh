#version 330
#extension GL_ARB_separate_shader_objects : require

// old-geontm shaders/crucible_lightning.frag: the vertex colour, nothing else.

layout(location = 0) in vec4 vertexColor;

layout(location = 0) out vec4 fragColor;

void main() {
    fragColor = vertexColor;
}
