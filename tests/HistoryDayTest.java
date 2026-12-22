package com.jeremykenedy.firetv.ui;

import java.time.LocalDate;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class HistoryDayTest {
    public static void main(String[] args) throws Exception {
        LocalDate leap = LocalDate.of(2028, 3, 1).minusDays(1);
        if (!HistoryDay.url(leap).endsWith("/02/29") || !HistoryDay.source(leap).endsWith("February_29"))
            throw new AssertionError("Leap day feed and article must match");
        JSONArray rows = new JSONArray().put(JSONObject.NULL).put(new JSONObject().put("year", 1990))
                .put(new JSONObject().put("text", "Sample").put("year", -44).put("pages", new JSONArray()))
                .put(new JSONObject().put("text", "Another").put("year", 1995));
        HistoryDay day = new HistoryDay(rows);
        if (day.events.size() != 2 || !day.events.get(0).equals("44 BC\nSample")
                || day.saved.getJSONObject(0).has("pages")
                || !new HistoryDay(new JSONArray(day.saved.toString())).events.equals(day.events))
            throw new AssertionError("Cached events must preserve dates and text without article metadata");
        try {
            new HistoryDay(new JSONArray().put(new JSONObject().put("text", "Missing year")));
            throw new AssertionError("Unusable response accepted");
        } catch (JSONException expected) {
            // An empty day must offer recovery.
        }
    }
}
