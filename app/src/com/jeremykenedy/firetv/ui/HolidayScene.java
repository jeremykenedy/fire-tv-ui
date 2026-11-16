package com.jeremykenedy.firetv.ui;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.RadialGradient;
import android.graphics.Shader;

/** Edge illustrations cached separately from the moving seasonal particles. */
final class HolidayScene {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Path path = new Path();
    private final RectF bounds = new RectF();
    private Bitmap bitmap;
    private String scene = "";
    private HolidayThemes.Theme palette;
    private boolean overlay;
    private int width, height;

    void prepare(String id, HolidayThemes.Theme colors, boolean transparent, int w, int h, boolean resumed) {
        if (id == null || w <= 0 || h <= 0) { release(); return; }
        if (!resumed) return;
        if (bitmap != null && scene.equals(id) && palette == colors && overlay == transparent
                && width == w && height == h) return;
        release();
        float scale = Math.min(1f, Math.min(960f / w, 540f / h));
        bitmap = Bitmap.createBitmap(Math.max(1, Math.round(w * scale)),
                Math.max(1, Math.round(h * scale)), Bitmap.Config.ARGB_8888);
        scene = id; palette = colors; overlay = transparent; width = w; height = h;
        Canvas canvas = new Canvas(bitmap);
        canvas.scale(bitmap.getWidth() / 1280f, bitmap.getHeight() / 720f);
        paint.setAlpha(255); paint.setStyle(Paint.Style.FILL);
        if (!overlay) sky(canvas);
        if ("halloween".equals(id)) halloween(canvas);
        else if ("christmas".equals(id)) christmas(canvas);
        else if ("winter".equals(id)) winter(canvas);
        else if ("hanukkah".equals(id)) hanukkah(canvas);
        else if ("diwali".equals(id)) diwali(canvas);
        else if ("new_year".equals(id)) newYear(canvas);
        else if ("lunar_new_year".equals(id)) lunarNewYear(canvas);
        else if ("ramadan".equals(id)) ramadan(canvas);
        else if ("eid_fitr".equals(id)) eidFitr(canvas);
        else if ("spring".equals(id)) spring(canvas);
        else if ("autumn".equals(id)) autumn(canvas);
        paint.setShader(null);
    }

    void draw(Canvas canvas, int w, int h, int opacity) {
        if (bitmap == null) return;
        bounds.set(0, 0, w, h);
        paint.setShader(null); paint.setAlpha(opacity);
        canvas.drawBitmap(bitmap, null, bounds, paint);
        paint.setAlpha(255);
    }

    void release() {
        if (bitmap != null) { bitmap.recycle(); bitmap = null; }
    }

