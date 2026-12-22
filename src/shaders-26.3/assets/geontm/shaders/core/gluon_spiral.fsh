#version 330
#extension GL_ARB_separate_shader_objects : require

// 1.12.2 shaders/gluon_spiral.frag: Sampler1 is the texture 1.12 left bound on unit 0, bfg_core_lightning.

uniform sampler2D Sampler1;

layout(location = 0) in vec2 texCoord;
layout(location = 1) in vec4 vertexColor;

layout(location = 0) out vec4 fragColor;

void main() {
    fragColor = texture(Sampler1, texCoord) * vertexColor * vec4(0.6, 0.8, 1.0, 1.0) * 1.5;
}
