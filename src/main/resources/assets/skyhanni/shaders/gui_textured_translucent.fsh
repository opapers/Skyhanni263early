//? if >= 26.3 {
/*#version 330
#extension GL_ARB_separate_shader_objects : require
*///?} else {
#version 150
//?}

uniform sampler2D Sampler0;

//? if >= 26.3 {
/*layout(location = 0) in vec2 texCoord;
layout(location = 1) in vec4 vertexColor;
*///?} else {
in vec2 texCoord;
in vec4 vertexColor;
//?}

//? if >= 26.3 {
/*layout(location = 0) out vec4 fragColor;
*///?} else {
out vec4 fragColor;
//?}

void main() {
    fragColor = texture(Sampler0, texCoord) * vertexColor;
}
