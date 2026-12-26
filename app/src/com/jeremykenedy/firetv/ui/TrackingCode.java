package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;
import io.nayuki.qrcodegen.QrCode;

final class TrackingCode extends View {
    private static final int MARGIN = 4;
    private final QrCode code;
    private final Paint ink = new Paint();

    TrackingCode(Context context, Delivery delivery) {
        this(context, delivery.url(), delivery.label() + " tracking link");
    }

    TrackingCode(Context context, String url, String description) {
        super(context);
        code = QrCode.encodeText(url, QrCode.Ecc.MEDIUM);
        setContentDescription(description);
        setMinimumHeight(Math.round(264 * getResources().getDisplayMetrics().density));
    }

    @Override protected void onDraw(Canvas canvas) {
        drawCode(canvas, code, getWidth(), getHeight(), ink);
    }

    static void drawCode(Canvas canvas, QrCode code, int width, int height, Paint ink) {
        canvas.drawColor(Color.WHITE);
        int unit = Math.min(width, height) / (code.size + 2 * MARGIN);
        int left = (width - code.size * unit) / 2;
        int top = (height - code.size * unit) / 2;
        ink.setColor(Color.BLACK);
        for (int row = 0; row < code.size; row++) {
            for (int col = 0; col < code.size; col++) {
                if (!code.getModule(col, row)) continue;
                int x = left + col * unit;
                int y = top + row * unit;
                canvas.drawRect(x, y, x + unit, y + unit, ink);
            }
        }
    }
}
