uniform sampler2D uCurves;
uniform vec3 uWhiteBalanceGain;
uniform mat3 uPrimaryMatrix;
uniform float uExposureGain;
uniform float uMonoAmount;
uniform vec3 uMonoWeights;
uniform vec4 uToneA;
uniform vec4 uToneB;
uniform vec4 uDetail;
uniform vec2 uChroma;
uniform vec3 uMixerBands[8];
uniform float uMixerActive;
uniform vec3 uGradeShadows;
uniform vec3 uGradeMidtones;
uniform vec3 uGradeHighlights;
uniform float uGradeBalance;

const float MIDDLE_GREY = 0.46;
const float BAND_HUES[8] = float[8](0.0, 30.0, 60.0, 120.0, 180.0, 225.0, 270.0, 315.0);

vec3 decodeSrgb(vec3 c) {
    return mix(c / 12.92, pow((c + 0.055) / 1.055, vec3(2.4)), step(0.04045, c));
}

vec3 encodeSrgb(vec3 c) {
    c = max(c, 0.0);
    return mix(c * 12.92, 1.055 * pow(c, vec3(1.0 / 2.4)) - 0.055, step(0.0031308, c));
}

vec3 developLinear(vec3 encoded) {
    vec3 lin = decodeSrgb(encoded);
    lin = max(uPrimaryMatrix * lin, 0.0) * uWhiteBalanceGain;
    if (uExposureGain < 1.0) {
        vec3 brightest = smoothstep(0.55, 1.0, lin);
        lin *= mix(vec3(uExposureGain), vec3(pow(uExposureGain, 0.35)), brightest);
    } else {
        lin *= uExposureGain;
    }
    float mono = dot(lin, uMonoWeights);
    lin = mix(lin, vec3(mono), uMonoAmount);
    return encodeSrgb(lin);
}

float toneZones(float y, float base, float sourceY) {
    float highlightWeight = smoothstep(0.32, 0.92, base) * (1.0 - 0.9 * smoothstep(0.9, 1.0, sourceY));
    float shadowWeight = 1.0 - smoothstep(0.04, 0.55, base);
    y *= exp2(uToneA.y * highlightWeight + uToneA.z * shadowWeight);
    y += uToneA.w * 0.22 * smoothstep(0.45, 1.0, y);
    y += uToneB.x * 0.10 * (1.0 - smoothstep(0.0, 0.35, y));
    return max(y, 0.0);
}

vec3 scaleLuma(vec3 c, float from, float to) {
    vec3 scaled = c * (to / max(from, 1e-3));
    vec3 shifted = c + (to - from);
    return mix(shifted, scaled, smoothstep(0.0, 0.08, from));
}

vec3 shoulder(vec3 c, float knee) {
    float room = max(1.0 - knee, 1e-3);
    vec3 over = max(c - knee, 0.0);
    return min(c, vec3(knee)) + room * (1.0 - exp(-over / room));
}

float contrastCurve(float x, float slope) {
    x = clamp(x, 0.0, 1.0);
    if (x < MIDDLE_GREY) return MIDDLE_GREY * pow(x / MIDDLE_GREY, slope);
    return 1.0 - (1.0 - MIDDLE_GREY) * pow((1.0 - x) / (1.0 - MIDDLE_GREY), slope);
}

vec3 applyCurves(vec3 c) {
    vec3 at = clamp(c, 0.0, 1.0) * (255.0 / 256.0) + 0.5 / 256.0;
    return vec3(
        texture(uCurves, vec2(at.r, 0.5)).r,
        texture(uCurves, vec2(at.g, 0.5)).g,
        texture(uCurves, vec2(at.b, 0.5)).b
    );
}

vec3 mixerFor(float hueDegrees) {
    vec3 total = vec3(0.0);
    for (int i = 0; i < 8; i++) {
        float center = BAND_HUES[i];
        float previous = BAND_HUES[(i + 7) % 8];
        float next = BAND_HUES[(i + 1) % 8];
        float d = hueDegrees - center;
        d -= 360.0 * floor((d + 180.0) / 360.0);
        float width = d < 0.0 ? mod(center - previous + 360.0, 360.0) : mod(next - center + 360.0, 360.0);
        total += max(0.0, 1.0 - abs(d) / max(width, 1.0)) * uMixerBands[i];
    }
    return total;
}

