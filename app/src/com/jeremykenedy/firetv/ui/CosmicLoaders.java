package com.jeremykenedy.firetv.ui;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;

/** Small light fields drawn from cached, shaded particle sprites. */
final class CosmicLoaders {
    static final String[] NAMES = {
        "Spiral Galaxy", "Warp Drive", "Celestial Orbits", "Comet Passage", "Nebula Drift",
        "Binary Stars", "Aurora Veil", "Pulsar Beacon", "Event Horizon", "Supernova Bloom"
    };
    private static final float TAU = 6.2831853f;
    private static final int BLUE = 0, TEAL = 1, GOLD = 2, VIOLET = 3, WHITE = 4;
    private final Paint[] glow = new Paint[5];
    private final Paint core = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dark = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hole = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path boundary = new Path();
    private final float[] seed = new float[96], radius = new float[96], sparkle = new float[96];
    private int accent;

    CosmicLoaders() {
        int[] colors = {0xff508aff, 0xff38edd8, 0xffffbb5e, 0xffb77aff, 0xffd5efff};
        for (int i = 0; i < glow.length; i++) {
            int rgb = colors[i] & 0x00ffffff;
            Paint paint = glow[i] = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setShader(new RadialGradient(0, 0, 1,
                    new int[] {0xe6ffffff, 0xc0000000 | rgb, 0x40000000 | rgb, rgb},
                    new float[] {0, .15f, .45f, 1}, Shader.TileMode.CLAMP));
        }
        dark.setColor(0xff050b1a);
        hole.setShader(new RadialGradient(0, 0, 1,
                new int[] {0xff02040d, 0xff02040d, 0xd8050918, 0x00050918},
                new float[] {0, .68f, .84f, 1}, Shader.TileMode.CLAMP));
        stroke.setStrokeCap(Paint.Cap.ROUND);
        boundary.addCircle(0, 0, 94, Path.Direction.CW);
        for (int i = 0; i < seed.length; i++) {
            seed[i] = fraction((i + 1) * .618033989f);
            radius[i] = fraction((i + 3) * .754877666f);
            sparkle[i] = fraction((i + 7) * .569840296f);
        }
    }

    void draw(Canvas canvas, int index, float phase, int color) {
        if (!Float.isFinite(phase)) phase = 0;
        phase = fraction(phase);
        accent = color | 0xff000000;
        int save = canvas.save();
        canvas.clipPath(boundary);
        canvas.drawCircle(0, 0, 94, dark);
        dust(canvas, phase);
        switch (index) {
            case 0: galaxy(canvas, phase); break;
            case 1: warp(canvas, phase); break;
            case 2: orbits(canvas, phase); break;
            case 3: comet(canvas, phase); break;
            case 4: nebula(canvas, phase); break;
            case 5: binary(canvas, phase); break;
            case 6: aurora(canvas, phase); break;
            case 7: pulsar(canvas, phase); break;
            case 8: horizon(canvas, phase); break;
            case 9: supernova(canvas, phase); break;
            default: galaxy(canvas, phase); break;
        }
        canvas.restoreToCount(save);
    }

    private void dust(Canvas c, float phase) {
        for (int i = 0; i < 18; i++) {
            float a = seed[i] * TAU, r = 29 + radius[i] * 60;
            point(c, cos(a) * r, sin(a) * r, .34f + sparkle[i] * .37f,
                    35 + (int) (30 * (.5f + .5f * sin(phase * TAU + a))), WHITE);
        }
    }

    private void galaxy(Canvas c, float p) {
        halo(c, 0, 0, 58, 29, 26, VIOLET);
        for (int i = 0; i < 96; i++) {
            float r = 8 + radius[i] * 78;
            float a = TAU * (i % 4) / 4 + r * .064f + p * TAU + sparkle[i] * .45f;
            float depth = .5f + .5f * sin(a);
            point(c, cos(a) * r, sin(a) * r * .56f, .7f + depth * 1.3f,
                    90 + (int) (145 * depth), i % 5 == 0 ? GOLD : BLUE);
        }
        halo(c, 0, 0, 23, 14, 230, GOLD);
        star(c, 0, 0, 3, 245);
    }

    private void warp(Canvas c, float p) {
        halo(c, 0, 0, 29, 29, 50, BLUE);
        for (int i = 0; i < 72; i++) {
            float age = fraction(seed[i] + p), a = radius[i] * TAU;
            float r = 5 + age * age * 91, tail = 2 + age * age * 19;
            float alpha = sin(age * 3.1415927f);
            float x = cos(a), y = sin(a);
            ray(c, x * (r - tail), y * (r - tail), x * r, y * r,
                    .5f + age * 1.2f, (int) (205 * alpha));
            point(c, x * r, y * r, .4f + age, (int) (250 * alpha), WHITE);
        }
    }

