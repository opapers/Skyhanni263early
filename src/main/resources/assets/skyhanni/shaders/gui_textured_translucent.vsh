//? if >= 26.3 {
/*#version 330
#extension GL_ARB_separate_shader_objects : require
*///?} else {
#version 150
//?}

//? if >= 26.3 {
/*layout(location = 0) in vec3 Position;
layout(location = 1) in vec2 UV0;
layout(location = 2) in vec4 Color;
*///?} else {
in vec3 Position;
in vec2 UV0;
in vec4 Color;
//?}

//? if >= 26.3 {
/*#include <minecraft:dynamictransforms.glsl>
#include <minecraft:projection.glsl>
*///?} else {
#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>
//?}

//? if >= 26.3 {
/*layout(location = 0) out vec2 texCoord;
layout(location = 1) out vec4 vertexColor;
*///?} else {
out vec2 texCoord;
out vec4 vertexColor;
//?}

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    texCoord = UV0;
    vertexColor = Color;
}
