package com.jeremykenedy.firetv.ui;

import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

public final class TransitTest {
    public static void main(String[] args) throws Exception {
        String stop = "{\"type\":\"STOP\",\"id\":\"s1\",\"name\":\"Central\",\"country\":\"DE\","
                + "\"areas\":[{\"default\":true,\"name\":\"Berlin\"}]}";
        List<Transit.Stop> stops = Transit.stops("[null,{}, " + stop + "," + stop + "]");
        if (stops.size() != 1 || !"Central, Berlin (DE)".equals(stops.get(0).label)) throw new AssertionError();

        JSONArray times = new JSONArray();
        times.put(event("PREDICTED"));
        times.put(event("INCONSISTENT_RT"));
        times.put(event("NO_RT_DATA").put("cancelled", true));
        times.put(event("PREDICTED").put("pickupDropoffType", "NOT_ALLOWED"));
        JSONObject bad = event("OBSERVED");
        bad.getJSONObject("place").put("departure", "bad");
        times.put(bad);
        times.put(event("NO_RT_DATA").put("realTime", false).put("headsign", JSONObject.NULL)
                .put("tripTo", new JSONObject().put("name", "East")));
        List<String> board = Transit.departures(new JSONObject().put("stopTimes", times).toString());
        if (board.size() != 4 || !board.get(0).contains("10:10") || !board.get(0).contains("Live")
                || !board.get(1).contains("10:00") || !board.get(1).contains("Scheduled")
                || !board.get(2).contains("Cancelled") || !board.get(3).endsWith("East"))
            throw new AssertionError(board);
        if (!Transit.departures("{\"stopTimes\":[]}").isEmpty()) throw new AssertionError();
    }

    private static JSONObject event(String reason) throws Exception {
        JSONObject place = new JSONObject().put("departureTimestampReason", reason)
                .put("tz", "Europe/Berlin").put("scheduledDeparture", "2026-06-01T08:00:00Z")
                .put("departure", "2026-06-01T08:10:00Z");
        return new JSONObject().put("place", place).put("realTime", true)
                .put("headsign", "West").put("displayName", "S3");
    }
}
