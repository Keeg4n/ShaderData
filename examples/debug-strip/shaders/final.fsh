#version 120
uniform sampler2D gcolor;
varying vec2 uv;
uniform float d0;
uniform float d1;
uniform float d2;
uniform float d3;
uniform float d4;
uniform float d5;
uniform float d6;
uniform float d7;
uniform float d8;
uniform float d9;
uniform float d10;
uniform float d11;
uniform float d12;
uniform float d13;
uniform float d14;
uniform float d15;
float cell(float n) {
if (n < 0.5) return d0;
if (n < 1.5) return d1;
if (n < 2.5) return d2;
if (n < 3.5) return d3;
if (n < 4.5) return d4;
if (n < 5.5) return d5;
if (n < 6.5) return d6;
if (n < 7.5) return d7;
if (n < 8.5) return d8;
if (n < 9.5) return d9;
if (n < 10.5) return d10;
if (n < 11.5) return d11;
if (n < 12.5) return d12;
if (n < 13.5) return d13;
if (n < 14.5) return d14;
if (n < 15.5) return d15;
return 0.0; }
void main() { vec3 c = texture2D(gcolor, uv).rgb; if (uv.y > 0.45 && uv.y < 0.5) c = vec3(clamp(cell(floor(uv.x * 16.0)), 0.0, 10.0) / 10.0); gl_FragColor = vec4(c, 1.0); }
