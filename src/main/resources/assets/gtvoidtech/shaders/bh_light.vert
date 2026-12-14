#version 120

varying vec2 v_UV;

void main() {
    v_UV = gl_MultiTexCoord0.xy;
    gl_Position = gl_Vertex;
}
