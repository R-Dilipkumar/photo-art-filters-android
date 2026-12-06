uniform vec2 uCanvasSize;
uniform vec4 uWindowRect;
uniform vec4 uCardRect;
uniform vec4 uFrameShape;
uniform vec3 uPaper;
uniform vec3 uBackground;
uniform vec4 uCrop;
uniform vec4 uCropRotation;
uniform vec4 uGrain;
uniform vec4 uGlow;
uniform vec2 uVignette;
uniform vec4 uLeak;
uniform vec3 uLeakInner;
uniform vec3 uLeakOuter;
uniform vec4 uLens;
uniform vec2 uProcess;
uniform vec4 uStamp;
uniform vec3 uStampColor;
uniform float uStampChars[9];

const int FRAME_INSTANT = 1;
const int FRAME_INSTANT_WIDE = 4;
const int FRAME_PEEL_APART = 5;
const int FRAME_FILM_STRIP = 6;
const int FRAME_BLACK_EDGE = 7;
const int FRAME_WHITE_BORDER = 8;
const int FRAME_RETRO_PRINT = 9;
const int FRAME_DECKLE = 10;
const int FRAME_SLIDE = 11;
const int FRAME_CINEMA = 12;
const int FRAME_SUPER8 = 13;

const int SEGMENTS[13] = int[13](0x3F, 0x06, 0x5B, 0x4F, 0x66, 0x6D, 0x7D, 0x07, 0x7F, 0x6F, 0x00, 0x00, 0x77);

float boxDistance(vec2 p, vec2 center, vec2 halfSize, float radius) {
    vec2 d = abs(p - center) - halfSize + radius;
    return length(max(d, 0.0)) + min(max(d.x, d.y), 0.0) - radius;
}

float capsuleDistance(vec2 p, vec2 a, vec2 b) {
    vec2 pa = p - a;
    vec2 ba = b - a;
    float h = clamp(dot(pa, ba) / dot(ba, ba), 0.0, 1.0);
    return length(pa - ba * h);
}

float glyphDistance(vec2 p, int code) {
    p.x -= (1.0 - p.y) * 0.12;
    if (code == 11) return capsuleDistance(p, vec2(0.16, 0.02), vec2(0.10, 0.22));
    if (code == 10 || code < 0 || code > 12) return 10.0;
    int mask = SEGMENTS[code];
    float d = 10.0;
    if ((mask & 1) != 0) d = min(d, capsuleDistance(p, vec2(0.10, 0.0), vec2(0.50, 0.0)));
    if ((mask & 2) != 0) d = min(d, capsuleDistance(p, vec2(0.60, 0.08), vec2(0.60, 0.44)));
    if ((mask & 4) != 0) d = min(d, capsuleDistance(p, vec2(0.60, 0.56), vec2(0.60, 0.92)));
    if ((mask & 8) != 0) d = min(d, capsuleDistance(p, vec2(0.10, 1.0), vec2(0.50, 1.0)));
    if ((mask & 16) != 0) d = min(d, capsuleDistance(p, vec2(0.0, 0.56), vec2(0.0, 0.92)));
    if ((mask & 32) != 0) d = min(d, capsuleDistance(p, vec2(0.0, 0.08), vec2(0.0, 0.44)));
    if ((mask & 64) != 0) d = min(d, capsuleDistance(p, vec2(0.10, 0.5), vec2(0.50, 0.5)));
    return d;
}

float advanceOf(int code) {
    if (code == 11) return 0.38;
    if (code == 10) return 0.42;
    return 0.86;
}

float textDistance(vec2 p, float chars[9], int count) {
    float d = 10.0;
    float x = 0.0;
    for (int i = 0; i < 9; i++) {
        if (i >= count) break;
        int code = int(chars[i] + 0.5);
        d = min(d, glyphDistance(p - vec2(x, 0.0), code));
        x += advanceOf(code);
    }
    return d;
}

float textWidth(float chars[9], int count) {
    float x = 0.0;
    for (int i = 0; i < 9; i++) {
        if (i >= count) break;
        x += advanceOf(int(chars[i] + 0.5));
    }
    return x - 0.26;
}

vec2 photoUv(vec2 q) {
    vec2 local = q * uCrop.zw;
    vec2 turned = vec2(
        local.x * uCropRotation.x - local.y * uCropRotation.y,
        local.x * uCropRotation.y + local.y * uCropRotation.x
    ) / uCropRotation.z;
    return (uCrop.xy + turned) / uResolution;
}