    private void sky(Canvas c) {
        paint.setShader(new LinearGradient(0, 0, 1280, 720,
                new int[]{palette.dark, 0xff101522, palette.middle},
                new float[]{0, .55f, 1}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 1280, 720, paint);
        paint.setShader(null);
    }

    private void color(int color) {
        paint.setShader(null); paint.setColor(color); paint.setStyle(Paint.Style.FILL);
    }

    private void oval(Canvas c, float x, float y, float rx, float ry, int ink) {
        color(ink); c.drawOval(x - rx, y - ry, x + rx, y + ry, paint);
    }

    private void line(Canvas c, float x, float y, float endX, float endY, float stroke, int ink) {
        color(ink); paint.setStrokeWidth(stroke); paint.setStrokeCap(Paint.Cap.ROUND);
        c.drawLine(x, y, endX, endY, paint);
        paint.setStrokeCap(Paint.Cap.BUTT);
    }

    private void triangle(Canvas c, float x, float y, float w, float h, int ink) {
        path.reset(); path.moveTo(x, y); path.lineTo(x + w, y + h);
        path.lineTo(x - w, y + h); path.close(); color(ink); c.drawPath(path, paint);
    }

    private void moon(Canvas c, float x, float y, float radius) {
        oval(c, x, y, radius * 1.45f, radius * 1.45f, 0x0ce3d6ac);
        oval(c, x, y, radius * 1.15f, radius * 1.15f, 0x10e3d6ac);
        oval(c, x, y, radius, radius, 0xffbcbbab);
        oval(c, x - radius * .3f, y - radius * .2f, radius * .18f, radius * .12f, 0xffa9aea6);
        oval(c, x + radius * .35f, y + radius * .3f, radius * .22f, radius * .18f, 0xffb0b5ab);
    }

    private void ground(Canvas c, int back, int front) {
        if (overlay) return;
        path.reset(); path.moveTo(0, 605); path.cubicTo(230, 535, 350, 685, 665, 640);
        path.cubicTo(905, 585, 1100, 570, 1280, 610); path.lineTo(1280, 720);
        path.lineTo(0, 720); path.close(); color(back); c.drawPath(path, paint);
        path.reset(); path.moveTo(0, 685); path.cubicTo(460, 615, 855, 730, 1280, 660);
        path.lineTo(1280, 720); path.lineTo(0, 720); path.close(); color(front); c.drawPath(path, paint);
    }

    private void softLight(Canvas c, float x, float y, float radius, int ink) {
        paint.setShader(new RadialGradient(x, y, radius, new int[]{ink, ink & 0xffffff},
                null, Shader.TileMode.CLAMP));
        paint.setAlpha(255);
        c.drawOval(x - radius, y - radius, x + radius, y + radius, paint);
        paint.setShader(null);
    }

    private void pine(Canvas c, float x, float floor, float size, boolean snow, boolean lights) {
        c.save(); c.translate(x, floor); c.scale(size, size);
        line(c, 0, -10, 0, -185, 11, 0xff303932);
        for (int i = 0; i < 5; i++) {
            float top = -252 + i * 37, spread = 20 + i * 13, bottom = top + 76;
            path.reset(); path.moveTo(0, top);
            path.lineTo(-spread * .4f, top + 27); path.lineTo(-spread * .25f, top + 26);
            path.lineTo(-spread * .76f, top + 52); path.lineTo(-spread * .5f, top + 49);
            path.quadTo(-spread * .8f, bottom - 6, -spread, bottom);
            path.quadTo(0, bottom - 10, spread, bottom - 3);
            path.lineTo(spread * .55f, top + 49); path.lineTo(spread * .74f, top + 51);
            path.lineTo(spread * .29f, top + 26); path.lineTo(spread * .4f, top + 27);
            path.close(); color(i % 2 == 0 ? 0xff25443e : 0xff1a3533); c.drawPath(path, paint);
            if (snow) {
                path.reset(); path.moveTo(0, top - 1);
                path.quadTo(-spread * .16f, top + 11, -spread * .42f, top + 28);
                path.quadTo(-spread * .1f, top + 23, -spread * .3f, top + 39);
                path.quadTo(-spread * .55f, top + 47, -spread * .8f, top + 54);
                path.quadTo(-spread * .42f, top + 52, -spread * .18f, top + 44);
                path.quadTo(spread * .08f, top + 34, spread * .25f, top + 42);
                path.quadTo(spread * .51f, top + 52, spread * .76f, top + 52);
                path.quadTo(spread * .48f, top + 37, spread * .31f, top + 27);
                path.quadTo(spread * .24f, top + 28, 0, top - 1); path.close();
                color(i % 2 == 0 ? 0xffa3bdc3 : 0xff87a4af); c.drawPath(path, paint);
                line(c, -spread * .34f, top + 27, -spread * .12f, top + 18, 1.5f, 0xffc4d4d3);
            }
        }
        if (lights) {
            for (int i = 0; i < 12; i++) {
                float yy = -214 + i * 14;
                float xx = (float) Math.sin(i * 2.2) * (11 + i * 3.2f);
                oval(c, xx, yy, 5.5f, 5.5f, 0x32f7ce84);
                oval(c, xx, yy, 2.3f, 2.3f, i % 3 == 0 ? 0xffd48a70 : 0xfff1d5a0);
            }
            star(c, 0, -259, 8, 0xffe6cc8e);
        }
        c.restore();
    }

    private void star(Canvas c, float x, float y, float radius, int ink) {
        path.reset();
        for (int i = 0; i < 10; i++) {
            double angle = i * Math.PI / 5 - Math.PI / 2;
            float r = i % 2 == 0 ? radius : radius * .42f;
            float px = x + (float) Math.cos(angle) * r, py = y + (float) Math.sin(angle) * r;
            if (i == 0) path.moveTo(px, py); else path.lineTo(px, py);
        }
        path.close(); color(ink); c.drawPath(path, paint);
    }

    private void christmas(Canvas c) {
        if (!overlay) {
            softLight(c, 1140, 275, 360, 0x24477d89);
            pine(c, 1080, 541, .62f, true, false);
            pine(c, 1150, 566, .8f, true, false);
            pine(c, 165, 547, .64f, true, false);
        }
        ground(c, 0xff304b59, 0xff45646e);
        pine(c, 24, 619, 1.5f, true, false);
        pine(c, 1225, 587, 1.5f, true, true);
        softLight(c, 176, 571, 115, 0x22f5be77);
        // A small warm cottage stays outside the central content area.
        color(0xff34444c); c.drawRect(108, 568, 243, 658, paint);
        triangle(c, 176, 512, 91, 66, 0xff67818b);
        line(c, 94, 573, 176, 516, 7, 0xffb3c5c6);
        line(c, 176, 516, 258, 573, 7, 0xffb3c5c6);
        color(0xffcfaf76); c.drawRoundRect(126, 590, 157, 624, 3, 3, paint);
        c.drawRoundRect(194, 590, 225, 624, 3, 3, paint);
        line(c, 141, 590, 141, 624, 3, 0xff56616a);
        line(c, 209, 590, 209, 624, 3, 0xff56616a);
        color(0xff263c43); c.drawRect(167, 611, 185, 658, paint);
        for (int i = 0; i < 4; i++) line(c, 113, 635 + i * 5, 158, 635 + i * 5, 1, 0xff42525a);
        oval(c, 177, 659, 94, 7, 0xff78939e);
        if (!overlay) {
            path.reset(); path.moveTo(0, 682); path.cubicTo(73, 662, 155, 669, 302, 689);
            color(0xff688590); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2);
            c.drawPath(path, paint); paint.setStyle(Paint.Style.FILL);
        }
        color(0xff9b4e48); c.drawRect(1010, 654, 1044, 685, paint);
        c.drawRect(1053, 665, 1092, 692, paint);
        line(c, 1027, 654, 1027, 685, 4, 0xffd4b782);
        line(c, 1072, 665, 1072, 692, 4, 0xffd4b782);
    }