    private void orbits(Canvas c, float p) {
        for (int ring = 0; ring < 3; ring++) {
            int save = c.save();
            c.rotate(25 + ring * 57);
            float r = 39 + ring * 20;
            for (int i = 0; i < 28; i++) {
                float a = TAU * (i / 28f + p * (ring == 1 ? -1 : 1));
                float light = .5f + .5f * sin(a);
                point(c, cos(a) * r, sin(a) * r * .43f, .55f + light * .9f,
                        45 + (int) (120 * light), ring == 1 ? GOLD : BLUE);
            }
            float a = p * TAU * (ring == 1 ? -1 : 1);
            halo(c, cos(a) * r, sin(a) * r * .43f, 8, 8, 245, ring == 1 ? GOLD : TEAL);
            c.restoreToCount(save);
        }
        halo(c, 0, 0, 23, 23, 195, VIOLET);
        star(c, 0, 0, 3.3f, 255);
    }

    private void comet(Canvas c, float p) {
        halo(c, -7, 7, 72, 40, 20, BLUE);
        for (int i = 54; i >= 0; i--) {
            float age = i / 54f, a = (p - age * .32f) * TAU;
            float scatter = sin(i * 2.39996f) * age * 6;
            float x = cos(a) * 62 + scatter, y = sin(a) * 40 + cos(i * 1.7f) * age * 5;
            halo(c, x, y, 3 + age * 8, 3 + age * 8,
                    (int) (165 * (1 - age) * (1 - age)), i % 4 == 0 ? GOLD : TEAL);
        }
        float a = p * TAU;
        halo(c, cos(a) * 62, sin(a) * 40, 15, 15, 250, BLUE);
        star(c, cos(a) * 62, sin(a) * 40, 3.3f, 255);
    }

    private void nebula(Canvas c, float p) {
        for (int i = 0; i < 34; i++) {
            float a = seed[i] * TAU, wave = p * TAU + radius[i] * TAU;
            float r = 14 + radius[i] * 48;
            float x = cos(a) * r + 8 * sin(wave), y = sin(a) * r * .73f + 8 * cos(wave);
            halo(c, x, y, 16 + sparkle[i] * 20, 13 + radius[i] * 16,
                    30 + (int) (22 * (.5f + .5f * sin(wave))), i % 3 == 0 ? TEAL : VIOLET);
        }
        for (int i = 0; i < 15; i++) {
            float a = seed[i] * TAU, r = 10 + radius[i] * 64;
            float light = .5f + .5f * sin(p * TAU + sparkle[i] * TAU);
            point(c, cos(a) * r, sin(a) * r * .8f, .7f + light, 130 + (int) (100 * light), WHITE);
        }
        star(c, -17, 4, 2.6f, 220);
        star(c, 25, -19, 1.8f, 205);
    }

    private void binary(Canvas c, float p) {
        halo(c, 0, 0, 76, 43, 25, VIOLET);
        for (int i = 0; i < 52; i++) {
            float a = seed[i] * TAU + p * TAU;
            float x = sin(a) * 61, y = sin(a * 2) * 27;
            point(c, x, y, .6f + radius[i], 65 + (int) (90 * sparkle[i]), i % 2 == 0 ? BLUE : GOLD);
        }
        float a = p * TAU, x = cos(a) * 36, y = sin(a) * 21;
        if (y < 0) {
            sun(c, x, y, 21, BLUE);
            sun(c, -x, -y, 18, GOLD);
        } else {
            sun(c, -x, -y, 18, GOLD);
            sun(c, x, y, 21, BLUE);
        }
    }

    private void aurora(Canvas c, float p) {
        for (int band = 0; band < 3; band++) {
            for (int i = 0; i < 28; i++) {
                float x = -77 + i * 5.7f;
                float wave = i * .18f + p * TAU + band * .82f;
                float y = sin(wave) * 26 + sin(i * .09f - p * TAU) * 16 + (band - 1) * 13;
                float height = 12 + 13 * (.5f + .5f * cos(wave));
                halo(c, x, y, 6, height, 45 + band * 15, band == 1 ? VIOLET : TEAL);
                point(c, x, y + height * .55f, .7f, 115, TEAL);
            }
        }
        halo(c, 0, 46, 72, 11, 30, BLUE);
        star(c, -46, -54, 1.8f, 190);
    }

