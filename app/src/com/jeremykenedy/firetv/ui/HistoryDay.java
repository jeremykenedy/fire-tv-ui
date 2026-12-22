package com.jeremykenedy.firetv.ui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class HistoryDay {
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MMMM d", Locale.US);
    final List<String> events = new ArrayList<>();
    final JSONArray saved = new JSONArray();

    HistoryDay(JSONArray rows) throws JSONException {
        for (int i = 0; i < rows.length() && events.size() < 100; i++) {
            JSONObject row = rows.optJSONObject(i);
            if (row == null || !(row.opt("text") instanceof String)) continue;
            String text = row.getString("text");
            int year = row.optInt("year", 0);
            if (year == 0 || year < -9999 || year > 9999 || text.trim().isEmpty() || text.length() > 750) continue;
            events.add((year < 0 ? -year + " BC" : Integer.toString(year)) + "\n" + text);
            saved.put(new JSONObject().put("text", text).put("year", year));
        }
        if (events.isEmpty()) throw new JSONException("No events");
    }

    static String url(LocalDate date) {
        return "https://en.wikipedia.org/api/rest_v1/feed/onthisday/selected/"
                + date.format(DateTimeFormatter.ofPattern("MM/dd", Locale.US));
    }

    static String source(LocalDate date) {
        return "https://en.wikipedia.org/wiki/Wikipedia:On_this_day/" + DATE.format(date).replace(' ', '_');
    }
}
