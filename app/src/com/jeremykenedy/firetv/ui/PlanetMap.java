package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;
import java.time.LocalDate;

final class PlanetMap extends View {
    private static final int[] COLORS = {0xffc4b5ac, 0xffffc07e, 0xff55c5ff, 0xffff866b,
            0xffffbf94, 0xffe7c47c, 0xff74e7dc, 0xff799dff};
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Orbit.Path[] orbits = new Orbit.Path[4];
    private final Path track = new Path();
    private int selected;
    private LocalDate date;

    PlanetMap(Context context) {
        super(context);
    }

    void show(LocalDate day, int planet) {
        if (!day.equals(date) || selected / 4 != planet / 4) {
            date = day;
            for (int i = 0; i < 4; i++) orbits[i] = new Orbit.Path(Orbit.PLANETS[planet / 4 * 4 + i], day);
        }
        selected = planet;
        setContentDescription(Orbit.PLANETS[planet].name + " orbit highlighted");
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        if (date == null) return;
        float size = Math.min(getWidth(), getHeight());
        float scale = size / (selected < 4 ? 3.65f : 67f);
        canvas.translate(getWidth() / 2f, getHeight() / 2f);
        float unit = size / 400;
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new RadialGradient(0, 0, 58 * unit, 0x70ffa538, 0x00ffa538, Shader.TileMode.CLAMP));
        canvas.drawCircle(0, 0, 58 * unit, paint);
        paint.setShader(null);
        paint.setColor(0xffffd779);
        canvas.drawCircle(0, 0, 10 * unit, paint);
        for (int i = 0; i < 4; i++) {
            boolean active = selected % 4 == i;
            track.reset();
            for (int j = 0; j < 120; j++) {
                Orbit.Point point = orbits[i].at(j * Math.PI / 60);
                float x = (float) point.x * scale, y = (float) -point.y * scale;
                if (j == 0) track.moveTo(x, y);
                else track.lineTo(x, y);
            }
            track.close();
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth((active ? 1.8f : 1.1f) * unit);
            paint.setColor(active ? 0xff8ceadc : 0xff536883);
            canvas.drawPath(track, paint);
        }
        for (int i = 0; i < 4; i++) {
            int index = selected / 4 * 4 + i;
            Orbit.Point point = orbits[i].position();
            float x = (float) point.x * scale, y = (float) -point.y * scale;
            paint.setColor(COLORS[index]);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(x, y, (index == selected ? 7 : 4) * unit, paint);
            if (index == selected) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(1.6f * unit);
                paint.setColor(0xffffffff);
                canvas.drawCircle(x, y, 12 * unit, paint);
            }
        }
    }
}
