package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;

public final class ReservedCard {
    private ReservedCard() {}

    public static View create(Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        TextView tile = new TextView(context);
        // Match the horizontal insets of a published card so adjacent columns stay put.
        int inset = Math.round(6 * density);
        tile.setWidth(Math.round(FeaturedCardSize.width(400) * density) + 2 * inset);
        tile.setHeight(Math.round(FeaturedCardSize.height(210) * density));
        tile.setGravity(Gravity.CENTER);
        tile.setText("Reserved space");
        tile.setTextSize(18);
        tile.setTextColor(0xffd1dae5);
        GradientDrawable background = new GradientDrawable();
        background.setColor(0xe6121f30);
        background.setCornerRadius(12 * density);
        background.setStroke(Math.round(density), 0x668ca4c2);
        tile.setBackground(new InsetDrawable(background, inset, 0, inset, 0));
        return tile;
    }
}