    private void pulsar(Canvas c, float p) {
        int save = c.save();
        c.rotate(p * 360);
        float pulse = .7f + .3f * cos(p * TAU * 2);
        halo(c, 0, -39, 9 * pulse, 54, 185, BLUE);
        halo(c, 0, 39, 9 * pulse, 54, 185, BLUE);
        halo(c, -19, 0, 32, 4, 75, VIOLET);
        halo(c, 19, 0, 32, 4, 75, VIOLET);
        c.restoreToCount(save);
        for (int i = 0; i < 40; i++) {
            float a = seed[i] * TAU - p * TAU, r = 31 + radius[i] * 22;
            point(c, cos(a) * r, sin(a) * r * .47f, .7f, 90, TEAL);
        }
        sun(c, 0, 0, 19 + 3 * pulse(p), WHITE);
        star(c, 0, 0, 3.4f, 255);
    }

    private void horizon(Canvas c, float p) {
        halo(c, 0, 0, 58, 38, 90, GOLD);
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < 72; i++) {
                float a = seed[i] * TAU + p * TAU;
                float y = sin(a);
                if ((y < 0) != (pass == 0)) continue;
                float r = 41 + radius[i] * 38;
                float x = cos(a) * r, height = y * r * .3f;
                point(c, x, height, 1 + sparkle[i] * 1.5f,
                        105 + (int) (130 * (.5f + y * .5f)), i % 5 == 0 ? WHITE : GOLD);
            }
            if (pass == 0) {
                int save = c.save();
                c.scale(32, 32);
                c.drawCircle(0, 0, 1, hole);
                c.restoreToCount(save);
            }
        }
        for (int i = 0; i < 28; i++) {
            float a = i * TAU / 28 + p * TAU;
            point(c, cos(a) * 29, sin(a) * 29, .7f, 100, GOLD);
        }
    }

    private void supernova(Canvas c, float p) {
        for (int shell = 0; shell < 3; shell++) {
            float age = fraction(p + shell / 3f), r = 10 + age * 77;
            int alpha = (int) (185 * sin(age * 3.1415927f));
            for (int i = 0; i < 22; i++) {
                float a = i * TAU / 22 + shell * .71f;
                float ripple = 1 + .055f * sin(a * 5 + p * TAU);
                halo(c, cos(a) * r * ripple, sin(a) * r * ripple,
                        2 + age * 5, 2 + age * 5, alpha, shell == 1 ? GOLD : VIOLET);
            }
        }
        sun(c, 0, 0, 17 + pulse(p) * 9, GOLD);
        star(c, 0, 0, 3, 250);
    }

    private void sun(Canvas c, float x, float y, float r, int tone) {
        halo(c, x, y, r, r, 230, tone);
        point(c, x, y, r * .16f, 255, WHITE);
    }

    private void star(Canvas c, float x, float y, float r, int alpha) {
        halo(c, x, y, r * 5, r * 5, alpha, BLUE);
        stroke.setColor(tint(alpha / 3));
        stroke.setStrokeWidth(.65f);
        c.drawLine(x - r * 3, y, x + r * 3, y, stroke);
        c.drawLine(x, y - r * 3, x, y + r * 3, stroke);
        point(c, x, y, r * .62f, alpha, WHITE);
    }

    private void point(Canvas c, float x, float y, float r, int alpha, int tone) {
        halo(c, x, y, r * 3, r * 3, alpha, tone);
        core.setColor(tint(alpha));
        c.drawCircle(x, y, r * .4f, core);
    }

    private void ray(Canvas c, float x, float y, float endX, float endY, float width, int alpha) {
        stroke.setColor((alpha / 6 << 24) | 0x477cff);
        stroke.setStrokeWidth(width * 5);
        c.drawLine(x, y, endX, endY, stroke);
        stroke.setColor((alpha / 2 << 24) | 0x78aaff);
        stroke.setStrokeWidth(width * 2);
        c.drawLine(x, y, endX, endY, stroke);
        stroke.setColor(tint(alpha));
        stroke.setStrokeWidth(width * .6f);
        c.drawLine(x, y, endX, endY, stroke);
    }

    private void halo(Canvas c, float x, float y, float rx, float ry, int alpha, int tone) {
        if (alpha <= 0) return;
        Paint paint = glow[tone];
        paint.setAlpha(Math.min(255, alpha));
        int save = c.save();
        c.translate(x, y);
        c.scale(rx, ry);
        c.drawCircle(0, 0, 1, paint);
        c.restoreToCount(save);
    }

    private int tint(int alpha) {
        int r = 170 + Color.red(accent) / 3;
        int g = 170 + Color.green(accent) / 3;
        int b = 170 + Color.blue(accent) / 3;
        return (Math.min(255, Math.max(0, alpha)) << 24) | r << 16 | g << 8 | b;
    }

    private static float pulse(float p) { return .5f + .5f * cos(p * TAU); }
    private static float fraction(float value) { return value - (float) Math.floor(value); }
    private static float sin(float value) { return (float) Math.sin(value); }
    private static float cos(float value) { return (float) Math.cos(value); }
}