    private void birch(Canvas c, float x, float floor, float size) {
        c.save(); c.translate(x, floor); c.scale(size, size);
        line(c, 0, 0, -4, -350, 13, 0xff8cabb4);
        for (int i = 0; i < 6; i++) {
            float y = -70 - i * 43;
            line(c, -4, y, 4, y - 5, 3, 0xff324b59);
            float direction = i % 2 == 0 ? 1 : -1;
            line(c, -3, y - 10, direction * 47, y - 70, 4, 0xff7c9ba6);
            line(c, direction * 33, y - 52, direction * 34, y - 92, 2, 0xff7c9ba6);
        }
        c.restore();
    }

    private void winter(Canvas c) {
        if (!overlay) moon(c, 1094, 148, 40);
        ground(c, 0xff294956, 0xff456778);
        pine(c, 1210, 625, .95f, true, false);
        pine(c, 1153, 625, .62f, true, false);
        birch(c, 42, 701, 1.65f); birch(c, 143, 680, 1.1f);
        birch(c, 1264, 706, 1.35f);
        for (int i = 0; i < 5; i++) oval(c, 830 + i * 24, 686 - i * 3, 6, 2, 0xff263e50);
    }

    private void autumnTree(Canvas c, float x, boolean mirror) {
        c.save(); c.translate(x, 704); c.scale(mirror ? -1 : 1, 1);
        line(c, 0, 5, 22, -518, 22, 0xff302a32);
        for (int i = 0; i < 5; i++) {
            float y = -200 - i * 59;
            line(c, 12, y, 84 + i * 9, y - 91, 9 - i, 0xff302a32);
            line(c, 21, y - 32, -58, y - 94, 7 - i, 0xff302a32);
            for (int j = 0; j < 5; j++)
                oval(c, 75 + i * 8 + j * 7, y - 88 + (j % 3) * 12, 9 + j % 2 * 3, 4,
                        j % 2 == 0 ? 0xff93613d : 0xff6c4937);
        }
        c.restore();
    }

