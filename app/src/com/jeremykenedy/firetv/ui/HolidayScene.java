package com.jeremykenedy.firetv.ui;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import java.io.IOException;
import java.io.InputStream;

/** Scene artwork cached separately from the moving seasonal particles. */
final class HolidayScene {
    private final AssetManager assets;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Path path = new Path();
    private final RectF bounds = new RectF();
    private Bitmap bitmap;
    private String scene = "";
    private HolidayThemes.Theme palette;
    private boolean overlay;
    private int width, height;

    HolidayScene(AssetManager assets) {
        this.assets = assets;
    }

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
        if (!overlay && drawArtwork(canvas)) return;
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
        else if ("valentine".equals(id)) valentine(canvas);
        else if ("st_patrick".equals(id)) stPatrick(canvas);
        else if ("easter".equals(id)) easter(canvas);
        else if ("kwanzaa".equals(id)) kwanzaa(canvas);
        else if ("thanksgiving".equals(id)) thanksgiving(canvas);
        else if ("summer".equals(id)) summer(canvas);
        else if ("epiphany".equals(id)) epiphany(canvas);
        else if ("eid_adha".equals(id)) eidAdha(canvas);
        else if ("passover".equals(id)) passover(canvas);
        else if ("rosh_hashanah".equals(id)) roshHashanah(canvas);
        else if ("yom_kippur".equals(id)) yomKippur(canvas);
        else if ("sukkot".equals(id)) sukkot(canvas);
        else if ("purim".equals(id)) purim(canvas);
        else if ("holi".equals(id)) holi(canvas);
        else if ("navratri".equals(id)) navratri(canvas);
        else if ("janmashtami".equals(id)) janmashtami(canvas);
        else if ("ganesh_chaturthi".equals(id)) ganeshChaturthi(canvas);
        else if ("vaisakhi".equals(id)) vaisakhi(canvas);
        else if ("gurpurab".equals(id)) gurpurab(canvas);
        else if ("vesak".equals(id)) vesak(canvas);
        else if ("losar".equals(id)) losar(canvas);
        else if ("obon".equals(id)) obon(canvas);
        else if ("mahavir_jayanti".equals(id)) mahavirJayanti(canvas);
        else if ("paryushan".equals(id)) paryushan(canvas);
        else if ("naw_ruz".equals(id)) nawRuz(canvas);
        else if ("ridvan".equals(id)) ridvan(canvas);
        else if ("nowruz".equals(id)) nowruz(canvas);
        else if ("mehrgan".equals(id)) mehrgan(canvas);
        else if ("independence".equals(id)) independence(canvas);
        else if ("juneteenth".equals(id)) juneteenth(canvas);
        paint.setShader(null);
    }

    private boolean drawArtwork(Canvas canvas) {
        try (InputStream stream = assets.open("holiday-scenes/" + scene + ".png")) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = 2;
            Bitmap artwork = BitmapFactory.decodeStream(stream, null, options);
            if (artwork == null) return false;
            try {
                bounds.set(0, 0, 1280, 720);
                paint.setShader(null);
                canvas.drawBitmap(artwork, null, bounds, paint);
            } finally {
                artwork.recycle();
            }
            return true;
        } catch (IOException unavailable) {
            return false;
        }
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

    private void heart(Canvas c, float x, float y, float size, int ink) {
        path.reset(); path.moveTo(x, y - size * .25f);
        path.cubicTo(x - size, y - size * 1.15f, x - size * 1.4f, y + size * .1f, x, y + size);
        path.cubicTo(x + size * 1.4f, y + size * .1f, x + size, y - size * 1.15f, x, y - size * .25f);
        path.close(); color(ink); c.drawPath(path, paint);
    }

    private void rose(Canvas c, float x, float y, float size) {
        for (int i = 0; i < 7; i++) {
            double angle = i * Math.PI * 2 / 7;
            oval(c, x + (float) Math.cos(angle) * size * .55f,
                    y + (float) Math.sin(angle) * size * .55f, size * .55f, size * .45f,
                    i % 2 == 0 ? 0xffbd7f8c : 0xffa66379);
        }
        oval(c, x, y, size * .48f, size * .45f, 0xffd19aa4);
        line(c, x - size * .2f, y, x + size * .15f, y - size * .15f, 1, 0xff9c5c72);
    }

    private void gardenGrass(Canvas c, int ink) {
        for (int side = 0; side < 2; side++) for (int i = 0; i < 11; i++) {
            float x = (side == 0 ? 15 : 1025) + i * 23;
            line(c, x, 425, x - 7, 409 - i % 3 * 7, 2, ink);
            line(c, x, 425, x + 8, 413 - i % 4 * 5, 2, ink);
        }
    }

    private void valentine(Canvas c) {
        ground(c, 0xff382832, 0xff4b333b); seasonBanks(c, 0xff382832);
        // Roses climb a garden trellis rather than float over the wallpaper.
        line(c, 48, 425, 48, 276, 7, 0xff79616a);
        line(c, 229, 425, 229, 276, 7, 0xff79616a);
        path.reset(); path.moveTo(48, 279); path.cubicTo(48, 184, 229, 184, 229, 279);
        color(0xff8e7177); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(8);
        c.drawPath(path, paint); paint.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 5; i++) {
            float y = 300 + i * 24;
            line(c, 49, y, 229, y, 2, 0xff604f5c);
            oval(c, 42, y - 3, 15, 5, 0xff60735a);
            oval(c, 237, y - 11, 14, 5, 0xff53694f);
            rose(c, i % 2 == 0 ? 46 : 232, y - 10, 10);
        }
        rose(c, 80, 224, 13); rose(c, 140, 208, 14); rose(c, 203, 228, 12);
        heart(c, 139, 305, 25, 0xffbc7387);
        line(c, 139, 231, 139, 281, 2, 0xffb79488);
        for (int i = 0; i < 3; i++) {
            float y = 345 + i * 15;
            line(c, 1050, y, 1235, y, 8, 0xff8a6b62);
        }
        line(c, 1064, 339, 1064, 425, 7, 0xff69574f);
        line(c, 1220, 339, 1220, 425, 7, 0xff69574f);
        line(c, 1043, 395, 1242, 395, 11, 0xffa17b68);
        heart(c, 1146, 358, 20, 0xffc58d97);
        path.reset(); path.moveTo(1026, 185); path.quadTo(1138, 240, 1250, 185);
        color(0xffb79c89); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2);
        c.drawPath(path, paint); paint.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 5; i++) {
            float x = 1040 + i * 49, y = 192 + (float) Math.sin(i * Math.PI / 4) * 25;
            line(c, x, y, x, y + 18, 1.5f, 0xffa78c79);
            heart(c, x, y + 24, 10, i % 2 == 0 ? 0xffa66c80 : 0xffd0a0a5);
        }
        gardenGrass(c, 0xff647451);
    }

    private void shamrock(Canvas c, float x, float y, float size) {
        c.save(); c.translate(x, y);
        for (int i = 0; i < 3; i++) {
            c.save(); c.rotate(i * 120);
            heart(c, 0, -13 * size, 13 * size, i == 1 ? 0xff7a9b63 : 0xff628a59);
            line(c, 0, -19 * size, 0, 0, size, 0xffa3b77c); c.restore();
        }
        line(c, 0, 0, -3 * size, 28 * size, 2.5f * size, 0xff6f935d);
        c.restore();
    }

    private void stPatrick(Canvas c) {
        ground(c, 0xff253d32, 0xff344d3b); seasonBanks(c, 0xff253d32);
        color(0xff757c70); c.drawRoundRect(43, 307, 236, 424, 4, 4, paint);
        triangle(c, 139, 239, 111, 76, 0xff4b6653);
        line(c, 32, 314, 139, 241, 6, 0xff94a083);
        line(c, 139, 241, 246, 314, 6, 0xff94a083);
        color(0xff666f64); c.drawRect(191, 253, 215, 294, paint);
        color(0xffc4bd86); c.drawRoundRect(62, 330, 102, 365, 3, 3, paint);
        c.drawRoundRect(175, 330, 215, 365, 3, 3, paint);
        line(c, 82, 330, 82, 365, 3, 0xff5b6b57);
        line(c, 195, 330, 195, 365, 3, 0xff5b6b57);
        color(0xff354f3f); c.drawRoundRect(122, 356, 156, 424, 13, 13, paint);
        oval(c, 148, 391, 2, 2, 0xffc7b67b);
        for (int i = 0; i < 5; i++) {
            line(c, 49, 375 + i * 9, 111, 375 + i * 9, 1, 0xff949a84);
            line(c, 164, 375 + i * 9, 232, 375 + i * 9, 1, 0xff949a84);
        }
        shamrock(c, 139, 338, .53f);
        for (int i = 0; i < 3; i++) {
            float x = 1050 + i * 84;
            color(0xff8c7957); c.drawRoundRect(x - 27, 389, x + 29, 424, 4, 4, paint);
            line(c, x - 30, 389, x + 32, 389, 5, 0xffb0a179);
            shamrock(c, x, 360 - i % 2 * 29, 1.05f);
        }
        gardenGrass(c, 0xff678360);
    }

    private void paintedEgg(Canvas c, float x, float y, float size, int ink, boolean dots) {
        c.save(); c.translate(x, y); c.scale(size, size);
        path.reset(); path.moveTo(0, -25);
        path.cubicTo(-14, -25, -26, 12, -12, 22);
        path.cubicTo(0, 32, 27, 21, 19, 1);
        path.cubicTo(15, -13, 10, -25, 0, -25); path.close();
        color(ink); c.drawPath(path, paint);
        if (dots) for (int i = 0; i < 5; i++)
            oval(c, -9 + i % 3 * 9, -8 + i / 3 * 15, 2.5f, 2.5f, 0xffe0d6b6);
        else {
            line(c, -16, 5, 19, 5, 5, 0xffe0d1b1);
            line(c, -16, 13, 16, 13, 2, 0xff887b94);
        }
        c.restore();
    }

    private void easter(Canvas c) {
        ground(c, 0xff33453a, 0xff455740); seasonBanks(c, 0xff33453a);
        // A low picket fence joins the basket to the garden edge.
        for (int i = 0; i < 6; i++) {
            float x = 29 + i * 40;
            color(0xff87907a); c.drawRect(x, 324, x + 13, 425, paint);
            triangle(c, x + 6.5f, 312, 6.5f, 12, 0xff9da58a);
        }
        line(c, 22, 348, 250, 348, 7, 0xff6d7d67);
        line(c, 22, 401, 250, 401, 7, 0xff6d7d67);
        path.reset(); path.moveTo(69, 368); path.cubicTo(69, 279, 222, 279, 222, 368);
        color(0xffa88b68); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(7);
        c.drawPath(path, paint); paint.setStyle(Paint.Style.FILL);
        paintedEgg(c, 105, 354, .95f, 0xffb5a1bd, true);
        paintedEgg(c, 146, 344, 1, 0xffd0b07e, false);
        paintedEgg(c, 186, 357, .9f, 0xff92b7ad, true);
        path.reset(); path.moveTo(60, 369); path.lineTo(233, 369); path.lineTo(213, 424);
        path.lineTo(79, 424); path.close(); color(0xff94734d); c.drawPath(path, paint);
        for (int i = 0; i < 6; i++) line(c, 78 + i * 25, 375, 83 + i * 24, 420, 2, 0xffc0a477);
        line(c, 67, 385, 226, 385, 3, 0xffc4aa80);
        oval(c, 1133, 382, 39, 39, 0xffc9c3b4);
        oval(c, 1126, 342, 26, 25, 0xffdbd3c3);
        oval(c, 1111, 299, 9, 34, 0xffd5cbbf); oval(c, 1136, 297, 9, 35, 0xffd5cbbf);
        oval(c, 1111, 300, 3, 25, 0xffb39199); oval(c, 1136, 298, 3, 26, 0xffb39199);
        oval(c, 1117, 337, 2.8f, 3, 0xff565455);
        oval(c, 1104, 349, 3, 2.5f, 0xffa47c80);
        oval(c, 1166, 391, 14, 13, 0xffe0d9c8);
        oval(c, 1108, 418, 21, 6, 0xffd8cfbd); oval(c, 1154, 418, 21, 6, 0xffd8cfbd);
        paintedEgg(c, 1216, 405, .72f, 0xffc39dad, false);
        for (int i = 0; i < 4; i++) rose(c, 1040 + i * 58, 420 - i % 2 * 6, 4);
        gardenGrass(c, 0xff7e946b);
    }

    private void corn(Canvas c, float x, float y, float size) {
        c.save(); c.translate(x, y); c.scale(size, size);
        oval(c, 0, 0, 12, 33, 0xffd3b46f);
        for (int row = 0; row < 9; row++) for (int col = 0; col < 3; col++)
            oval(c, -7 + col * 7, -25 + row * 6, 2.2f, 2, 0xff9e8248);
        path.reset(); path.moveTo(0, 34); path.quadTo(-31, 21, -27, -19);
        path.quadTo(-12, -3, 0, 34); path.close(); color(0xff718356); c.drawPath(path, paint);
        path.reset(); path.moveTo(0, 34); path.quadTo(34, 7, 24, -24);
        path.quadTo(9, -4, 0, 34); path.close(); color(0xff899566); c.drawPath(path, paint);
        c.restore();
    }

    private void kwanzaa(Canvas c) {
        ground(c, 0xff34362b, 0xff444330); seasonBanks(c, 0xff34362b);
        color(0xff79533d); c.drawRoundRect(27, 401, 253, 411, 3, 3, paint);
        line(c, 45, 411, 45, 425, 7, 0xff654b38);
        line(c, 235, 411, 235, 425, 7, 0xff654b38);
        color(0xffb59b65); c.drawRect(36, 390, 244, 401, paint);
        for (int i = 0; i < 26; i++) line(c, 39 + i * 8, 390, 39 + i * 8, 401, 1, 0xff796b44);
        line(c, 37, 394, 243, 394, 1, 0xffd2ba83);
        color(0xff9b7148); c.drawRoundRect(43, 374, 230, 384, 3, 3, paint);
        line(c, 136, 384, 136, 396, 7, 0xff9b7148);
        color(0xffa47c50); c.drawRoundRect(101, 395, 172, 400, 2, 2, paint);
        // Seven equal candles: three red, black in the center, then three green.
        for (int i = 0; i < 7; i++) {
            float x = 55 + i * 27;
            color(i < 3 ? 0xffb34f47 : i == 3 ? 0xff252527 : 0xff47794e);
            c.drawRoundRect(x - 6, 290, x + 6, 372, 2, 2, paint);
            line(c, x, 290, x, 286, 1.5f, 0xffb9a67c);
            flame(c, x, 279, 6);
        }
        corn(c, 1080, 357, 1); corn(c, 1235, 370, .88f);
        oval(c, 1156, 399, 67, 23, 0xff93744b);
        oval(c, 1156, 388, 67, 10, 0xffc3a372);
        oval(c, 1123, 379, 19, 18, 0xffaa6551);
        oval(c, 1160, 378, 21, 18, 0xffc89454);
        oval(c, 1195, 381, 18, 16, 0xff81915b);
        line(c, 1123, 363, 1126, 356, 3, 0xff6b7247);
        oval(c, 1143, 363, 11, 3, 0xff89985c);
        for (int i = 0; i < 5; i++) line(c, 1102 + i * 25, 404, 1111 + i * 22, 418, 1.5f, 0xffc0a270);
    }

    private void squash(Canvas c, float x, float y, float size) {
        oval(c, x - size * 13, y, size * 18, size * 22, 0xffad784b);
        oval(c, x + size * 13, y, size * 18, size * 22, 0xffad784b);
        oval(c, x, y, size * 17, size * 24, 0xffc59759);
        line(c, x, y - size * 23, x + size * 3, y - size * 33, size * 4, 0xff6c794d);
    }

    private void thanksgiving(Canvas c) {
        ground(c, 0xff42362a, 0xff51422f); seasonBanks(c, 0xff42362a);
        path.reset(); path.moveTo(207, 340); path.cubicTo(145, 307, 84, 269, 47, 291);
        path.cubicTo(24, 310, 47, 334, 70, 318); path.quadTo(44, 318, 58, 305);
        path.cubicTo(82, 292, 119, 369, 197, 414); path.close();
        color(0xffa58250); c.drawPath(path, paint);
        for (int i = 0; i < 5; i++) {
            float x = 82 + i * 24, y = 305 + i * 11;
            line(c, x, y, x - 10, y + 29 + i * 6, 2, 0xffd0b07b);
        }
        oval(c, 202, 374, 28, 42, 0xffc09b63);
        oval(c, 207, 375, 21, 34, 0xff5b4630);
        squash(c, 162, 401, .73f);
        oval(c, 211, 397, 17, 18, 0xffa9614b); oval(c, 245, 406, 15, 15, 0xffb69552);
        line(c, 211, 380, 214, 373, 3, 0xff708151);
        corn(c, 242, 355, .68f);
        for (int i = 0; i < 7; i++) {
            c.save(); c.translate(1149, 379); c.rotate(-75 + i * 25);
            oval(c, 0, -42, 12, 42, i % 2 == 0 ? 0xff9c784d : 0xff795d43);
            oval(c, 0, -72, 8, 8, 0xffc1a16a);
            line(c, 0, -12, 0, -65, 1, 0xffb69a6b); c.restore();
        }
        oval(c, 1165, 383, 43, 29, 0xff665441);
        oval(c, 1162, 385, 25, 19, 0xff8b6e4b);
        line(c, 1196, 377, 1209, 343, 12, 0xff837964);
        oval(c, 1212, 335, 11, 13, 0xff929c93);
        triangle(c, 1224, 335, 9, 6, 0xffc1a273);
        oval(c, 1216, 332, 2, 2, 0xff242e2c);
        line(c, 1219, 340, 1217, 353, 4, 0xffa65d51);
        line(c, 1152, 407, 1147, 425, 3, 0xffa9966c);
        line(c, 1174, 407, 1179, 425, 3, 0xffa9966c);
        line(c, 1139, 425, 1155, 425, 2, 0xffa9966c);
        line(c, 1171, 425, 1187, 425, 2, 0xffa9966c);
        gardenGrass(c, 0xff8a865b);
    }

    private void summer(Canvas c) {
        ground(c, 0xff424a35, 0xff565b3b); seasonBanks(c, 0xff424a35);
        softLight(c, 126, 236, 96, 0x1cc9b27d);
        oval(c, 126, 236, 45, 45, 0xffd8bd7a);
        oval(c, 126, 236, 36, 36, 0xffe6cf96);
        for (int i = 0; i < 12; i++) {
            double angle = i * Math.PI / 6;
            line(c, 126 + (float) Math.cos(angle) * 55, 236 + (float) Math.sin(angle) * 55,
                    126 + (float) Math.cos(angle) * 69, 236 + (float) Math.sin(angle) * 69, 2, 0xffb9a775);
        }
        // A weathered sun-marker stone rests on the meadow bank.
        path.reset(); path.moveTo(112, 424); path.lineTo(117, 294); path.lineTo(139, 273);
        path.lineTo(171, 280); path.lineTo(185, 309); path.lineTo(179, 424); path.close();
        color(0xff8e9582); c.drawPath(path, paint);
        path.reset(); path.moveTo(117, 294); path.lineTo(139, 273); path.lineTo(146, 423);
        path.lineTo(112, 424); path.close(); color(0xffa3a58b); c.drawPath(path, paint);
        line(c, 160, 306, 158, 367, 2, 0xff717e6d);
        line(c, 120, 388, 139, 380, 2, 0xff78836d);
        for (int i = 0; i < 4; i++) {
            float x = 1041 + i * 62, y = 319 + i % 2 * 30;
            line(c, x, 425, x, y, 4, 0xff7b8e59);
            oval(c, x - 12, y + 54, 17, 6, 0xff8c9b66);
            oval(c, x + 13, y + 35, 16, 5, 0xff71894f);
            for (int petal = 0; petal < 12; petal++) {
                c.save(); c.translate(x, y); c.rotate(petal * 30);
                oval(c, 0, -16, 6, 14, petal % 2 == 0 ? 0xffd2ba75 : 0xffbea25e); c.restore();
            }
            oval(c, x, y, 13, 13, 0xff796747);
            for (int dot = 0; dot < 5; dot++) oval(c, x - 5 + dot % 3 * 5, y - 3 + dot / 3 * 6, 1.3f, 1.3f, 0xffb39962);
        }
        gardenGrass(c, 0xff9ba26d);
    }

    private void table(Canvas c, float x, float y, float w, int cloth) {
        color(0xff6e5445); c.drawRoundRect(x, y, x + w, y + 9, 3, 3, paint);
        line(c, x + 15, y + 9, x + 12, 425, 6, 0xff594b42);
        line(c, x + w - 15, y + 9, x + w - 12, 425, 6, 0xff594b42);
        color(cloth); c.drawRect(x + 5, y - 4, x + w - 5, y + 15, paint);
    }

    private void bowl(Canvas c, float x, float y, float w, int ink) {
        path.reset(); path.moveTo(x - w, y); path.quadTo(x, y + w, x + w, y);
        path.close(); color(ink); c.drawPath(path, paint);
        oval(c, x, y, w, w * .18f, 0xffd2b88c);
    }

    private void goblet(Canvas c, float x, float y, float size) {
        bowl(c, x, y, 17 * size, 0xffad946d);
        line(c, x, y + 12 * size, x, y + 38 * size, 3 * size, 0xffbda57c);
        oval(c, x, y + 39 * size, 13 * size, 3 * size, 0xffc9b48a);
    }

    private void book(Canvas c, float x, float y, float size, int ink) {
        c.save(); c.translate(x, y); c.scale(size, size);
        path.reset(); path.moveTo(0, 3); path.quadTo(-29, -11, -55, -5);
        path.lineTo(-55, 35); path.quadTo(-29, 29, 0, 43);
        path.quadTo(29, 29, 55, 35); path.lineTo(55, -5); path.quadTo(29, -11, 0, 3);
        path.close(); color(ink); c.drawPath(path, paint);
        line(c, 0, 5, 0, 41, 2, 0xff8c857a);
        for (int i = 0; i < 4; i++) {
            line(c, -45, 5 + i * 7, -12, 10 + i * 7, 1, 0xffb8ad96);
            line(c, 12, 10 + i * 7, 45, 5 + i * 7, 1, 0xffb8ad96);
        }
        c.restore();
    }

    private void lotus(Canvas c, float x, float y, float size, int ink) {
        c.save(); c.translate(x, y); c.scale(size, size);
        for (int i = -2; i <= 2; i++) {
            c.save(); c.rotate(i * 24);
            path.reset(); path.moveTo(0, 15); path.quadTo(-23, -8, 0, -44);
            path.quadTo(23, -8, 0, 15); path.close(); color(ink); c.drawPath(path, paint);
            line(c, 0, 10, 0, -29, 1, 0xffe2c9b8); c.restore();
        }
        oval(c, 0, 18, 44, 7, 0xff648779); c.restore();
    }

    private void wheat(Canvas c, float x, float y, float size) {
        line(c, x, y, x, y - 78 * size, 2 * size, 0xffba9b61);
        for (int i = 0; i < 7; i++) {
            float yy = y - (30 + i * 7) * size;
            line(c, x, yy, x - 11 * size, yy - 10 * size, 5 * size, 0xffcdb477);
            line(c, x, yy, x + 11 * size, yy - 10 * size, 5 * size, 0xffbfa064);
        }
    }

    private void fruit(Canvas c, float x, float y, float size, int ink) {
        oval(c, x - size * 5, y, size * 13, size * 16, ink);
        oval(c, x + size * 5, y, size * 13, size * 16, ink);
        line(c, x, y - size * 14, x + size * 3, y - size * 24, 3 * size, 0xff7e7453);
        oval(c, x + size * 9, y - size * 19, size * 8, size * 3, 0xff8b9c64);
    }

    private void pointedStar(Canvas c, float x, float y, float radius, int points, int ink) {
        path.reset();
        for (int i = 0; i < points * 2; i++) {
            double a = i * Math.PI / points - Math.PI / 2;
            float r = i % 2 == 0 ? radius : radius * .52f;
            float xx = x + (float) Math.cos(a) * r, yy = y + (float) Math.sin(a) * r;
            if (i == 0) path.moveTo(xx, yy); else path.lineTo(xx, yy);
        }
        path.close(); color(ink); c.drawPath(path, paint);
    }

    private void crown(Canvas c, float x, float y, float size) {
        c.save(); c.translate(x, y); c.scale(size, size);
        path.reset(); path.moveTo(-35, 0); path.lineTo(-44, -39); path.lineTo(-18, -21);
        path.lineTo(0, -49); path.lineTo(18, -21); path.lineTo(44, -39); path.lineTo(35, 0);
        path.close(); color(0xffb89a60); c.drawPath(path, paint);
        line(c, -35, -4, 35, -4, 5, 0xffe2c693);
        oval(c, 0, -18, 4, 5, 0xffa6747f); c.restore();
    }

    private void epiphany(Canvas c) {
        ground(c, 0xff293044, 0xff3c4052); seasonBanks(c, 0xff293044);
        pointedStar(c, 131, 199, 48, 8, 0xffd9c18b);
        for (int i = 0; i < 3; i++) {
            float x = 62 + i * 76, y = 405 - i % 2 * 28;
            color(0xff74647f); c.drawRoundRect(x - 29, y - 38, x + 29, y, 4, 4, paint);
            line(c, x, y - 38, x, y, 4, 0xffc5aa70);
            crown(c, x, y - 38, .55f);
        }
        table(c, 1030, 404, 225, 0xff60506e);
        goblet(c, 1070, 354, 1); bowl(c, 1145, 384, 29, 0xff9c855b);
        color(0xffac956a); c.drawRoundRect(1201, 349, 1231, 399, 8, 8, paint);
        oval(c, 1216, 347, 12, 4, 0xffd8bc81);
    }

    private void prayerArch(Canvas c, float x, float y, float size, int ink) {
        c.save(); c.translate(x, y); c.scale(size, size);
        path.reset(); path.moveTo(-62, 0); path.lineTo(-62, -105);
        path.quadTo(-60, -145, 0, -180); path.quadTo(60, -145, 62, -105);
        path.lineTo(62, 0); path.close(); color(ink); c.drawPath(path, paint);
        path.reset(); path.moveTo(-45, 0); path.lineTo(-45, -100);
        path.quadTo(-45, -130, 0, -158); path.quadTo(45, -130, 45, -100);
        path.lineTo(45, 0); path.close(); color(0xff242b3c); c.drawPath(path, paint);
        c.restore();
    }

    private void eidAdha(Canvas c) {
        ground(c, 0xff363044, 0xff443c50); seasonBanks(c, 0xff363044);
        prayerArch(c, 139, 425, 1.35f, 0xff87775e);
        pointedStar(c, 139, 297, 28, 8, 0xffc7ae76);
        table(c, 1020, 404, 233, 0xff716777);
        bowl(c, 1070, 384, 34, 0xffb19768); bowl(c, 1163, 384, 34, 0xffb19768);
        for (int i = 0; i < 5; i++) fruit(c, 1046 + i * 22, 374 - i % 2 * 10, .48f, 0xffaa805a);
        goblet(c, 1224, 358, 1);
        for (int i = 0; i < 3; i++) pointedStar(c, 1060 + i * 78, 198 + i % 2 * 33, 13, 8, 0xffbcaa7d);
    }

    private void passover(Canvas c) {
        ground(c, 0xff344039, 0xff455044); seasonBanks(c, 0xff344039);
        table(c, 24, 405, 235, 0xffbdb5a0);
        oval(c, 143, 362, 86, 31, 0xff82969c);
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3;
            oval(c, 143 + (float) Math.cos(a) * 60, 362 + (float) Math.sin(a) * 20,
                    14, 7, i % 2 == 0 ? 0xff869666 : 0xffbaaa7a);
        }
        goblet(c, 60, 300, 1);
        table(c, 1020, 405, 235, 0xffbdb5a0);
        for (int i = 0; i < 3; i++) {
            color(0xffc6b17d); c.drawRect(1040 + i * 3, 355 - i * 7, 1150 + i * 3, 388 - i * 7, paint);
            for (int j = 0; j < 15; j++) oval(c, 1050 + i * 3 + j % 5 * 20, 350 - i * 7 + j / 5 * 10, 1, 1, 0xff857453);
        }
        book(c, 1202, 347, .75f, 0xffded5ba);
    }

    private void roshHashanah(Canvas c) {
        ground(c, 0xff483b2a, 0xff5c4a31); seasonBanks(c, 0xff483b2a);
        table(c, 25, 405, 228, 0xff9d8057);
        fruit(c, 77, 378, 1.2f, 0xffb57055); fruit(c, 126, 380, 1, 0xffc58c63);
        color(0xffb79853); c.drawRoundRect(170, 350, 222, 399, 8, 8, paint);
        oval(c, 196, 348, 28, 6, 0xffdac181); line(c, 194, 347, 226, 321, 4, 0xffcdb68b);
        table(c, 1025, 405, 230, 0xff9d8057);
        path.reset(); path.moveTo(1047, 395); path.cubicTo(1096, 379, 1175, 403, 1211, 331);
        path.quadTo(1238, 273, 1183, 271); path.quadTo(1153, 273, 1164, 306);
        path.quadTo(1172, 282, 1194, 295); path.quadTo(1201, 352, 1044, 371);
        path.close(); color(0xffb7a17a); c.drawPath(path, paint);
        fruit(c, 1075, 354, .85f, 0xff975850);
    }

    private void yomKippur(Canvas c) {
        ground(c, 0xff343b43, 0xff454c54); seasonBanks(c, 0xff343b43);
        table(c, 27, 405, 225, 0xffc6c7bf);
        for (int i = 0; i < 3; i++) line(c, 30, 407 - i * 4, 246, 407 - i * 4, 2, 0xff65768c);
        book(c, 139, 350, 1.4f, 0xffdeddd0);
        table(c, 1040, 405, 200, 0xffc6c7bf);
        for (int i = 0; i < 2; i++) {
            float x = 1090 + i * 94;
            color(0xffdedbd0); c.drawRoundRect(x - 13, 318, x + 13, 401, 5, 5, paint);
            flame(c, x, 305, 8);
        }
        prayerArch(c, 139, 325, .65f, 0xff69798b);
    }

    private void sukkot(Canvas c) {
        ground(c, 0xff304635, 0xff43573d); seasonBanks(c, 0xff304635);
        for (int x : new int[]{36, 242}) line(c, x, 425, x, 238, 10, 0xff8b7856);
        for (int i = 0; i < 11; i++) line(c, 30 + i * 21, 244, 34 + i * 21, 221 + i % 3 * 5, 9, 0xff6e8759);
        line(c, 30, 250, 248, 250, 9, 0xff9a8257);
        for (int i = 0; i < 5; i++) {
            line(c, 59 + i * 39, 250, 59 + i * 39, 281 + i % 2 * 16, 1, 0xffc0a46e);
            fruit(c, 59 + i * 39, 290 + i % 2 * 16, .55f, 0xffb98653);
        }
        table(c, 65, 395, 150, 0xff8e9c6b);
        for (int i = 0; i < 6; i++) {
            float x = 1110 + i * 9;
            line(c, 1140, 423, x, 233 + i % 3 * 15, 3, 0xff809357);
            for (int j = 0; j < 8; j++) line(c, x, 253 + j * 15, x - 16, 239 + j * 15, 2, 0xff8fa367);
        }
        oval(c, 1210, 402, 21, 16, 0xffccb66d);
    }

    private void purim(Canvas c) {
        ground(c, 0xff44314c, 0xff57405d); seasonBanks(c, 0xff44314c);
        path.reset(); path.moveTo(43, 251); path.quadTo(139, 211, 236, 251);
        path.quadTo(219, 345, 139, 301); path.quadTo(60, 345, 43, 251);
        path.close(); color(0xffb48da7); c.drawPath(path, paint);
        oval(c, 92, 270, 24, 10, 0xff302939); oval(c, 185, 270, 24, 10, 0xff302939);
        line(c, 223, 305, 246, 419, 6, 0xffc2a276);
        for (int i = 0; i < 3; i++) star(c, 69 + i * 67, 240, 8, 0xffdec28e);
        table(c, 1025, 405, 230, 0xff94738e);
        for (int i = 0; i < 3; i++) {
            float x = 1065 + i * 65;
            triangle(c, x, 349 + i % 2 * 14, 25, 43, 0xffc7a773);
            triangle(c, x, 361 + i % 2 * 14, 11, 20, 0xff73506a);
        }
        line(c, 1100, 288, 1100, 335, 7, 0xffb49468);
        color(0xff8f6e96); c.drawRect(1076, 268, 1160, 302, paint);
    }

    private void holi(Canvas c) {
        ground(c, 0xff48384c, 0xff59435b); seasonBanks(c, 0xff48384c);
        int[] inks = {0xffb66e9e, 0xffceaa60, 0xff6d9cad, 0xff91a667};
        for (int side = 0; side < 2; side++) {
            float offset = side * 1000;
            table(c, offset + 24, 405, 232, 0xff9a7e8f);
            for (int i = 0; i < 3; i++) {
                float x = offset + 66 + i * 73;
                bowl(c, x, 391, 30, 0xff9f7a61);
                triangle(c, x, 358 - i % 2 * 12, 26, 33 + i % 2 * 12, inks[(i + side) % 4]);
                for (int j = 0; j < 10; j++) oval(c, x + (j % 3 - 1) * 15,
                        300 - j * 9, 3 + j % 3, 4 + j % 2, inks[(i + side) % 4]);
            }
        }
    }

    private void navratri(Canvas c) {
        ground(c, 0xff46394f, 0xff584464); seasonBanks(c, 0xff46394f);
        table(c, 29, 405, 220, 0xff977883);
        oval(c, 139, 359, 62, 40, 0xffb17f5a); oval(c, 139, 326, 39, 9, 0xffd0a26e);
        flame(c, 139, 304, 11);
        for (int i = 0; i < 9; i++) oval(c, 92 + i % 5 * 23, 352 + i / 5 * 20, 4, 4, 0xffdfbb83);
        line(c, 1048, 404, 1217, 238, 11, 0xffb5838f);
        line(c, 1054, 239, 1220, 405, 11, 0xffc7a573);
        for (int i = 0; i < 6; i++) {
            float x = 1066 + i * 27;
            oval(c, x, 257 + i * 27, 5, 5, 0xffe0c699);
            oval(c, x, 385 - i * 27, 5, 5, 0xff7a6892);
        }
        for (int i = 0; i < 7; i++) rose(c, 48 + i * 31, 210 + i % 2 * 13, 7);
    }

    private void janmashtami(Canvas c) {
        ground(c, 0xff2d4747, 0xff3d5951); seasonBanks(c, 0xff2d4747);
        table(c, 25, 405, 230, 0xff8eab99);
        oval(c, 130, 369, 52, 32, 0xffae8c67); oval(c, 130, 344, 35, 8, 0xffe1d9ba);
        for (int i = 0; i < 3; i++) line(c, 119 + i * 12, 343, 119 + i * 12, 367 + i % 2 * 12, 8, 0xffdfd7be);
        line(c, 1045, 388, 1232, 328, 10, 0xffc3ad73);
        for (int i = 0; i < 7; i++) oval(c, 1080 + i * 20, 377 - i * 6.4f, 3, 3, 0xff526862);
        line(c, 1134, 344, 1184, 208, 3, 0xffa9a269);
        oval(c, 1187, 243, 31, 61, 0xff4e8b79);
        oval(c, 1187, 226, 19, 28, 0xffb2b67d);
        oval(c, 1187, 223, 12, 17, 0xff497c9b); oval(c, 1187, 221, 6, 9, 0xff344a68);
    }

    private void ganeshChaturthi(Canvas c) {
        ground(c, 0xff48392e, 0xff5a4634); seasonBanks(c, 0xff48392e);
        prayerArch(c, 140, 425, 1.15f, 0xffb09069);
        oval(c, 140, 281, 34, 36, 0xffc99d78);
        oval(c, 102, 289, 20, 30, 0xffb78c68); oval(c, 178, 289, 20, 30, 0xffb78c68);
        line(c, 143, 299, 143, 336, 16, 0xffcea781);
        line(c, 143, 335, 160, 341, 12, 0xffcea781);
        oval(c, 140, 371, 43, 36, 0xffc69a70);
        oval(c, 110, 405, 35, 11, 0xffc69a70); oval(c, 172, 405, 35, 11, 0xffc69a70);
        crown(c, 140, 254, .6f);
        lotus(c, 1135, 300, 1.1f, 0xffba8e9d);
        table(c, 1026, 405, 224, 0xffac875f);
        for (int i = 0; i < 5; i++) triangle(c, 1062 + i * 35, 366 - i % 2 * 11, 14, 29, 0xffdbc9a1);
    }

    private void gurdwara(Canvas c, float x, float y, float size) {
        c.save(); c.translate(x, y); c.scale(size, size);
        color(0xffc3b99d); c.drawRect(-91, -80, 91, 0, paint);
        c.drawRect(-49, -122, 49, -75, paint);
        oval(c, 0, -123, 49, 40, 0xffb5a16d);
        triangle(c, 0, -171, 7, 16, 0xffdbbf7e);
        line(c, 0, -174, 0, -189, 3, 0xffccae73);
        for (int i = -1; i <= 1; i++) prayerArch(c, i * 56, 0, .28f, 0xff8d8e7c);
        for (int side : new int[]{-1, 1}) {
            color(0xffb8ad90); c.drawRect(side * 72 - 13, -112, side * 72 + 13, -75, paint);
            oval(c, side * 72, -112, 17, 16, 0xffb69d62);
        }
        c.restore();
    }

    private void vaisakhi(Canvas c) {
        ground(c, 0xff49412d, 0xff5e5134); seasonBanks(c, 0xff49412d);
        for (int i = 0; i < 9; i++) wheat(c, 45 + i * 23, 425, 1.1f + i % 3 * .25f);
        line(c, 1051, 425, 1051, 180, 4, 0xffc4a274);
        path.reset(); path.moveTo(1053, 186); path.lineTo(1138, 221); path.lineTo(1053, 249);
        path.close(); color(0xffc79651); c.drawPath(path, paint);
        gurdwara(c, 1165, 425, .8f);
    }

    private void gurpurab(Canvas c) {
        ground(c, 0xff313f50, 0xff405063); seasonBanks(c, 0xff313f50);
        gurdwara(c, 140, 425, 1.2f);
        for (int i = 0; i < 9; i++) oval(c, 35 + i * 26, 324 + i % 2 * 9, 2.5f, 3, 0xffe0c58c);
        table(c, 1033, 405, 216, 0xffa89c7d);
        book(c, 1140, 350, 1.35f, 0xffded5b7);
        path.reset(); path.moveTo(1047, 280); path.quadTo(1140, 225, 1233, 280);
        path.lineTo(1233, 294); path.quadTo(1140, 263, 1047, 294); path.close();
        color(0xff9c815c); c.drawPath(path, paint);
        for (int x : new int[]{1047, 1233}) line(c, x, 285, x, 405, 4, 0xffb69c70);
    }

    private void pagoda(Canvas c, float x, float floor, float size) {
        c.save(); c.translate(x, floor); c.scale(size, size);
        for (int i = 0; i < 3; i++) {
            float y = -i * 53, w = 85 - i * 17;
            color(0xff7b6c61); c.drawRect(-w * .65f, y - 39, w * .65f, y, paint);
            path.reset(); path.moveTo(-w, y - 36); path.quadTo(-w * .5f, y - 43, 0, y - 76);
            path.quadTo(w * .5f, y - 43, w, y - 36); path.close(); color(0xffa38d68); c.drawPath(path, paint);
            line(c, -w, y - 36, w, y - 36, 4, 0xffc4aa7d);
        }
        line(c, 0, -182, 0, -205, 3, 0xffc4aa7d); c.restore();
    }

    private void vesak(Canvas c) {
        ground(c, 0xff30463e, 0xff40594c); seasonBanks(c, 0xff30463e);
        pagoda(c, 139, 425, 1.05f);
        for (int i = 0; i < 3; i++) {
            float x = 1050 + i * 78, y = 381 - i % 2 * 55;
            lotus(c, x, y, .75f, 0xffc2a4aa); flame(c, x, y - 25, 6);
            line(c, x - 33, y + 30, x + 33, y + 30, 1, 0xff799b91);
        }
        moon(c, 1193, 197, 28);
    }

    private void losar(Canvas c) {
        ground(c, 0xff39475a, 0xff536071); seasonBanks(c, 0xff39475a);
        int[] colors = {0xff62839b, 0xffd9d3bd, 0xffb76c63, 0xff739075, 0xffc5ad70};
        for (int side = 0; side < 2; side++) {
            float x = 24 + side * 1000;
            line(c, x, 173, x + 232, 211, 2, 0xffb7ac96);
            for (int i = 0; i < 5; i++) {
                color(colors[i]); c.drawRect(x + 9 + i * 45, 178 + i * 7,
                        x + 43 + i * 45, 217 + i * 7, paint);
            }
        }
        table(c, 25, 405, 228, 0xffa68b75);
        for (int i = 0; i < 3; i++) {
            wheat(c, 67 + i * 64, 381, .75f);
            bowl(c, 67 + i * 64, 383, 26, 0xffba996b);
        }
        goblet(c, 1137, 371, 1.2f); flame(c, 1137, 354, 10);
        pagoda(c, 1225, 425, .4f);
    }

    private void obon(Canvas c) {
        ground(c, 0xff323a49, 0xff445260); seasonBanks(c, 0xff323a49);
        for (int side = 0; side < 2; side++) for (int i = 0; i < 3; i++) {
            float x = 60 + side * 1000 + i * 75, y = 318 + i % 2 * 66;
            color(0xff9c7c68); c.drawRect(x - 23, y - 54, x + 23, y, paint);
            color(0xffd8bd8b); c.drawRect(x - 18, y - 49, x + 18, y - 5, paint);
            flame(c, x, y - 21, 8);
            line(c, x - 31, y + 3, x + 31, y + 3, 7, 0xff9b8367);
            for (int j = 0; j < 3; j++) line(c, x - 25 + j * 4, y + 13 + j * 8, x + 25 - j * 4, y + 13 + j * 8, 2, 0xff6d8390);
        }
    }

    private void jainPavilion(Canvas c, float x, float floor, float size) {
        c.save(); c.translate(x, floor); c.scale(size, size);
        for (int side : new int[]{-1, 1}) {
            line(c, side * 75, 0, side * 75, -136, 10, 0xffc9c5b3);
            line(c, side * 92, -12, side * 58, -12, 5, 0xffb8b39f);
        }
        for (int i = 0; i < 5; i++) {
            color(0xffc6c0a9); c.drawRect(-91 + i * 15, -145 - i * 13, 91 - i * 15, -133 - i * 13, paint);
        }
        line(c, 0, -209, 0, -226, 3, 0xffcbb889);
        line(c, -99, 0, 99, 0, 8, 0xffb3b09e); c.restore();
    }

    private void mahavirJayanti(Canvas c) {
        ground(c, 0xff3c4435, 0xff505641); seasonBanks(c, 0xff3c4435);
        jainPavilion(c, 139, 425, 1.08f);
        oval(c, 139, 307, 14, 17, 0xffd3cdb7);
        path.reset(); path.moveTo(139, 327); path.quadTo(108, 340, 118, 374);
        path.lineTo(160, 374); path.quadTo(171, 340, 139, 327); path.close(); color(0xffd3cdb7); c.drawPath(path, paint);
        oval(c, 139, 384, 39, 11, 0xffd3cdb7);
        lotus(c, 1140, 337, 1.15f, 0xffc7b496);
        table(c, 1040, 405, 200, 0xffb3ac89);
        book(c, 1140, 360, 1, 0xffdfd6b8);
    }

    private void paryushan(Canvas c) {
        ground(c, 0xff354247, 0xff465257); seasonBanks(c, 0xff354247);
        table(c, 30, 405, 220, 0xffc4c9be);
        book(c, 140, 351, 1.55f, 0xffdddccc);
        for (int i = 0; i < 21; i++) {
            double a = i * Math.PI * 2 / 21;
            oval(c, 140 + (float) Math.cos(a) * 64, 300 + (float) Math.sin(a) * 26, 3, 3, 0xffa99a7d);
        }
        jainPavilion(c, 1140, 425, 1.05f);
        lotus(c, 1140, 390, .65f, 0xffc9c7b4);
    }

    private void floweringBranch(Canvas c, float x, float floor, float size) {
        line(c, x, floor, x, floor - 185 * size, 6 * size, 0xff8c7869);
        for (int i = 0; i < 6; i++) {
            float yy = floor - (35 + i * 24) * size;
            float xx = x + (i % 2 == 0 ? 53 : -53) * size;
            line(c, x, yy, xx, yy - 24 * size, 3 * size, 0xff8c7869);
            rose(c, xx, yy - 24 * size, 9 * size);
            rose(c, (xx + x) / 2, yy - 12 * size, 6 * size);
        }
    }

    private void nawRuz(Canvas c) {
        ground(c, 0xff314b42, 0xff455c4c); seasonBanks(c, 0xff314b42);
        floweringBranch(c, 125, 425, 1.2f);
        pointedStar(c, 1150, 237, 43, 9, 0xffc9bd8b);
        for (int i = 0; i < 3; i++) {
            float x = 1061 + i * 82;
            line(c, x, 425, x, 358 - i % 2 * 30, 3, 0xff819767);
            lotus(c, x, 361 - i % 2 * 30, .5f, 0xffc9aeb5);
        }
    }

    private void ridvan(Canvas c) {
        ground(c, 0xff423b4a, 0xff554451); seasonBanks(c, 0xff423b4a);
        for (int side = 0; side < 2; side++) {
            float x = side * 1000;
            line(c, x + 46, 425, x + 46, 263, 7, 0xff8d856d);
            line(c, x + 230, 425, x + 230, 263, 7, 0xff8d856d);
            path.reset(); path.moveTo(x + 27, 270); path.quadTo(x + 140, 189, x + 250, 270);
            path.close(); color(0xffa59379); c.drawPath(path, paint);
            for (int i = 0; i < 6; i++) {
                rose(c, x + 43, 300 + i * 22, 9);
                rose(c, x + 233, 300 + i * 22, 9);
            }
        }
        pointedStar(c, 140, 262, 18, 9, 0xffe0cc9e);
        table(c, 1075, 393, 130, 0xffb8a58c);
        bowl(c, 1140, 374, 38, 0xffa8886b);
        for (int i = 0; i < 5; i++) rose(c, 1114 + i * 13, 365 - i % 2 * 12, 8);
    }

    private void nowruz(Canvas c) {
        ground(c, 0xff314a3c, 0xff485b40); seasonBanks(c, 0xff314a3c);
        table(c, 25, 405, 235, 0xffb2a883);
        oval(c, 139, 277, 45, 59, 0xffb8a573); oval(c, 139, 277, 36, 49, 0xff789b9d);
        for (int i = 0; i < 4; i++) {
            float x = 58 + i * 55;
            bowl(c, x, 385 - i % 2 * 25, 20, 0xffad9273);
            if (i == 0) for (int j = 0; j < 5; j++) line(c, x - 12 + j * 6, 383, x - 12 + j * 6, 352 - j % 2 * 9, 2, 0xff8da663);
            else fruit(c, x, 373 - i % 2 * 25, .45f, i % 2 == 0 ? 0xffb2795e : 0xffc8bb95);
        }
        table(c, 1027, 405, 225, 0xffb2a883);
        for (int i = 0; i < 3; i++) bowl(c, 1067 + i * 73, 384 - i % 2 * 20, 25, i == 0 ? 0xff96784e : 0xffb58269);
        floweringBranch(c, 1138, 355, .7f);
    }

    private void mehrgan(Canvas c) {
        ground(c, 0xff49392d, 0xff5b4631); seasonBanks(c, 0xff49392d);
        table(c, 25, 405, 230, 0xffb09b7d);
        for (int i = 0; i < 3; i++) {
            fruit(c, 73 + i * 70, 374 - i % 2 * 12, 1, 0xffa86555);
            wheat(c, 59 + i * 70, 351, .72f);
        }
        table(c, 1025, 405, 230, 0xffb09b7d);
        for (int i = 0; i < 16; i++) oval(c, 1065 + i % 4 * 14, 352 + i / 4 * 12, 9, 10, 0xff8c6c91);
        fruit(c, 1170, 379, 1.2f, 0xffca9e5e); goblet(c, 1221, 352, 1);
        for (int i = 0; i < 5; i++) rose(c, 1060 + i * 40, 254 + i % 2 * 14, 8);
    }

    private void independence(Canvas c) {
        ground(c, 0xff303a4b, 0xff414b5b); seasonBanks(c, 0xff303a4b);
        line(c, 44, 425, 44, 207, 4, 0xffc7bd9e);
        color(0xffd2c8b4); c.drawRect(47, 218, 246, 322, paint);
        for (int i = 0; i < 7; i++) {
            color(0xffaa6669); c.drawRect(47, 218 + i * 16, 246, 226 + i * 16, paint);
        }
        color(0xff4b668d); c.drawRect(47, 218, 125, 274, paint);
        for (int row = 0; row < 9; row++) for (int col = 0; col < (row % 2 == 0 ? 6 : 5); col++)
            star(c, 54 + col * 12 + row % 2 * 6, 223 + row * 5.6f, 2, 0xffe8dfca);
        firework(c, 1120, 242, 67, 0xffc79084);
        firework(c, 1205, 365, 43, 0xff9aafcd);
    }

    private void juneteenth(Canvas c) {
        ground(c, 0xff3f3445, 0xff514051); seasonBanks(c, 0xff3f3445);
        line(c, 43, 425, 43, 212, 4, 0xffc9b99c);
        color(0xff4c688e); c.drawRect(46, 226, 246, 340, paint);
        path.reset(); path.moveTo(46, 302); path.quadTo(146, 267, 246, 302);
        path.lineTo(246, 340); path.lineTo(46, 340); path.close(); color(0xffae626b); c.drawPath(path, paint);
        pointedStar(c, 146, 285, 37, 12, 0xffe4dac5);
        pointedStar(c, 146, 285, 30, 12, 0xff5a6486);
        star(c, 146, 285, 20, 0xffe9dfca);
        table(c, 1028, 405, 222, 0xff9a6b75);
        for (int i = 0; i < 3; i++) {
            color(0xffbf8e94); c.drawRoundRect(1060 + i * 65, 346, 1082 + i * 65, 400, 3, 3, paint);
            line(c, 1064 + i * 65, 351, 1083 + i * 65, 329, 2, 0xffd7c5a4);
        }
        firework(c, 1137, 237, 62, 0xffc8a7ad);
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
