package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

final class RecipeView extends MinuteWidget {
    private List<Recipe> recipes;

    RecipeView(Context context) {
        super(context);
        status.setText("Daily recipe");
    }

    @Override boolean update(Instant now) {
        try {
            if (recipes == null) recipes = Recipe.read(getContext().getAssets().open("recipes.md"));
            Recipe recipe = Recipe.forDate(recipes, now.atZone(ZoneId.systemDefault()).toLocalDate());
            title.setText(recipe.name);
            detail.setText(recipe.time + "   Serves 2");
            return true;
        } catch (IOException failure) {
            title.setText("Unavailable");
            detail.setText("Select to retry");
            return false;
        }
    }
}
