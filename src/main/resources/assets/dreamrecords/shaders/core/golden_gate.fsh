#version 150
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform float GameTime;
in vec4 projected;
in vec2 uv;
out vec4 fragColor;
void main() {
    vec2 p = projected.xy / projected.w;
    vec3 color = vec3(.053,.029,.012) + texture(Sampler0, p).rrr * vec3(.24,.13,.035);
    for (int i = 1; i <= 12; ++i) {
        float n = float(i);
        float a = n*n*1.37;
        mat2 rot = mat2(cos(a),sin(a),-sin(a),cos(a));
        vec2 layer = rot * (p*(2.4+n*.53) + vec2(.29*n, GameTime*(1.2+n*.34)));
        // Project successive layers to different depths as the observer moves.
        layer += vec2(1.7/n, .8/n) / max(.1, projected.w);
        vec3 stars = texture(Sampler1, layer).rgb;
        color += max(max(stars.r, stars.g), stars.b) * mix(vec3(.18,.077,.012),vec3(.88,.59,.19),n/12.0);
    }
    // Each bank has a hot inner lip fading into amber over the star field.
    float edge = min(uv.x, 1.0 - uv.x);
    float glint = .85 + .15 * sin(uv.y * 12.0 - GameTime * 5200.0);
    color += vec3(.90, .31, .025) * exp(-edge * 28.0);
    color += vec3(1.70, 1.28, .58) * glint * exp(-edge * 145.0);
    fragColor = vec4(color,1.0);
}