float brightAround(vec2 uv, float radius, float threshold) {
    float total = 2.0 * smoothstep(threshold, 1.0, luma(srcAt(uv, radius * 0.5)));
    for (int i = 0; i < 8; i++) {
        float a = float(i) * TAU / 8.0;
        vec2 offset = vec2(cos(a), sin(a)) * px() * radius;
        total += smoothstep(threshold, 1.0, luma(srcAt(uv + offset, radius * 0.5)));
    }
    return total / 10.0;
}

vec3 lensSample(vec2 uv, vec2 q) {
    float corner = dot(q, q) * 0.5;
    float softness = uLens.y * corner * 10.0;
    vec2 shift = (uv - photoUv(vec2(0.0))) * uLens.x * 0.025 * corner;
    if (uLens.x <= 0.0 && softness < 0.3) return src(uv);
    if (softness < 0.3) {
        return vec3(src(uv + shift).r, src(uv).g, src(uv - shift).b);
    }
    vec3 base = blur(uv, softness);
    if (uLens.x <= 0.0) return base;
    return vec3(blur(uv + shift, softness).r, base.g, blur(uv - shift, softness).b);
}

vec3 applyDigicam(vec3 c, vec2 uv, float amount) {
    vec3 soft = blur(uv, 1.6);
    c += (c - soft) * amount * 1.3;
    float bright = brightAround(uv, 3.0, 0.88);
    float fringe = bright * (1.0 - smoothstep(0.55, 0.95, luma(c)));
    c = mix(c, vec3(0.55, 0.22, 0.85), fringe * amount * 0.55);
    vec2 block = (floor(toPx(uv) / 8.0) + 0.5) * 8.0;
    vec3 blockColor = srcAt(toUv(block), 8.0);
    float y = luma(c);
    vec3 chroma = mix(c - y, blockColor - luma(blockColor), amount * 0.35);
    return y + chroma;
}

vec3 applyCamcorder(vec3 c, vec2 uv, vec2 p, float amount) {
    vec2 d = px();
    vec3 bleed = (srcAt(uv + vec2(d.x * 2.0, 0.0), 2.0) + srcAt(uv + vec2(d.x * 4.0, 0.0), 3.0)
        + srcAt(uv + vec2(d.x * 6.0, 0.0), 4.0)) / 3.0;
    float y = luma(c);
    vec3 chroma = mix(c - y, bleed - luma(bleed), amount * 0.8);
    float soft = luma(srcAt(uv - vec2(d.x * 1.5, 0.0), 1.5));
    y += (y - soft) * amount * 0.8;
    c = y + chroma * (1.0 - amount * 0.15);
    c *= 1.0 - stripe(p.y / 3.0, 0.5) * amount * 0.12;
    float band = smoothstep(0.985, 1.0, vnoise(vec2(p.y * 0.08, 3.0))) * amount;
    c += (hash12(floor(p * vec2(0.5, 1.0))) - 0.5) * band * 0.5;
    return c;
}

vec3 applyGlow(vec3 c, vec2 uv) {
    if (uGlow.x > 0.0) {
        float near = brightAround(uv, 7.0, 0.62);
        float far = brightAround(uv, 22.0, 0.62);
        float halo = near * 0.6 + far * 0.55;
        c += vec3(1.0, 0.30, 0.12) * halo * uGlow.x * 0.9;
    }
    if (uGlow.y > 0.0) {
        vec3 wide = blur(uv, 24.0);
        float bright = brightAround(uv, 18.0, 0.5);
        c = screen(c, wide * bright * uGlow.y * 0.85);
        c = mix(c, wide, uGlow.y * 0.12);
    }
    return c;
}

vec3 applyFlash(vec3 c, vec2 q, float aspectRatio) {
    float amount = uLens.z;
    vec2 qa = vec2(q.x * aspectRatio, q.y) / max(aspectRatio, 1.0);
    float d = length(qa - vec2(0.0, -0.1));
    float reach = 1.0 - smoothstep(0.12, 1.15, d);
    float gain = mix(1.0 - 0.6 * amount, 1.0 + 0.55 * amount, reach);
    vec3 lit = c * gain + vec3(0.015, 0.02, 0.035) * amount * reach;
    return mix(lit, vec3(luma(lit)), 0.12 * amount * reach);
}

