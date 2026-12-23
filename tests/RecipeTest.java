package com.jeremykenedy.firetv.ui;

import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class RecipeTest {
    public static void main(String[] args) throws Exception {
        List<Recipe> recipes = Recipe.read(new FileInputStream("docs/recipes.md"));
        LocalDate day = LocalDate.of(2028, 2, 27);
        Set<String> codes = new HashSet<>();
        for (int i = 0; i < recipes.size(); i++) {
            Recipe recipe = Recipe.forDate(recipes, day.plusDays(i));
            if (!codes.add(recipe.code) || !Files.isRegularFile(Paths.get("app", recipe.code)))
                throw new AssertionError("Missing or repeated recipe code " + recipe.name);
            if (!recipe.time.matches("[0-9]+ minutes") || recipe.ingredients.isEmpty() || recipe.steps.isEmpty())
                throw new AssertionError("Incomplete recipe " + recipe.name);
        }
        if (codes.size() < 16 || Recipe.forDate(recipes, day) != Recipe.forDate(recipes, day.plusDays(recipes.size())))
            throw new AssertionError("Daily collection did not wrap correctly");
        System.out.println("Daily recipes, phone links and leap day rotation passed.");
    }
}