    private void pumpkin(Canvas c, float x, float y, float scale) {
        c.save(); c.translate(x, y); c.scale(scale, scale);
        oval(c, 0, 4, 41, 31, 0xff773f2d);
        oval(c, -17, 0, 22, 29, 0xffbc713e); oval(c, 17, 0, 22, 29, 0xffbc713e);
        oval(c, 0, 0, 20, 32, 0xffd28a4a);
        line(c, 0, -30, 4, -42, 7, 0xff657348);
        triangle(c, -15, -11, 7, 10, 0xffffd58c);
        triangle(c, 15, -11, 7, 10, 0xffffd58c);
        path.reset(); path.moveTo(-22, 9); path.quadTo(0, 31, 22, 9);
        path.lineTo(10, 13); path.lineTo(5, 21); path.lineTo(-3, 14);
        path.lineTo(-12, 18); path.close(); color(0xffffce78); c.drawPath(path, paint);
        c.restore();
    }

    private void trickOrTreaters(Canvas c) {
        c.save(); c.translate(-5, -275);
        // Friendly costumes, drawn as complete figures rather than drifting symbols.
        line(c, 1092, 674, 1090, 697, 8, 0xff191d2a);
        line(c, 1110, 674, 1114, 697, 8, 0xff191d2a);
        path.reset(); path.moveTo(1073, 660); path.cubicTo(1072, 590, 1134, 591, 1130, 663);
        path.lineTo(1121, 679); path.lineTo(1110, 671); path.lineTo(1099, 681);
        path.lineTo(1086, 673); path.close(); color(0xffc4c6ca); c.drawPath(path, paint);
        oval(c, 1091, 632, 4, 6, 0xff29303c); oval(c, 1110, 632, 4, 6, 0xff29303c);
        line(c, 1147, 647, 1130, 653, 7, 0xff7e617d);
        line(c, 1173, 674, 1170, 699, 7, 0xff191d2a);
        line(c, 1186, 674, 1189, 699, 7, 0xff191d2a);
        triangle(c, 1176, 630, 28, 51, 0xff625070);
        oval(c, 1176, 621, 12, 14, 0xffc49b80);
        triangle(c, 1172, 577, 21, 39, 0xff3a344a);
        oval(c, 1177, 615, 29, 4, 0xff3a344a);
        oval(c, 1144, 671, 10, 11, 0xffbe773e);
        line(c, 1138, 660, 1139, 653, 2, 0xffbcaa87);
        line(c, 1139, 653, 1149, 660, 2, 0xffbcaa87);
        line(c, 1170, 650, 1163, 673, 2, 0xff877092);
        oval(c, 1180, 619, 1.5f, 1.5f, 0xff433748);
        c.restore();
    }

    private void halloween(Canvas c) {
        if (!overlay) moon(c, 1122, 134, 42);
        ground(c, 0xff302936, 0xff25232e);
        if (!overlay) for (int side = 0; side < 2; side++) {
            c.save(); if (side == 1) { c.translate(1280, 0); c.scale(-1, 1); }
            path.reset(); path.moveTo(0, 426); path.cubicTo(55, 411, 165, 416, 205, 430);
            path.cubicTo(245, 530, 302, 651, 388, 673); path.lineTo(0, 720); path.close();
            color(side == 0 ? 0xff3a2e3c : 0xff352d3b); c.drawPath(path, paint); c.restore();
        }
        autumnTree(c, 20, false); autumnTree(c, 1266, true);
        softLight(c, 83, 378, 92, 0x18e9a95e);
        pumpkin(c, 77, 380, 1.25f); pumpkin(c, 163, 402, .72f);
        pumpkin(c, 1217, 404, .6f); trickOrTreaters(c);
        for (int i = 0; i < 12; i++)
            oval(c, 40 + i * 17, 710 - i % 3 * 7, 8, 3, i % 2 == 0 ? 0xffa17241 : 0xff704637);
    }

    private void flame(Canvas c, float x, float y, float size) {
        oval(c, x, y, size * 2, size * 2.8f, 0x12ffd58c);
        path.reset(); path.moveTo(x, y - size);
        path.cubicTo(x + size, y, x + size * .5f, y + size, x, y + size);
        path.cubicTo(x - size, y + size * .6f, x - size * .5f, y, x, y - size);
        color(0xfff0c584); c.drawPath(path, paint);
        oval(c, x, y + size * .4f, size * .22f, size * .45f, 0xfffae2b3);
    }