vec3 applyLeak(vec3 c, vec2 q, vec2 p) {
    vec2 dir = vec2(cos(uLeak.y), sin(uLeak.y));
    float along = dot(q, dir) * 0.5 + 0.5 + (fbm(p * 0.003) - 0.5) * 0.35;
    float leak = smoothstep(0.45, 1.05, along) * uLeak.x;
    vec3 tint = mix(uLeakInner, uLeakOuter, smoothstep(0.7, 1.05, along));
    return screen(c, tint * leak * 1.1);
}

vec3 applyVignette(vec3 c, vec2 q) {
    float r = length(q) * 0.7071;
    float inner = 0.36 - uVignette.y * 0.26;
    float mask = smoothstep(inner, 1.02, r);
    if (uVignette.x < 0.0) return c * (1.0 + uVignette.x * mask * 0.95);
    return mix(c, vec3(1.0), uVignette.x * mask * 0.85);
}

vec3 applyDust(vec3 c, vec2 p, vec2 sizePx) {
    float amount = uLens.w;
    float scratch = 0.0;
    for (int i = 0; i < 3; i++) {
        float fi = float(i);
        float x0 = hash12(vec2(fi, 7.0)) * sizePx.x;
        float wobble = sin(p.y * 0.013 + fi * 2.0) * 4.0;
        float visible = step(0.4, vnoise(vec2(p.y * 0.015, fi * 9.0)));
        scratch += (1.0 - smoothstep(0.3, 1.3, abs(p.x - x0 - wobble))) * visible;
    }
    c = mix(c, vec3(0.92), clamp(scratch, 0.0, 1.0) * amount * 0.45);
    vec2 grid = p / 7.0;
    vec2 id = floor(grid);
    vec2 f = fract(grid) - 0.5;
    float radius = mix(0.08, 0.32, hash12(id + 5.7));
    float speck = (1.0 - smoothstep(radius - 0.06, radius + 0.06, length(f))) * step(0.993, hash12(id + 3.1));
    vec3 speckColor = hash12(id + 9.7) > 0.5 ? vec3(0.95) : vec3(0.05);
    return mix(c, speckColor, speck * amount * 0.85);
}

vec3 applyGrain(vec3 c, vec2 p) {
    float amount = uGrain.x;
    if (amount <= 0.0) return c;
    vec2 cell = p / uGrain.y;
    float mono = (vnoise(cell) + vnoise(cell * 1.93 + 17.3) * 0.7 + (hash12(floor(cell * 1.6)) - 0.5) * 0.5 - 0.85) * 1.6;
    vec3 colored = (vec3(vnoise(cell + 31.7), vnoise(cell * 1.11 + 71.3), vnoise(cell * 0.93 + 113.9)) - 0.5) * 2.0;
    float y = clamp(luma(c), 0.0, 1.0);
    float response = 0.25 + 0.75 * pow(clamp(4.0 * y * (1.0 - y), 0.0, 1.0), 0.6);
    float shadowBoost = 1.0 + uGrain.z * (1.0 - smoothstep(0.0, 0.45, y)) * 1.5;
    return c + mix(vec3(mono), colored, uGrain.z) * amount * response * shadowBoost;
}

vec3 applyStamp(vec3 c, vec2 canvasPx, vec2 windowSize) {
    float height = min(windowSize.x, windowSize.y) * 0.045;
    float margin = min(windowSize.x, windowSize.y) * 0.05;
    float width = textWidth(uStampChars, 9) * height;
    vec2 origin = vec2(uWindowRect.z - margin - width, uWindowRect.w - margin - height);
    vec2 p = (canvasPx - origin) / height;
    if (p.x < -0.6 || p.y < -0.6 || p.x > width / height + 0.6 || p.y > 1.6) return c;
    float d = textDistance(p, uStampChars, 9);
    float aa = 1.0 / height;
    float core = 1.0 - smoothstep(0.075 - aa, 0.075 + aa, d);
    if (uStamp.y > 0.5) {
        float glow = exp(-max(d - 0.06, 0.0) / 0.11) * 0.55;
        vec3 hot = mix(uStampColor, vec3(1.0, 0.95, 0.75), 0.45);
        c = screen(c, uStampColor * glow);
        return mix(c, hot, core);
    }
    float shadowDistance = textDistance(p - vec2(0.06, 0.06), uStampChars, 9);
    float shadow = 1.0 - smoothstep(0.08 - aa, 0.16 + aa, shadowDistance);
    c = mix(c, vec3(0.05), shadow * 0.6);
    return mix(c, uStampColor, core);
}

