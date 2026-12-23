package com.jeremykenedy.firetv.ui;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.text.TextUtils;

public final class FolderTile {
    private FolderTile() {}

    public static void draw(Canvas canvas, String name, Bitmap[] artwork) {
        float width = canvas.getWidth();
        float height = canvas.getHeight();
        TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        paint.setShader(new LinearGradient(0, 0, 0, height, 0x80495770, 0xf0101421, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, width, height, paint);
        paint.setShader(null);
        paint.setColor(0xffffffff);
        paint.setTypeface(Typeface.DEFAULT_BOLD);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(height * .21f);
        String label = name.replace('\n', ' ').replace('\r', ' ').trim();
        if (label.isEmpty()) label = "Folder";
        float limit = width * .85f;
        if (paint.measureText(label) > limit) paint.setTextSize(height * .18f);
        String title = TextUtils.ellipsize(label, paint, limit, TextUtils.TruncateAt.END).toString();
        canvas.drawText(title, width / 2, height * .89f, paint);

        int count = 0;
        for (Bitmap image : artwork) {
            if (image == null || image.isRecycled()) continue;
            if (image.getConfig() == Bitmap.Config.HARDWARE) {
                image = image.copy(Bitmap.Config.ARGB_8888, false);
                if (image == null) continue;
            }
            artwork[count++] = image;
        }
        if (count == 0) return;
        int columns = count == 4 ? 2 : Math.min(3, count);
        int rows = (count + columns - 1) / columns;
        float gap = height * .048f;
        float cellWidth = (limit - (columns - 1) * gap) / columns;
        float cellHeight = (height * .56f - (rows - 1) * gap) / rows;
        cellWidth = Math.min(cellWidth, cellHeight * 16 / 9);
        RectF box = new RectF();
        Path clip = new Path();
        for (int i = 0; i < count; i++) {
            Bitmap image = artwork[i];
            int row = i / columns;
            int inRow = Math.min(columns, count - row * columns);
            float x = width / 2 + (i % columns - (inRow - 1) / 2f) * (cellWidth + gap);
            float y = height * .09f + row * (cellHeight + gap) + cellHeight / 2;
            float scale = Math.min(cellWidth / image.getWidth(), cellHeight / image.getHeight());
            float halfWidth = image.getWidth() * scale / 2;
            float halfHeight = image.getHeight() * scale / 2;
            box.set(x - halfWidth, y - halfHeight, x + halfWidth, y + halfHeight);
            float radius = halfHeight * .23f;
            clip.rewind();
            clip.addRoundRect(box, radius, radius, Path.Direction.CW);
            canvas.save();
            canvas.clipPath(clip);
            canvas.drawBitmap(image, null, box, paint);
            canvas.restore();
        }
    }
}