    private void hanukkah(Canvas c) {
        c.save(); c.translate(0, -255);
        // Eight equal lights and a raised, separate shamash.
        float center = 1110, floor = 679;
        line(c, center, floor, center, 467, 8, 0xffc1a778);
        line(c, center - 49, floor, center + 49, floor, 8, 0xffc1a778);
        for (int i = 0; i < 4; i++) {
            float spread = 28 + i * 23;
            path.reset(); path.moveTo(center - spread, 519);
            path.cubicTo(center - spread, 601 + i * 9, center, 610 + i * 12, center, 638);
            path.cubicTo(center, 610 + i * 12, center + spread, 601 + i * 9, center + spread, 519);
            color(0xffbda576); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(5);
            c.drawPath(path, paint); paint.setStyle(Paint.Style.FILL);
            candle(c, center - spread, 519); candle(c, center + spread, 519);
        }
        candle(c, center, 482);
        // Blue and silver wrapped gifts decorate the opposite edge.
        color(0xff375c86); c.drawRoundRect(44, 642, 127, 699, 4, 4, paint);
        color(0xff54769a); c.drawRoundRect(134, 662, 187, 704, 3, 3, paint);
        line(c, 85, 642, 85, 699, 6, 0xffb8c9d7);
        line(c, 161, 662, 161, 704, 5, 0xffc5c6b2);
        line(c, 44, 659, 127, 659, 4, 0xffb8c9d7);
        line(c, 134, 675, 187, 675, 4, 0xffc5c6b2);
        oval(c, 1110, 681, 126, 3, 0x32b6bfd0);
        c.restore();
    }

    private void candle(Canvas c, float x, float base) {
        color(0xffcbd7e6); c.drawRoundRect(x - 5, base - 31, x + 5, base, 2, 2, paint);
        line(c, x, base - 31, x, base - 36, 1.5f, 0xffdcc79b);
        flame(c, x, base - 43, 7);
    }

    private void diya(Canvas c, float x, float y, float size) {
        c.save(); c.translate(x, y); c.scale(size, size);
        oval(c, 0, 7, 25, 9, 0x18e9bc7f);
        path.reset(); path.moveTo(-23, 0); path.quadTo(0, 36, 23, 0);
        path.close(); color(0xffa76043); c.drawPath(path, paint);
        oval(c, 0, 0, 23, 5, 0xffd59b58);
        flame(c, 0, -12, 9); c.restore();
    }

    private void firework(Canvas c, float x, float y, float radius, int ink) {
        for (int i = 0; i < 12; i++) {
            double angle = i * Math.PI / 6;
            float dx = (float) Math.cos(angle), dy = (float) Math.sin(angle);
            line(c, x + dx * radius * .4f, y + dy * radius * .4f,
                    x + dx * radius, y + dy * radius, 2, ink);
            oval(c, x + dx * radius * 1.12f, y + dy * radius * 1.12f, 2, 2, ink);
        }
        star(c, x, y, 6, ink);
    }

    private void newYear(Canvas c) {
        oval(c, 132, 252, 77, 77, 0xffa99465);
        oval(c, 132, 252, 70, 70, 0xff252c40);
        for (int i = 0; i < 12; i++) {
            double angle = i * Math.PI / 6;
            line(c, 132 + (float) Math.sin(angle) * 57, 252 - (float) Math.cos(angle) * 57,
                    132 + (float) Math.sin(angle) * 63, 252 - (float) Math.cos(angle) * 63, 2, 0xffcfbd91);
        }
        line(c, 132, 252, 132, 210, 4, 0xffe1cc98);
        line(c, 132, 252, 132, 222, 6, 0xffd3b87c);
        oval(c, 132, 252, 5, 5, 0xffead9b5);
        line(c, 103, 324, 97, 345, 6, 0xffa99465);
        line(c, 161, 324, 167, 345, 6, 0xffa99465);
        color(0xff5b5265); c.drawRoundRect(65, 344, 200, 355, 4, 4, paint);
        firework(c, 1135, 213, 65, 0xffbda374);
        firework(c, 1200, 365, 42, 0xff7d96ac);
        for (int i = 0; i < 7; i++) {
            float x = 44 + i * 25, y = 133 + i % 3 * 19;
            line(c, x, y, x + 6, y + 8, 3, i % 2 == 0 ? 0xffa89978 : 0xff8b819f);
        }
        triangle(c, 81, 360, 24, 50, 0xff77708d);
        oval(c, 81, 357, 6, 6, 0xffd4b878);
        line(c, 57, 410, 105, 410, 4, 0xffbda374);
        star(c, 181, 393, 12, 0xffbda374);
    }

