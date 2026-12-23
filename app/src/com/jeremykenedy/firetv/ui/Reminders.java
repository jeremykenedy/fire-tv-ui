package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.SharedPreferences;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class Reminders {
    static final int LIMIT = 32;
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEE MMM d, HH:mm");
    final List<HouseholdReminder> tasks = new ArrayList<>();
    private final SharedPreferences prefs;

    Reminders(Context context) throws JSONException {
        prefs = context.getSharedPreferences("household_reminders", Context.MODE_PRIVATE);
        JSONArray entries = new JSONArray(prefs.getString("tasks", "[]"));
        for (int i = 0; i < entries.length(); i++) {
            JSONObject task = entries.getJSONObject(i);
            tasks.add(new HouseholdReminder(task.getString("name"), LocalDate.parse(task.getString("first")),
                    task.getInt("days"), task.getInt("minute"),
                    task.has("completed") ? LocalDate.parse(task.getString("completed")) : null));
        }
    }

    void save() throws JSONException {
        JSONArray entries = new JSONArray();
        for (HouseholdReminder task : tasks) {
            JSONObject entry = new JSONObject().put("name", task.name).put("first", task.first.toString())
                    .put("days", task.days).put("minute", task.minute);
            if (task.completed != null) entry.put("completed", task.completed.toString());
            entries.put(entry);
        }
        String previous = prefs.getString("tasks", "[]");
        if (!prefs.edit().putString("tasks", entries.toString()).commit()) {
            prefs.edit().putString("tasks", previous).commit();
            throw new IllegalStateException("Could not save reminders.");
        }
    }
}
