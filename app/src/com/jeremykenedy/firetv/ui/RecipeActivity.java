package com.jeremykenedy.firetv.ui;

import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class RecipeActivity extends CardActivity {
    private List<Recipe> recipes;
    private TextView name, details, ingredients, steps;
    private ImageView code;
    private LocalDate day;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Recipe of the Day");
        try {
            recipes = Recipe.read(getAssets().open("recipes.md"));
        } catch (IOException failure) {
            card.addView(text("Recipes unavailable. Press Back to return to Home.", 18, MUTED));
            return;
        }
        LinearLayout body = scrollBody();
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        body.addView(row);
        LinearLayout recipe = new LinearLayout(this);
        recipe.setOrientation(LinearLayout.VERTICAL);
        recipe.setPadding(0, 0, dp(24), dp(12));
        row.addView(recipe, new LinearLayout.LayoutParams(0, -2, 1));
        name = text("", 24, INK);
        details = text("", 16, MUTED);
        ingredients = text("", 17, INK);
        steps = text("", 17, INK);
        ingredients.setPadding(0, dp(12), 0, dp(12));
        recipe.addView(name);
        recipe.addView(details);
        recipe.addView(ingredients);
        recipe.addView(steps);
        LinearLayout phone = new LinearLayout(this);
        phone.setOrientation(LinearLayout.VERTICAL);
        row.addView(phone, new LinearLayout.LayoutParams(dp(186), -2));
        code = new ImageView(this);
        phone.addView(code, new LinearLayout.LayoutParams(dp(186), dp(186)));
        TextView caption = text("Scan to open this recipe on GitHub", 15, MUTED);
        caption.setGravity(Gravity.CENTER);
        caption.setPadding(0, dp(6), 0, dp(10));
        phone.addView(caption);
        TextView next = button("Next recipe", new View.OnClickListener() {
            @Override public void onClick(View v) { show(day.plusDays(1)); }
        });
        addButton(body, next);
        addButton(body, button("Previous recipe", new View.OnClickListener() {
            @Override public void onClick(View v) { show(day.minusDays(1)); }
        }));
        addButton(body, button("Today", new View.OnClickListener() {
            @Override public void onClick(View v) { show(LocalDate.now()); }
        }));
        show(LocalDate.now());
        next.requestFocus();
    }

    private void show(LocalDate date) {
        day = date;
        Recipe recipe = Recipe.forDate(recipes, day);
        name.setText(recipe.name);
        details.setText(day.format(DateTimeFormatter.ofPattern("MMM d, uuuu")) + "    " + recipe.time + "    Serves 2");
        ingredients.setText(recipe.ingredients);
        steps.setText(recipe.steps);
        try (InputStream stream = getAssets().open(recipe.code)) {
            code.setImageBitmap(BitmapFactory.decodeStream(stream));
            code.setContentDescription("Phone link for " + recipe.name);
        } catch (IOException failure) {
            code.setImageDrawable(null);
            code.setContentDescription("Phone link unavailable");
        }
    }
}
