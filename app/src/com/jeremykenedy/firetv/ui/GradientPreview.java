package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

public final class GradientPreview {
    private GradientPreview() {}

    public static void show(String name, final int[] colors, final Runnable apply) {
        Activity home = HomePresentation.current();
        if (home == null || home.isFinishing() || home.isDestroyed() || colors.length < 2) return;
        final Dialog dialog = new Dialog(home, android.R.style.Theme_Material_NoActionBar_Fullscreen);
        FrameLayout screen = new FrameLayout(home) {
            private final Paint paint = new Paint();

            @Override protected void onSizeChanged(int w, int h, int oldWidth, int oldHeight) {
                if (h < 2) return;
                Bitmap strip = Bitmap.createBitmap(GradientPixels.strip(colors, h), GradientPixels.WIDTH,
                        h, Bitmap.Config.ARGB_8888);
                paint.setShader(new BitmapShader(strip, Shader.TileMode.REPEAT, Shader.TileMode.CLAMP));
            }

            @Override protected void onDraw(Canvas canvas) {
                canvas.drawPaint(paint);
            }
        };
        screen.setWillNotDraw(false);
        TextView instructions = new TextView(home);
        instructions.setText(name + "\nSelect to apply     Back to cancel");
        instructions.setTextColor(0xffffffff);
        instructions.setTextSize(18);
        instructions.setGravity(Gravity.CENTER);
        instructions.setBackgroundColor(0xe010141a);
        int inset = Math.round(16 * home.getResources().getDisplayMetrics().density);
        instructions.setPadding(inset * 2, inset, inset * 2, inset);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        params.bottomMargin = inset * 2;
        screen.addView(instructions, params);
        screen.setFocusable(true);
        screen.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                dialog.dismiss();
                apply.run();
            }
        });
        dialog.setContentView(screen);
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(0xff000000));
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
        dialog.show();
        screen.requestFocus();
    }
}
