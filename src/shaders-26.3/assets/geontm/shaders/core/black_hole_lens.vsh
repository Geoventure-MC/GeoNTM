#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>
#include <minecraft:projection.glsl>
layout(location = 0) in vec3 Position;
layout(location = 1) in vec4 Color;
layout(location = 2) in vec2 UV0;
layout(location = 3) in ivec2 UV1;
layout(location = 4) in ivec2 UV2;
layout(location = 5) in vec3 Normal;
layout(location = 0) out vec3 rayPos;
layout(location = 1) out vec2 lensPos;
layout(location = 2) flat out vec3 holeCentre;
layout(location = 3) flat out vec3 discNormal;
layout(location = 4) flat out vec3 discTangent;
layout(location = 5) flat out float holeSize;
layout(location = 6) flat out float lensRange;
layout(location = 7) flat out float fieldTime;
layout(location = 8) flat out int fieldType;

// BlackHoleRenderer.Lens.submitField: UV0 = the corner's offset from the hole along the view's right/up axes, in
// blocks (exact, so both triangles of the quad rebuild the same centre); Color.rgb = the field's 1.7 X axis and Color.a = the field type; Normal = the field's normal;
// UV1 = (size * 1024, the world-bending range in shadow radii * 256); UV2 = (tick + partial) * 64 as low/high 16 bits.
float unsignedShort(int value) {
    return value < 0 ? float(value) + 65536.0 : float(value);
}

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    rayPos = Position;
    holeSize = unsignedShort(UV1.x) / 1024.0;
    lensPos = UV0 / holeSize;
    lensRange = unsignedShort(UV1.y) / 256.0;
    fieldTime = (unsignedShort(UV2.x) + unsignedShort(UV2.y) * 65536.0) / 64.0;
    fieldType = int(Color.a * 255.0 + 0.5);
    discTangent = normalize(Color.rgb * 2.0 - 1.0);
    discNormal = normalize(Normal);
    // the view's right and up axes in position space are the model-view rotation's first two rows
    vec3 right = normalize(vec3(ModelViewMat[0][0], ModelViewMat[1][0], ModelViewMat[2][0]));
    vec3 up = normalize(vec3(ModelViewMat[0][1], ModelViewMat[1][1], ModelViewMat[2][1]));
    holeCentre = Position - (UV0.x * right + UV0.y * up);
}
