package com.jeremykenedy.firetv.ui;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class Transit {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("EEE HH:mm z");

    static final class Stop {
        final String id, label;

        Stop(String id, String label) {
            this.id = id;
            this.label = label;
        }
    }

    private static String field(JSONObject row, String key) {
        return row == null || row.isNull(key) ? "" : row.optString(key).trim();
    }

    static List<Stop> stops(String data) throws JSONException {
        JSONArray rows = new JSONArray(data);
        List<Stop> stops = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < rows.length() && stops.size() < 10; i++) {
            JSONObject row = rows.optJSONObject(i);
            if (!"STOP".equals(field(row, "type"))) continue;
            String id = field(row, "id");
            String name = field(row, "name");
            if (id.isEmpty() || name.isEmpty() || !ids.add(id)) continue;
            JSONArray areas = row.optJSONArray("areas");
            for (int j = 0; areas != null && j < areas.length(); j++) {
                JSONObject area = areas.optJSONObject(j);
                if (area != null && area.optBoolean("default") && !field(area, "name").isEmpty()) {
                    if (!name.equals(field(area, "name"))) name += ", " + field(area, "name");
                    break;
                }
            }
            String country = field(row, "country");
            stops.add(new Stop(id, country.isEmpty() ? name : name + " (" + country + ")"));
        }
        return stops;
    }

    static List<String> departures(String data) throws JSONException {
        JSONArray rows = new JSONObject(data).getJSONArray("stopTimes");
        List<String> results = new ArrayList<>();
        for (int i = 0; i < rows.length() && results.size() < 8; i++) {
            JSONObject event = rows.optJSONObject(i);
            if (event == null) continue;
            JSONObject place = event.optJSONObject("place");
            if (place == null) continue;
            boolean cancelled = place.optBoolean("cancelled") || event.optBoolean("cancelled");
            if (!cancelled && ("NOT_ALLOWED".equals(field(place, "pickupType"))
                    || "NOT_ALLOWED".equals(field(event, "pickupDropoffType")))) continue;
            String reason = field(place, "departureTimestampReason");
            boolean live = event.optBoolean("realTime") && !field(place, "departure").isEmpty()
                    && ("PREDICTED".equals(reason) || "PROPAGATED".equals(reason) || "OBSERVED".equals(reason));
            String time = field(place, live ? "departure" : "scheduledDeparture");
            String route = field(event, "displayName");
            if (route.isEmpty()) route = field(event, "routeShortName");
            if (route.isEmpty()) route = field(event, "mode");
            String destination = field(event, "headsign");
            if (destination.isEmpty()) destination = field(event.optJSONObject("tripTo"), "name");
            if (time.isEmpty() || destination.isEmpty()) continue;
            String zone = field(place, "tz");
            try {
                String local = TIME.format(Instant.parse(time).atZone(ZoneId.of(zone.isEmpty() ? "UTC" : zone)));
                String status = cancelled ? "Cancelled" : live ? "Live" : "Scheduled";
                results.add(local + "   " + status + "\n" + (route.isEmpty() ? "" : route + "   ") + destination);
            } catch (DateTimeException invalid) {
                // A bad timestamp should not hide the other departures.
            }
        }
        return results;
    }
}
