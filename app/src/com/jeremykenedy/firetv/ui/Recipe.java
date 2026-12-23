package com.jeremykenedy.firetv.ui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class Recipe {
    final String name, time, ingredients, steps, code;

    private Recipe(String name, String time, String ingredients, String steps) {
        this.name = name;
        this.time = time;
        this.ingredients = ingredients;
        this.steps = steps;
        code = "recipe-codes/" + name.toLowerCase(Locale.ROOT).replace(' ', '-') + ".png";
    }

    static List<Recipe> read(InputStream stream) throws IOException {
        List<Recipe> recipes = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            List<String> fields = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("## ")) fields.add(line.substring(3));
                else if (!fields.isEmpty() && !line.trim().isEmpty()) fields.add(line);
                if (fields.size() == 4) {
                    recipes.add(new Recipe(fields.get(0), fields.get(1), fields.get(2), fields.get(3)));
                    fields.clear();
                }
            }
            if (recipes.isEmpty() || !fields.isEmpty()) throw new IOException("Incomplete recipe collection");
        }
        return recipes;
    }

    static Recipe forDate(List<Recipe> recipes, LocalDate date) {
        int size = recipes.size();
        return recipes.get((int) ((date.toEpochDay() % size + size) % size));
    }
}