    private void redLantern(Canvas c, float x, float y, float size) {
        line(c, x, 112, x, y - 34 * size, 2, 0xff8f7753);
        oval(c, x, y, 28 * size, 32 * size, 0xffa14d49);
        oval(c, x, y, 17 * size, 31 * size, 0xffb96550);
        line(c, x - 14 * size, y - 30 * size, x + 14 * size, y - 30 * size, 5 * size, 0xffd0ac68);
        line(c, x - 14 * size, y + 30 * size, x + 14 * size, y + 30 * size, 5 * size, 0xffd0ac68);
        line(c, x, y + 34 * size, x, y + 55 * size, 3 * size, 0xffc4a268);
    }

    private void lunarNewYear(Canvas c) {
        redLantern(c, 62, 188, 1.05f); redLantern(c, 198, 220, .7f);
        redLantern(c, 1095, 175, .8f); redLantern(c, 1233, 232, 1);
        color(0xff743e3d); c.drawRoundRect(40, 279, 225, 423, 5, 5, paint);
        color(0xff30242d); c.drawRect(60, 301, 205, 423, paint);
        color(0xff62413c); c.drawRect(65, 306, 130, 421, paint);
        c.drawRect(136, 306, 201, 421, paint);
        color(0xffab6850); c.drawRoundRect(31, 270, 235, 289, 3, 3, paint);
        line(c, 49, 300, 49, 412, 5, 0xffb88c56);
        line(c, 216, 300, 216, 412, 5, 0xffb88c56);
        for (int x : new int[]{98, 169}) {
            path.reset(); path.moveTo(x, 330); path.lineTo(x + 13, 344);
            path.lineTo(x, 358); path.lineTo(x - 13, 344); path.close();
            color(0xffa74e43); c.drawPath(path, paint);
            oval(c, x, 344, 3, 3, 0xffd4b575);
        }
        oval(c, 124, 381, 3, 5, 0xffbea16d); oval(c, 142, 381, 3, 5, 0xffbea16d);
        c.save(); c.translate(320, 80); c.scale(.75f, .75f);
        seasonTree(c, 1210, true); c.restore();
    }

    private void crescent(Canvas c, float x, float y, float radius) {
        path.reset(); path.moveTo(x + radius * .45f, y - radius);
        path.cubicTo(x - radius * 1.5f, y - radius, x - radius * 1.5f, y + radius, x + radius * .45f, y + radius);
        path.cubicTo(x - radius * .65f, y + radius * .6f, x - radius * .65f, y - radius * .6f, x + radius * .45f, y - radius);
        path.close(); color(0xffd4c091); c.drawPath(path, paint);
    }

    private void fanous(Canvas c, float x, float y, float size) {
        c.save(); c.translate(x, y); c.scale(size, size);
        triangle(c, 0, -51, 22, 22, 0xffac9161);
        path.reset(); path.moveTo(-22, -29); path.lineTo(22, -29); path.lineTo(28, 13);
        path.lineTo(15, 34); path.lineTo(-15, 34); path.lineTo(-28, 13); path.close();
        color(0xffc49b62); c.drawPath(path, paint);
        path.reset(); path.moveTo(-15, -22); path.lineTo(15, -22); path.lineTo(19, 10);
        path.lineTo(9, 25); path.lineTo(-9, 25); path.lineTo(-19, 10); path.close();
        color(0xff735b3c); c.drawPath(path, paint);
        oval(c, 0, 1, 8, 17, 0xffe4bf7e);
        line(c, 0, -23, 0, 28, 2, 0xffbea16c);
        line(c, -17, 35, 17, 35, 4, 0xffb79761); c.restore();
    }

