package com.jeremykenedy.firetv.ui;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;

/** Layered light trails and moving glass filaments in a 200 unit viewport. */
final class LuminousLoaders {
    static final String[] NAMES = {"Photon", "Twin tides", "Silk knot", "Solar iris", "Echo chamber",
            "Liquid infinity", "Sound prism", "Polar bloom", "Velvet wave", "Ribbon globe", "Ripple lens"};
    private static final float TAU = (float) (2 * Math.PI);
    private final Paint light = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lens = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint beam = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trail = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bounds = new RectF();
    private int accent;

    private void palette(int color) {
        accent = color;
        int clear = color & 0xffffff;
        trail.setStyle(Paint.Style.STROKE);
        trail.setStrokeCap(Paint.Cap.ROUND);
        trail.setShader(new SweepGradient(0, 0, new int[] {0x002a2cbe, 0x22683af6, 0xdd6452ff, color, -1, 0x00ffffff},
                new float[] {0, .2f, .52f, .78f, .955f, 1}));
        light.setShader(new RadialGradient(0, 0, 1, new int[] {-1, color, 0x65000000 | clear, clear},
                new float[] {0, .15f, .39f, 1}, Shader.TileMode.CLAMP));
        lens.setShader(new RadialGradient(-.26f, -.42f, 1.46f,
                new int[] {-1, color, 0xff3645ba, 0xff100f42, color},
                new float[] {0, .13f, .45f, .78f, 1}, Shader.TileMode.CLAMP));
        beam.setShader(new LinearGradient(-54, -62, 42, 62, new int[] {0xffa88fff, color, -1, color, 0xff5148e8},
                null, Shader.TileMode.CLAMP));
    }

    private static float sin(float x) { return (float) Math.sin(x); }
    private static float cos(float x) { return (float) Math.cos(x); }

    private void spot(Canvas c, float x, float y, float r, int alpha) {
        c.save();
        c.translate(x, y);
        c.scale(r, r);
        light.setAlpha(alpha);
        c.drawCircle(0, 0, 1, light);
        c.restore();
    }

    private void ring(Canvas c, float angle, float r, float width) {
        c.save();
        c.rotate(angle);
        bounds.set(-r, -r, r, r);
        for (int i = 3; i >= 0; i--) {
            trail.setAlpha(i == 0 ? 255 : 50 / i);
            trail.setStrokeWidth(width * (1 + i));
            c.drawArc(bounds, 2, 339, false, trail);
        }
        spot(c, r * cos(-.33f), r * sin(-.33f), width * 2.4f, 255);
        c.restore();
    }

    void draw(Canvas c, int style, float phase, int color) {
        if (color != accent) palette(color);
        float t = TAU * phase;
        if (style == 0 || style == 1) {
            c.rotate(-68);
            if (style == 0) {
                ring(c, phase * 720, 68, 9);
                ring(c, 145 - phase * 360, 49, 3);
                float radius = 16 + 3 * cos(2*t);
                spot(c, 0, 0, 40, 146);
                c.scale(radius, radius);
                c.drawCircle(0, 0, 1, lens);
            } else {
                for (int i = 0; i < 2; i++) {
                    c.save();
                    c.rotate(phase * 360 + i * 90);
                    c.scale(1, .37f + .18f * cos(t + i * 3.14f));
                    ring(c, phase * 720, 76, 8);
                    c.restore();
                }
            }
            return;
        }
        if (style == 6) {
            for (int i = -6; i <= 6; i++) {
                float h = 9 + (56 - Math.abs(i) * 6) * (.52f + .48f * sin(t * 2 + i * .84f));
                float x = i * 12;
                beam.setAlpha(190);
                c.drawRoundRect(x - 3.8f, -h, x + 3.8f, h, 4, 4, beam);
                spot(c, x, -h + 3, 10, 255);
                spot(c, x, h - 3, 7, 145);
            }
            return;
        }
        if (style == 3 || style == 4 || style == 9 || style == 10) {
            beam.setStyle(Paint.Style.STROKE);
            int count = style == 3 ? 28 : style == 9 ? 17 : 7;
            for (int i = 0; i < count; i++) {
                float f = (float) i / count;
                float u = (phase + f) % 1;
                c.save();
                if (style == 3) {
                    c.rotate(360*f + 360*phase);
                    float r = 29 + 12 * sin(t * 2);
                    bounds.set(-12, -80, 9, -r);
                    beam.setStrokeWidth(3.5f);
                    beam.setAlpha(120 + (int)(110 * sin(3*TAU*f + t)));
                    c.drawArc(bounds, 76, 175, false, beam);
                } else if (style == 9) {
                    c.rotate(phase * 360);
                    float w = 74 * cos(f * TAU + t);
                    bounds.set(-Math.abs(w), -74, Math.abs(w), 74);
                    beam.setStrokeWidth(1.8f);
                    beam.setAlpha(126);
                    c.drawOval(bounds, beam);
                } else {
                    float r = 9 + u * 74;
                    c.translate(0, style == 10 ? 28 - u * 42 : 0);
                    c.scale(1, style == 10 ? .42f : 1);
                    beam.setAlpha((int)(210 * sin(u * 3.14159f)));
                    beam.setStrokeWidth(1 + 4 * (1-u));
                    c.drawCircle(0, 0, r, beam);
                    spot(c, cos(t + f * TAU) * r, sin(t + f * TAU) * r, 11, beam.getAlpha());
                }
                c.restore();
            }
            beam.setStyle(Paint.Style.FILL);
            return;
        }
        for (int strand = 0; strand < 3; strand++) {
            for (int i = 0; i < 88; i++) {
                float u = i / 88f, a = TAU * u + t, s = strand * 2.094395f;
                float x, y, z;
                if (style == 2) {
                    float r = 52 + 19 * cos(3*a + t + s);
                    x = r * cos(2*a);
                    y = r * sin(2*a);
                    z = sin(3*a + t + s);
                } else if (style == 5) {
                    x = 73 * cos(a);
                    y = 40 * sin(2*a + .2f * sin(s+t));
                    z = sin(a+s);
                } else if (style == 7) {
                    float r = 45 + 28 * sin(5*a + s + t);
                    x = r * cos(a);
                    y = r * sin(a);
                    z = cos(5*a + s + t);
                } else {
                    x = 158*u - 79;
                    y = 48 * sin(u*3.14159f) * cos(2*TAU*u + s + t);
                    z = sin(TAU*u + t + s);
                }
                spot(c, x, y, 10 + 5*z, 55 + (int) (175*u));
            }
        }
    }
}