vec3 applyMixer(vec3 c) {
    vec3 hsv = rgb2hsv(clamp(c, 0.0, 1.0));
    float colorful = smoothstep(0.03, 0.25, hsv.y);
    vec3 shift = mixerFor(hsv.x * 360.0) * colorful;
    hsv.x = fract(hsv.x + shift.x / 360.0);
    hsv.y = clamp(hsv.y * (1.0 + shift.y), 0.0, 1.0);
    return hsv2rgb(hsv) * exp2(shift.z);
}

vec3 applyGrade(vec3 c) {
    float y = luma(c);
    float pivot = 0.5 + uGradeBalance * 0.3;
    float shadowWeight = 1.0 - smoothstep(0.0, pivot + 0.3, y);
    float highlightWeight = smoothstep(pivot - 0.3, 1.0, y);
    float midWeight = clamp(1.0 - abs(y - pivot) * 2.0, 0.0, 1.0);
    return c + uGradeShadows * shadowWeight + uGradeMidtones * midWeight + uGradeHighlights * highlightWeight;
}

vec3 applyVibrance(vec3 c, float vibrance, float saturation) {
    float y = luma(c);
    float current = max(c.r, max(c.g, c.b)) - min(c.r, min(c.g, c.b));
    float hue = rgb2hsv(clamp(c, 0.0, 1.0)).x;
    float skin = smoothstep(0.03, 0.08, hue) * (1.0 - smoothstep(0.10, 0.14, hue));
    float boost = vibrance >= 0.0
        ? 1.0 + vibrance * (1.0 - current) * (1.0 - 0.5 * skin) * 1.1
        : 1.0 + vibrance * (0.5 + current * 0.5);
    return mix(vec3(y), c, max(boost * saturation, 0.0));
}

vec3 removeHaze(vec3 c, vec3 wide, float amount) {
    if (amount > 0.0) {
        float dark = min(wide.r, min(wide.g, wide.b));
        float haze = clamp(dark * amount * 0.85, 0.0, 0.8);
        c = (c - haze) / (1.0 - haze);
        return mix(vec3(luma(c)), c, 1.0 + amount * 0.2);
    }
    float fog = -amount;
    vec3 veil = vec3(0.80, 0.82, 0.85);
    return mix(c, veil, fog * 0.45);
}

void main() {
    vec2 uv = vTexCoord;
    vec3 photo = src(uv);
    if (uDetail.w > 0.0) photo = mix(photo, bilateral(uv, 2.5, 0.10), uDetail.w);

    vec3 localPhoto = blur(uv, 18.0);
    vec3 c = developLinear(photo);
    vec3 local = developLinear(localPhoto);
    float y0 = luma(c);
    float yLocal = luma(local);
    float y1 = toneZones(y0, mix(y0, yLocal, 0.4), luma(photo));
    c = scaleLuma(c, y0, y1);

    if (uDetail.x != 0.0) {
        float yLocalToned = toneZones(yLocal, yLocal, luma(localPhoto));
        float midtones = 1.0 - pow(abs(clamp(y1, 0.0, 1.0) * 2.0 - 1.0), 2.0);
        float y2 = max(y1 + uDetail.x * (y1 - yLocalToned) * (0.35 + 0.65 * midtones), 0.0);
        c = scaleLuma(c, y1, y2);
    }

    c = clamp(shoulder(c, uToneB.y), 0.0, 1.0);

    if (uDetail.y != 0.0) {
        vec3 wide = developLinear(blur(uv, 60.0));
        c = clamp(removeHaze(c, wide, uDetail.y), 0.0, 1.0);
    }

    c = vec3(contrastCurve(c.r, uToneA.x), contrastCurve(c.g, uToneA.x), contrastCurve(c.b, uToneA.x));
    c = applyCurves(c);
    if (uMixerActive > 0.5) c = applyMixer(c);
    c = applyGrade(c);
    c = applyVibrance(c, uChroma.x, uChroma.y);

    if (uDetail.z > 0.0) {
        vec2 d = px();
        float center = luma(srcAt(uv, 1.0));
        float around = luma(srcAt(uv + vec2(d.x, 0.0), 1.0)) + luma(srcAt(uv - vec2(d.x, 0.0), 1.0))
            + luma(srcAt(uv + vec2(0.0, d.y), 1.0)) + luma(srcAt(uv - vec2(0.0, d.y), 1.0));
        c += (center - around * 0.25) * uDetail.z * 1.6;
    }

    c = uToneB.z + (1.0 - uToneB.z) * clamp(c, 0.0, 1.0);
    fragColor = vec4(clamp(c, 0.0, 1.0), 1.0);
}
