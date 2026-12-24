package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

final class ComicScene extends View {
    private static final int INK = 0xff203147, PAPER = 0xfffff9e8;
    private static final int[] SKY = {0xffffce8e, 0xffaee7ef, 0xffd8cbff, 0xfffcb6ab, 0xffbce6cf};
    private static final int[] HILLS = {0xffea966e, 0xff71b6c8, 0xffa296d2, 0xffe6898a, 0xff72b69e};
    private final Paint pen = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path triangle = new Path();
    private int strip, panel;
    private boolean bubble;

    ComicScene(Context context) {
        super(context);
        pen.setStrokeCap(Paint.Cap.ROUND);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    void show(int number, int position, boolean dialogue) {
        strip = number;
        panel = position;
        bubble = dialogue;
        invalidate();
    }

    private void box(Canvas c, float x, float y, float w, float h, float radius, int color) {
        pen.setColor(color);
        c.drawRoundRect(x, y, x + w, y + h, radius, radius, pen);
    }

    private void dot(Canvas c, float x, float y, float r, int color) {
        pen.setColor(color);
        c.drawCircle(x, y, r, pen);
    }

    private void line(Canvas c, float x, float y, float endX, float endY, float width, int color) {
        pen.setColor(color);
        pen.setStrokeWidth(width);
        c.drawLine(x, y, endX, endY, pen);
    }

    @Override protected void onDraw(Canvas c) {
        int palette = strip % SKY.length;
        c.drawColor(SKY[palette]);
        float scale = Math.min(getWidth() / 300f, getHeight() / 200f);
        c.translate(getWidth() / 2f, getHeight() - 100 * scale);
        c.scale(scale, scale);
        c.translate(-150, -100);
        dot(c, 154 + panel * 10, 54 - panel * 6, 28, 0xffffefaa);
        dot(c, 154 + panel * 10, 54 - panel * 6, 20, 0xffffce50);
        for (int i = 0; i < 2; i++) {
            int x = (i == 0 ? 20 : 214) + strip % 4 * 6 - panel * 6;
            box(c, x, 35, 62, 10, 5, PAPER);
            dot(c, x + 22, 32, 10, PAPER);
            dot(c, x + 38, 35, 8, PAPER);
        }
        pen.setColor(HILLS[palette]);
        c.drawOval(-170, 101, 220, 270, pen);
        c.drawOval(125, 82, 510, 270, pen);
        box(c, -900, 141, 2100, 64, 0, 0xffffd5a4);
        line(c, -900, 141, 1200, 141, 3, INK);
        box(c, 22, 170, 255, 12, 6, 0xffdf956d);
        plant(c);
        robot(c);
        if (bubble && scale > 0) {
            c.translate(0, 200 - getHeight() / scale);
            float x = panel == 1 ? 213 : 84;
            triangle.rewind();
            triangle.moveTo(x - 15, -1);
            triangle.lineTo(x + 13, -1);
            triangle.lineTo(x - 9, 21);
            triangle.close();
            pen.setColor(PAPER);
            c.drawPath(triangle, pen);
        }
    }

    private void plant(Canvas c) {
        c.save();
        c.rotate(panel == 2 ? 7 : -4, 83, 120);
        line(c, 84, 82, 83, 56, 6, INK);
        leaf(c, 81, 64, -52);
        leaf(c, 85, 63, 45);
        box(c, 45, 66, 76, 83, 35, INK);
        box(c, 49, 70, 68, 77, 32, 0xff85db8a);
        box(c, 58, 86, 5, 24, 3, 0xffc3f2a1);
        dot(c, 80, 97, 4, INK);
        dot(c, 105, 97, 4, INK);
        dot(c, 73, 107, 5, 0xffffaa89);
        if (panel == 1) line(c, 88, 108, 97, 108, 3, INK);
        else if (panel == 2 && strip % 3 == 0) dot(c, 93, 108, 5, INK);
        else {
            line(c, 87, 106, 92, 111, 3, INK);
            line(c, 92, 111, 99, 106, 3, INK);
        }
        c.restore();
        box(c, 45, 127, 75, 49, 12, INK);
        box(c, 49, 130, 67, 42, 9, 0xffff8761);
        box(c, 37, 121, 91, 18, 6, INK);
        box(c, 41, 125, 83, 10, 3, 0xffffb376);
        for (int x = 64; x < 110; x += 18) dot(c, x, 155, 4, PAPER);
    }

    private void leaf(Canvas c, float x, float y, float tilt) {
        c.save();
        c.rotate(tilt, x, y);
        pen.setColor(INK);
        c.drawOval(x - 12, y - 35, x + 12, y + 3, pen);
        pen.setColor(0xff40b780);
        c.drawOval(x - 8, y - 31, x + 8, y - 1, pen);
        c.restore();
    }

    private void robot(Canvas c) {
        int x = panel == 1 ? 209 : 219;
        int angle = panel == 2 ? (strip % 2 == 0 ? -12 : 10) : 2;
        for (int side : new int[]{-1, 1}) {
            int leg = x + side * 20;
            box(c, leg - 12, 155, 24, 22, 7, INK);
            box(c, leg - 8, 166, 16, 7, 3, 0xff7dd7dd);
            int end = panel == 1 && side < 0 ? 108 : 152;
            line(c, x + side * 25, 134, x + side * 51, end, 7, INK);
            dot(c, x + side * 51, end, 9, INK);
            dot(c, x + side * 51, end, 5, 0xfffbb94c);
        }
        box(c, x - 33, 112, 66, 51, 14, INK);
        box(c, x - 29, 117, 58, 42, 10, PAPER);
        box(c, x - 17, 135, 34, 13, 5, INK);
        for (int i = 0; i <= strip % 3; i++) box(c, x - 13 + 9 * i, 138, 7, 7, 2, 0xff75d2ab);
        c.save();
        c.rotate(angle, x, 110);
        line(c, x, 68, x - 9, 48, 5, INK);
        dot(c, x - 9, 48, 9, INK);
        dot(c, x - 9, 48, 5, 0xffff795c);
        box(c, x - 57, 82, 114, 26, 8, INK);
        box(c, x - 53, 86, 106, 18, 5, 0xfffbb94c);
        box(c, x - 48, 62, 96, 65, 17, INK);
        box(c, x - 44, 66, 88, 57, 13, PAPER);
        box(c, x - 38, 75, 71, 39, 10, INK);
        for (int eye = x - 19; eye <= x + 7; eye += 26) {
            if (panel == 2 && strip % 2 == 0) line(c, eye - 5, 95, eye + 5, 95, 4, 0xff95f2e5);
            else box(c, eye - 4, 86, 8, 15, 4, 0xff95f2e5);
        }
        if (panel == 1) dot(c, x - 6, 105, 4, 0xff95f2e5);
        c.restore();
    }
}