    private void ramadan(Canvas c) {
        path.reset(); path.moveTo(42, 425); path.lineTo(42, 307);
        path.quadTo(42, 269, 133, 231); path.quadTo(224, 269, 224, 307);
        path.lineTo(224, 425); path.lineTo(204, 425); path.lineTo(204, 311);
        path.quadTo(204, 287, 133, 252); path.quadTo(62, 287, 62, 311);
        path.lineTo(62, 425); path.close(); color(0xff657c79); c.drawPath(path, paint);
        line(c, 133, 261, 133, 310, 2, 0xffa89164);
        fanous(c, 133, 349, .72f);
        crescent(c, 1134, 184, 43);
        star(c, 1208, 208, 8, 0xffb8a67f);
        line(c, 1144, 258, 1144, 304, 2, 0xffa89164);
        fanous(c, 1144, 355, 1);
        fanous(c, 1241, 393, .63f);
    }

    private void eidFitr(Canvas c) {
        crescent(c, 133, 197, 33);
        star(c, 193, 216, 8, 0xffc8b88a);
        color(0xff736447); c.drawRoundRect(40, 373, 232, 387, 5, 5, paint);
        line(c, 61, 387, 61, 423, 8, 0xff5c5745);
        line(c, 212, 387, 212, 423, 8, 0xff5c5745);
        oval(c, 154, 366, 53, 7, 0xffb6a67a);
        for (int i = 0; i < 6; i++) {
            float x = 116 + i % 3 * 32, y = 348 + i / 3 * 12;
            color(i % 2 == 0 ? 0xffc6a476 : 0xff9d7d58); c.drawRoundRect(x, y, x + 21, y + 12, 3, 3, paint);
            line(c, x + 9, y + 3, x + 13, y + 9, 1, 0xffe2cda3);
        }
        oval(c, 73, 354, 23, 17, 0xff9baf9b);
        oval(c, 73, 334, 15, 3, 0xffc1c6a0);
        triangle(c, 50, 341, 12, 19, 0xff9baf9b);
        path.reset(); path.moveTo(92, 340); path.cubicTo(119, 334, 115, 372, 92, 364);
        color(0xff9baf9b); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(5); c.drawPath(path, paint);
        paint.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 6; i++) {
            float x = 1045 + i * 39, y = 135 + (float) Math.sin(i * Math.PI / 5) * 28;
            line(c, x, y, x + 39, 135 + (float) Math.sin((i + 1) * Math.PI / 5) * 28, 2, 0xffa2aa7b);
            triangle(c, x + 19, y + 6, 12, 23, i % 2 == 0 ? 0xff7c9e86 : 0xffc2ae73);
        }
        fanous(c, 1215, 279, .7f);
        color(0xff426e60); c.drawRoundRect(1068, 360, 1158, 423, 4, 4, paint);
        color(0xff819976); c.drawRoundRect(1167, 383, 1235, 425, 4, 4, paint);
        line(c, 1113, 360, 1113, 423, 6, 0xffc8ba86);
        line(c, 1201, 383, 1201, 425, 5, 0xffd4c49b);
        line(c, 1068, 378, 1158, 378, 4, 0xffc8ba86);
    }

    private void seasonTree(Canvas c, float x, boolean blossoms) {
        line(c, x, 420, x - 6, 162, 11, 0xff554a42);
        for (int i = 0; i < 5; i++) for (int side = -1; side <= 1; side += 2) {
            float y = 365 - i * 45, tip = x + side * (55 + i * 9);
            line(c, x - 4, y, tip, y - 48, 5 - i * .6f, 0xff665545);
            for (int j = 0; j < 5; j++) {
                float xx = tip + (j - 2) * 10, yy = y - 48 + j % 2 * 8;
                if (blossoms) {
                    for (int petal = 0; petal < 5; petal++) {
                        double angle = petal * Math.PI * .4;
                        oval(c, xx + (float) Math.cos(angle) * 5, yy + (float) Math.sin(angle) * 5,
                                4, 3, j % 2 == 0 ? 0xffcfb6bb : 0xffa9889b);
                    }
                    oval(c, xx, yy, 2, 2, 0xffc7bd85);
                } else oval(c, xx, yy, 14, 7, (i + j) % 2 == 0 ? 0xffb3834d : 0xff8f663f);
            }
        }
    }

    private void spring(Canvas c) {
        ground(c, 0xff294237, 0xff344c3f);
        seasonBanks(c, 0xff294237);
        seasonTree(c, 68, true); seasonTree(c, 1213, true);
        for (int side = 0; side < 2; side++) for (int i = 0; i < 5; i++) {
            float x = (side == 0 ? 80 : 1090) + i * 27, y = 400 + i % 2 * 14;
            line(c, x, 424, x, y - 35, 3, 0xff5c7960);
            oval(c, x - 7, y - 12, 10, 3, 0xff6d8769);
            path.reset(); path.moveTo(x - 10, y - 42); path.lineTo(x - 3, y - 36);
            path.lineTo(x, y - 46); path.lineTo(x + 4, y - 36); path.lineTo(x + 11, y - 42);
            path.quadTo(x + 11, y - 20, x, y - 24); path.quadTo(x - 11, y - 22, x - 10, y - 42);
            path.close(); color(i % 2 == 0 ? 0xffc191a1 : 0xffd3b685); c.drawPath(path, paint);
        }
    }

    private void autumn(Canvas c) {
        ground(c, 0xff3b3029, 0xff4a3c30);
        seasonBanks(c, 0xff3b3029);
        seasonTree(c, 68, false); seasonTree(c, 1213, false);
        path.reset(); path.moveTo(72, 370); path.cubicTo(72, 300, 213, 300, 213, 370);
        color(0xff94784e); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(6); c.drawPath(path, paint);
        paint.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 4; i++) {
            float x = 94 + i * 32, y = 359 + i % 2 * 7;
            oval(c, x, y, 19, 20, i % 2 == 0 ? 0xffad7054 : 0xffb89d61);
            line(c, x, y - 18, x + 2, y - 26, 3, 0xff6f6e47);
        }
        path.reset(); path.moveTo(58, 368); path.lineTo(228, 368); path.lineTo(206, 424);
        path.lineTo(81, 424); path.close(); color(0xff8c6944); c.drawPath(path, paint);
        for (int i = 0; i < 5; i++) line(c, 81 + i * 26, 375, 87 + i * 25, 419, 2, 0xffb3925f);
        line(c, 67, 382, 219, 382, 3, 0xffbc9b68);
        for (int i = 0; i < 3; i++) {
            float x = 1080 + i * 40;
            oval(c, x, 394 + i % 2 * 15, 12, 18, 0xffa48253);
            oval(c, x, 383 + i % 2 * 15, 16, 7, 0xff6b5a42);
            line(c, x, 377 + i % 2 * 15, x + 4, 369 + i % 2 * 15, 3, 0xff7c7048);
        }
    }

    private void seasonBanks(Canvas c, int ink) {
        if (overlay) return;
        for (int side = 0; side < 2; side++) {
            c.save();
            if (side == 1) { c.translate(1280, 0); c.scale(-1, 1); }
            path.reset(); path.moveTo(0, 426); path.cubicTo(64, 413, 170, 416, 232, 426);
            path.cubicTo(251, 548, 313, 670, 425, 720); path.lineTo(0, 720); path.close();
            color(ink); c.drawPath(path, paint); c.restore();
        }
    }

    private void diwali(Canvas c) {
        // Floral rangoli and diyas frame the floor; no religious figure is implied.
        for (int i = 0; i < 16; i++) {
            double angle = i * Math.PI / 8;
            float x = 118 + (float) Math.cos(angle) * 72, y = 385 + (float) Math.sin(angle) * 34;
            c.save(); c.translate(x, y); c.rotate(i * 22.5f);
            oval(c, 0, 0, 15, 5, i % 2 == 0 ? 0xffb77370 : 0xffd09e59); c.restore();
        }
        oval(c, 118, 385, 34, 17, 0xff825069);
        diya(c, 118, 380, .85f);
        diya(c, 80, 315, 1.15f); diya(c, 160, 337, .8f);
        for (int i = 0; i < 4; i++) diya(c, 1126 + (i % 2) * 70,
                330 + (i / 2) * 58, .85f + (i % 2) * .15f);
        for (int side = 0; side < 2; side++) {
            c.save(); c.translate(0, 90);
            if (side == 1) { c.translate(1280, 0); c.scale(-1, 1); }
            path.reset(); path.moveTo(0, 35); path.quadTo(98, 143, 224, 40);
            color(0xff7d7250); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2);
            c.drawPath(path, paint); paint.setStyle(Paint.Style.FILL);
            for (int i = 0; i < 18; i++) {
                float t = i / 17f;
                float x = 224 * t, y = 35 + 184 * t * (1 - t);
                oval(c, x, y, 7, 10, i % 3 == 0 ? 0xffbb7941 : 0xffd9a353);
            }
            c.restore();
        }
    }
}
