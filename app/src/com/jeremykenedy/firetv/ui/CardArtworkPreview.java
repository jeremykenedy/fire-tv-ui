package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

public final class CardArtworkPreview {
    // Let Home own the image lifetime. Only the selected menu holds a copy of its drawable.
    private static final WeakHashMap<Uri, WeakReference<Drawable>> images = new WeakHashMap<>();
    private final Drawable art;

    private CardArtworkPreview(Drawable art) {
        this.art = art;
    }

    public static void loaded(Object data, Drawable image) {
        if (!(data instanceof Uri)) return;
        images.remove(data);
        if (image != null) images.put((Uri) data, new WeakReference<>(image));
    }

    static CardArtworkPreview find(Uri uri) {
        WeakReference<Drawable> reference = images.get(uri);
        Drawable image = reference == null ? null : reference.get();
        Drawable.ConstantState state = image == null ? null : image.getConstantState();
        return state == null ? null : new CardArtworkPreview(state.newDrawable().mutate());
    }

    void show(final AlertDialog menu, String title, final Runnable open) {
        final Activity home = HomePresentation.current();
        if (home == null || home.isFinishing() || home.isDestroyed()) {
            FeaturedCardClock.resume();
            return;
        }
        final Dialog dialog = new Dialog(home, android.R.style.Theme_Material_NoActionBar_Fullscreen);
        FrameLayout screen = new FrameLayout(home);
        screen.setBackgroundColor(0xff000000);
        ImageView image = new ImageView(home);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setImageDrawable(art);
        image.setContentDescription(title);
        screen.addView(image, -1, -1);
        final TextView caption = new TextView(home);
        int inset = Math.round(16 * home.getResources().getDisplayMetrics().density);
        caption.setPadding(inset * 2, inset, inset * 2, inset);
        caption.setGravity(Gravity.CENTER);
        caption.setTextSize(18);
        caption.setTextColor(0xffffffff);
        caption.setBackgroundColor(0xe010141a);
        caption.setText(title + "\n" + (open == null ? "" : "Select to open     ") + "Back for options");
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        params.bottomMargin = inset * 2;
        screen.addView(caption, params);
        dialog.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override public void onCancel(DialogInterface ignored) {
                if (home.isFinishing() || home.isDestroyed()) FeaturedCardClock.resume();
                else menu.show();
            }
        });
        screen.setFocusable(true);
        if (open != null) screen.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                dialog.dismiss();
                FeaturedCardClock.resume();
                open.run();
            }
        });
        dialog.setContentView(screen);
        dialog.show();
        screen.requestFocus();
        caption.postDelayed(new Runnable() {
            @Override public void run() { caption.setVisibility(View.GONE); }
        }, 4000);
    }
}
