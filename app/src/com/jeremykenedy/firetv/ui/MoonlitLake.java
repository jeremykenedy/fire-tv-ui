package com.jeremykenedy.firetv.ui;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;

import static com.jeremykenedy.firetv.ui.MenuBackgroundMotion.seed;

final class MoonlitLake {
    private static final float MOON = .72f;
    private static final float SHORE = .66f;

    private MoonlitLake() {}

    static void landscape(Canvas canvas, HolidayThemes.Theme palette, int density, boolean overlay) {
        int w = canvas.getWidth(), h = canvas.getHeight();
        int dark = palette == null ? 0xff080f25 : palette.dark;
        int middle = palette == null ? 0xff304d88 : palette.middle;
        int light = palette == null ? 0xffffedce : palette.light;
        int accent = palette == null ? 0xfff1a193 : palette.accent;
        int shore = Math.round(h * SHORE);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        if (!overlay) {
            gradient(canvas, paint, 0, shore, dark, blend(dark, middle, .45f), middle,
                    blend(middle, accent, .55f), accent);
        }
        float x = w * MOON, y = h * .435f, radius = h * .061f;
        paint.setShader(new RadialGradient(x, y, radius * 5,
                new int[]{light, (accent & 0xffffff) | 0x66000000, accent & 0xffffff},
                new float[]{0, .32f, 1}, Shader.TileMode.CLAMP));
        canvas.drawCircle(x, y, radius * 5, paint);
        paint.setShader(null);
        paint.setColor(light);
        canvas.drawCircle(x, y, radius, paint);
        for (int i = 0; i < 50 + density * 2; i++) {
            paint.setAlpha(45 + (int) (seed(i, 61) * 155));
            canvas.drawCircle(w * seed(i, 62), h * seed(i, 63) * .48f,
                    h * (.0006f + seed(i, 64) * .0014f), paint);
        }

        if (!overlay) gradient(canvas, paint, shore, h - shore,
                blend(middle, accent, .32f), middle, dark);
        Path ridge = new Path();
        for (int layer = 0; layer < 3; layer++) {
            ridge.rewind();
            ridge.moveTo(0, shore);
            for (int i = 0; i <= 320; i++) {
                float u = i / 320f;
                float elevation = (float) (.155 - layer * .052 + .059 * Math.sin(10 * u + layer * 2)
                        + .032 * Math.cos(28 * u - layer) + .012 * Math.sin(85 * u + layer)
                        + .012 * seed(i, 70 + layer));
                float valley = Math.min(1f, .22f + Math.abs(u - MOON) * 3.4f);
                ridge.lineTo(w * u, shore - h * Math.max(.008f, elevation * valley));
            }
            ridge.lineTo(w, shore);
            ridge.close();
            paint.setColor(layer == 0 ? blend(middle, accent, .22f) : blend(dark, middle, layer == 1 ? .69f : .27f));
            canvas.drawPath(ridge, paint);
            canvas.save();
            canvas.scale(1, -1, 0, shore);
            paint.setAlpha(110);
            canvas.drawPath(ridge, paint);
            canvas.restore();
        }
        paint.setColor(light);
        for (int i = 0; i < 220; i++) {
            float depth = seed(i, 91);
            float cx = w * seed(i, 92), cy = shore + (h - shore) * depth;
            paint.setAlpha(6 + (int) (seed(i, 93) * 16));
            canvas.drawRect(cx, cy, cx + w * (.006f + depth * .038f), cy + h * .0017f, paint);
        }
        paint.setColor(dark);
        for (int side = 0; side < 2; side++) {
            canvas.save();
            if (side == 1) canvas.scale(-1, 1, w / 2f, 0);
            float end = side == 0 ? .48f : .18f;
            ridge.rewind();
            Path trees = new Path();
            float bank = shore + h * (side == 0 ? .048f : .026f);
            ridge.moveTo(0, bank);
            for (int i = 0; i <= 180; i++) {
                float u = i / 180f;
                float base = bank - h * (.003f + .072f * (1 - u) * (1 - u));
                float tree = h * (.025f + .20f * seed(i, 78 + side)) * (1 - u) * (1 - u);
                float px = w * end * u;
                ridge.lineTo(px, base);
                for (int tier = 1; tier <= 4; tier++) {
                    float top = base - tree + (tier - 1) * tree * .18f;
                    float half = tree * (.035f + tier * .024f);
                    trees.moveTo(px, top);
                    trees.lineTo(px - half, top + tree * .46f);
                    trees.lineTo(px + half, top + tree * .46f);
                    trees.close();
                }
            }
            ridge.lineTo(w * end, bank);
            ridge.close();
            canvas.drawPath(ridge, paint);
            canvas.drawPath(trees, paint);
            canvas.scale(1, -.8f, 0, bank);
            paint.setAlpha(135);
            canvas.drawPath(ridge, paint);
            canvas.drawPath(trees, paint);
            paint.setAlpha(255);
            canvas.restore();
        }
    }

    private static void gradient(Canvas canvas, Paint paint, int top, int height, int... colors) {
        if (height < 2) return;
        Bitmap strip = Bitmap.createBitmap(GradientPixels.strip(colors, height),
                GradientPixels.WIDTH, height, Bitmap.Config.ARGB_8888);
        paint.setShader(new BitmapShader(strip, Shader.TileMode.REPEAT, Shader.TileMode.CLAMP));
        paint.setAlpha(255);
        canvas.save();
        canvas.translate(0, top);
        canvas.drawRect(0, 0, canvas.getWidth(), height, paint);
        canvas.restore();
        paint.setShader(null);
        strip.recycle();
    }

    private static int blend(int a, int b, float amount) {
        return Color.rgb(Math.round(Color.red(a) * (1 - amount) + Color.red(b) * amount),
                Math.round(Color.green(a) * (1 - amount) + Color.green(b) * amount),
                Math.round(Color.blue(a) * (1 - amount) + Color.blue(b) * amount));
    }

    static void ripples(Canvas canvas, Paint paint, float w, float h, int color, int density, double phase) {
        int alpha = paint.getAlpha();
        paint.setColor(color);
        for (int i = 0; i < 40 + density; i++) {
            float depth = seed(i, 81);
            double time = phase * (3 + seed(i, 82) * 3) + i * 2.4;
            float x = w * (MOON + (seed(i, 83) - .5f) * (.054f + depth * .17f)
                    + .008f * (float) Math.cos(time));
            float y = h * (SHORE + .006f + .31f * depth * depth + .002f * (float) Math.sin(time));
            float width = w * (.001f + .018f * seed(i, 84)) * (.45f + depth);
            float pulse = .55f + .45f * (float) Math.sin(time + i);
            paint.setAlpha(Math.round(alpha * pulse * (1 - depth) * .72f));
            canvas.drawRect(x - width, y, x + width, y + h * (.001f + depth * .002f), paint);
        }
    }
}
