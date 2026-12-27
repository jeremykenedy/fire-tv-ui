package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

final class LoaderView extends View {
    private final LoaderOptions options;
    private final long start = SystemClock.uptimeMillis();
    private final Paint base = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint halo = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int accent;
    private LoaderImage custom;
    private LuminousLoaders luminous;
    private GlassLoaders glass;
    private CosmicLoaders cosmic;

    LoaderView(Context context, LoaderOptions options) {
        super(context);
        this.options = options;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        changed();
    }

    void custom(LoaderImage image) { custom = image; changed(); }

    void changed() {
        setAlpha(.4f + options.values[LoaderOptions.OPACITY] * .2f);
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        int index = options.design();
        if (index == LoaderOptions.OFF) return;
        float radius = Math.min(getWidth(), getHeight()) * .5f;
        int color = options.color();
        if (accent != color) {
            accent = color;
            halo.setShader(new RadialGradient(0, 0, 100,
                    new int[] {(color & 0xffffff) | 0x75000000, (color & 0xffffff) | 0x39000000, color & 0xffffff},
                    null, Shader.TileMode.CLAMP));
        }
        int period = index == LoaderOptions.CUSTOM && custom != null ? custom.period() : 2400;
        float phase = ((SystemClock.uptimeMillis() - start) * options.speed() / period) % 1f;
        if (options.values[LoaderOptions.DIRECTION] == 1 && phase > 0) phase = 1 - phase;
        canvas.save();
        canvas.translate(getWidth() / 2f, getHeight() / 2f);
        canvas.scale(radius / 100, radius / 100);
        int backdrop = options.values[LoaderOptions.BACKDROP];
        if (backdrop != 2) {
            base.setColor(backdrop == 0 ? 0xf50a1020 : 0x89232942);
            canvas.drawCircle(0, 0, 98, base);
            base.setColor(0x45c2e8ff);
            base.setStyle(Paint.Style.STROKE);
            base.setStrokeWidth(1.3f);
            canvas.drawCircle(0, 0, 97.5f, base);
            base.setStyle(Paint.Style.FILL);
        }
        int glow = options.values[LoaderOptions.GLOW];
        if (glow != 0) {
            halo.setAlpha(glow == 1 ? 120 : 255);
            canvas.drawCircle(0, 0, 100, halo);
        }
        if (index == LoaderOptions.CUSTOM && custom != null) {
            custom.draw(canvas, phase);
        } else if (index < 11 || index == LoaderOptions.CUSTOM) {
            if (luminous == null) luminous = new LuminousLoaders();
            luminous.draw(canvas, index == LoaderOptions.CUSTOM ? 0 : index, phase, color);
        } else if (index < 21) {
            if (glass == null) glass = new GlassLoaders();
            glass.draw(canvas, index - 11, phase, color);
        } else {
            if (cosmic == null) cosmic = new CosmicLoaders();
            cosmic.draw(canvas, index - 21, phase, color);
        }
        canvas.restore();
        if (options.speed() != 0 && isAttachedToWindow() && hasWindowFocus()) {
            postInvalidateDelayed(1000 / options.rate());
        }
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) invalidate();
    }
}