vec3 renderPhoto(vec2 canvasPx, vec2 q, vec2 windowSize) {
    vec2 uv = photoUv(q);
    vec2 p = (canvasPx - uWindowRect.xy) / uScale;
    vec3 c = lensSample(uv, q);
    if (uProcess.x > 0.0) c = applyDigicam(c, uv, uProcess.x);
    if (uProcess.y > 0.0) c = applyCamcorder(c, uv, p, uProcess.y);
    c = applyGlow(c, uv);
    if (uLens.z > 0.0) c = applyFlash(c, q, windowSize.x / windowSize.y);
    if (uLeak.x > 0.0) c = applyLeak(c, q, p);
    if (uVignette.x != 0.0) c = applyVignette(c, q);
    if (uLens.w > 0.0) c = applyDust(c, p, windowSize / uScale);
    c = applyGrain(clamp(c, 0.0, 1.0), p);
    return clamp(c, 0.0, 1.0);
}

vec3 paperColor(vec2 canvasPx) {
    vec2 p = canvasPx / uScale;
    float fiber = 0.6 * vnoise(p * 0.35) + 0.4 * vnoise(p * 0.08);
    return uPaper * (0.975 + 0.035 * fiber);
}

vec3 filmStrip(vec2 canvasPx, vec2 windowSize) {
    vec3 base = vec3(0.045, 0.038, 0.032);
    bool vertical = uFrameShape.w > 0.5;
    vec2 p = vertical ? canvasPx.yx : canvasPx;
    vec2 canvas = vertical ? uCanvasSize.yx : uCanvasSize;
    float unit = vertical ? windowSize.y / 36.0 : windowSize.x / 36.0;
    float pitch = 4.75 * unit;
    float along = mod(p.x - 1.2 * unit, pitch) - pitch * 0.5;
    vec2 holeHalf = vec2(1.0, 0.7) * unit;
    float holeRadius = 0.3 * unit;
    float topHole = boxDistance(vec2(along, p.y), vec2(0.0, 2.6 * unit), holeHalf, holeRadius);
    float bottomHole = boxDistance(vec2(along, p.y), vec2(0.0, canvas.y - 2.6 * unit), holeHalf, holeRadius);
    float hole = 1.0 - smoothstep(-0.7, 0.7, min(topHole, bottomHole));
    vec3 color = mix(base, vec3(0.93, 0.91, 0.86), hole);
    float textHeight = 0.9 * unit;
    vec2 textOrigin = vec2(canvas.x * 0.28, canvas.y - 1.15 * unit);
    vec2 tp = (p - textOrigin) / textHeight;
    float marks[9] = float[9](2.0, 4.0, 10.0, 10.0, 2.0, 4.0, 12.0, 10.0, 10.0);
    if (tp.y > -0.5 && tp.y < 1.5 && tp.x > -0.5 && tp.x < 8.0) {
        float d = textDistance(tp, marks, 7);
        float ink = 1.0 - smoothstep(0.07, 0.13, d);
        color = mix(color, vec3(0.92, 0.62, 0.22), ink * 0.85);
    }
    return color;
}

vec3 slideMount(vec2 canvasPx, float windowDistance) {
    vec3 mount = paperColor(canvasPx);
    float rim = 1.0 - smoothstep(0.0, 0.025 * min(uCanvasSize.x, uCanvasSize.y), windowDistance);
    mount *= 1.0 - rim * 0.18;
    float edge = boxDistance(canvasPx, uCanvasSize * 0.5, uCanvasSize * 0.5, 0.06 * uCanvasSize.x);
    float outer = smoothstep(-0.012 * uCanvasSize.x, 0.0, edge);
    return mix(mount, mount * 0.82, outer);
}

