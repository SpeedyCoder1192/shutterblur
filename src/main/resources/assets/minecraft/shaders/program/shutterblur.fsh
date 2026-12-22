#version 150

uniform sampler2D DiffuseSampler;
uniform sampler2D DepthSampler;

uniform mat4 ToLastFrame;
uniform mat4 ToWorld;
uniform vec4 BodyMin; // w is 1 when your own body or mount is on screen
uniform vec4 BodyMax;
uniform vec4 Amount; // x: part of the frame's movement to smear, y: speed blur

in vec2 texCoord;
out vec4 fragColor;

const float LONGEST = 0.15;
const float MOST_SAMPLES = 16.0;

vec4 clipPos(vec2 uv) {
    float depth = textureLod(DepthSampler, uv, 0.0).r;
    return vec4(vec3(uv, depth) * 2.0 - 1.0, 1.0);
}

// The camera follows these around, so they don't move on screen the way the world does.
bool isBody(vec4 clip) {
    if (BodyMin.w < 0.5) {
        return false;
    }
    vec4 world = ToWorld * clip;
    vec3 pos = world.xyz / world.w;
    return all(greaterThan(pos, BodyMin.xyz)) && all(lessThan(pos, BodyMax.xyz));
}

void main() {
    vec4 here = clipPos(texCoord);
    // the horizon has no alpha, and the blit after this blends
    vec4 color = vec4(textureLod(DiffuseSampler, texCoord, 0.0).rgb, 1.0);
    if (isBody(here)) {
        fragColor = color;
        return;
    }

    vec4 before = ToLastFrame * here;
    vec2 smear = before.w > 0.0 ? (texCoord - (before.xy / before.w * 0.5 + 0.5)) * Amount.x : vec2(0.0);
    vec2 fromCenter = texCoord - 0.5;
    smear += fromCenter * dot(fromCenter, fromCenter) * Amount.y;
    smear *= min(1.0, LONGEST / max(length(smear), 1e-6));

    float pixels = length(smear * vec2(textureSize(DiffuseSampler, 0)));
    if (pixels < 0.5) {
        fragColor = color;
        return;
    }

    float samples = clamp(ceil(pixels / 3.0), 3.0, MOST_SAMPLES);
    // shift each pixel's samples a little so long smears don't show steps
    float shift = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
    vec3 sum = color.rgb;
    float count = 1.0;
    for (float i = 0.0; i < samples; i += 1.0) {
        vec2 uv = texCoord + smear * ((i + shift) / samples - 0.5);
        if (uv != clamp(uv, 0.0, 1.0) || (BodyMin.w > 0.5 && isBody(clipPos(uv)))) {
            continue;
        }
        sum += textureLod(DiffuseSampler, uv, 0.0).rgb;
        count += 1.0;
    }
    fragColor = vec4(sum / count, color.a);
}
