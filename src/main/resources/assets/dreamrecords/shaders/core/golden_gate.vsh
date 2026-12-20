#version 150
#moj_import <projection.glsl>
in vec3 Position;
in vec2 UV0;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
out vec4 projected;
out vec2 uv;
void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    projected = projection_from_position(gl_Position);
    uv = UV0;
}