void main() {
    vec2 canvasPx = vTexCoord * uCanvasSize;
    int frame = int(uFrameShape.x + 0.5);
    vec2 windowSize = uWindowRect.zw - uWindowRect.xy;
    vec2 windowCenter = (uWindowRect.xy + uWindowRect.zw) * 0.5;
    vec2 q = (canvasPx - windowCenter) / (windowSize * 0.5);
    float shortSide = min(windowSize.x, windowSize.y);

    vec4 maskRect = uWindowRect;
    if (maskRect.x <= 0.5) maskRect.x -= 4.0;
    if (maskRect.y <= 0.5) maskRect.y -= 4.0;
    if (maskRect.z >= uCanvasSize.x - 0.5) maskRect.z += 4.0;
    if (maskRect.w >= uCanvasSize.y - 0.5) maskRect.w += 4.0;
    float windowDistance = boxDistance(
        canvasPx, (maskRect.xy + maskRect.zw) * 0.5, (maskRect.zw - maskRect.xy) * 0.5, uFrameShape.y
    );
    if (frame == FRAME_BLACK_EDGE) {
        windowDistance += (fbm(canvasPx / uScale * 0.05) - 0.35) * shortSide * 0.018;
    }
    float edgeSoftness = frame == FRAME_SUPER8 ? shortSide * 0.012 : 0.7;
    float windowMask = 1.0 - smoothstep(-edgeSoftness, edgeSoftness, windowDistance);

    vec3 frameColor = vec3(0.0);
    if ((frame >= FRAME_INSTANT && frame <= FRAME_INSTANT_WIDE) || frame == FRAME_PEEL_APART || frame == FRAME_WHITE_BORDER) {
        frameColor = paperColor(canvasPx);
        float lip = exp(-max(windowDistance, 0.0) / (0.006 * shortSide));
        frameColor *= 1.0 - lip * 0.10;
    } else if (frame == FRAME_FILM_STRIP) {
        frameColor = filmStrip(canvasPx, windowSize);
    } else if (frame == FRAME_BLACK_EDGE || frame == FRAME_CINEMA || frame == FRAME_SUPER8) {
        frameColor = vec3(0.02);
    } else if (frame == FRAME_RETRO_PRINT || frame == FRAME_DECKLE) {
        frameColor = paperColor(canvasPx);
    } else if (frame == FRAME_SLIDE) {
        frameColor = slideMount(canvasPx, windowDistance);
    }

    if (uFrameShape.z > 0.0 || frame == FRAME_RETRO_PRINT || frame == FRAME_DECKLE) {
        vec2 cardCenter = (uCardRect.xy + uCardRect.zw) * 0.5;
        vec2 cardHalf = (uCardRect.zw - uCardRect.xy) * 0.5;
        float cardDistance = boxDistance(canvasPx, cardCenter, cardHalf, uFrameShape.z);
        if (frame == FRAME_DECKLE) {
            vec2 inside = cardHalf - abs(canvasPx - cardCenter);
            float along = inside.x < inside.y ? canvasPx.y : canvasPx.x;
            float period = shortSide * 0.045;
            cardDistance += shortSide * 0.012 * (1.0 - abs(sin(along * PI / period)));
        }
        float cardMask = 1.0 - smoothstep(-0.7, 0.7, cardDistance);
        float shadow = (1.0 - smoothstep(0.0, shortSide * 0.03, cardDistance)) * 0.45;
        vec3 outside = uBackground * (1.0 - shadow);
        frameColor = mix(outside, frameColor, cardMask);
    }

    vec3 color = frameColor;
    if (windowMask > 0.0) {
        vec3 photo = renderPhoto(canvasPx, q, windowSize);
        float inside = max(-windowDistance, 0.0);
        if (frame == FRAME_PEEL_APART) {
            float noise = fbm(canvasPx / uScale * 0.03);
            float reach = shortSide * (0.012 + 0.03 * noise * noise);
            float goo = 1.0 - smoothstep(reach * 0.6, reach, inside);
            vec3 chemical = mix(vec3(0.05, 0.04, 0.035), vec3(0.32, 0.2, 0.11), vnoise(canvasPx / uScale * 0.08));
            photo = mix(photo, chemical, goo * 0.92);
        } else if (frame >= FRAME_INSTANT && frame <= FRAME_INSTANT_WIDE) {
            photo *= 1.0 - (1.0 - smoothstep(0.0, 0.012 * shortSide, inside)) * 0.12;
        } else if (frame == FRAME_BLACK_EDGE) {
            photo = mix(photo, photo * 1.18 + 0.04, (1.0 - smoothstep(0.0, 0.03 * shortSide, inside)) * 0.5);
        }
        if (uStamp.x > 0.5) photo = applyStamp(photo, canvasPx, windowSize);
        color = mix(frameColor, photo, windowMask);
    }
    fragColor = vec4(clamp(color, 0.0, 1.0), 1.0);
}
