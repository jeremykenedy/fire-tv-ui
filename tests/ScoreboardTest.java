package com.jeremykenedy.firetv.ui;

import java.time.Instant;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class ScoreboardTest {
    public static void main(String[] args) throws Exception {
        JSONObject row = new JSONObject().put("leagueShortcut", "pl").put("leagueSeason", 2026)
                .put("group", new JSONObject().put("groupID", 50).put("groupOrderID", 2))
                .put("matchDateTimeUTC", "2026-11-01T10:00:00Z")
                .put("team1", new JSONObject().put("teamName", "Home"))
                .put("team2", new JSONObject().put("shortName", "Away"))
                .put("matchIsFinished", true);
        JSONArray results = new JSONArray().put(new JSONObject().put("resultTypeID", 1)
                .put("pointsTeam1", 2).put("pointsTeam2", 0));
        row.put("matchResults", results);
        Instant now = Instant.parse("2026-11-02T00:00:00Z");
        if (!new Scoreboard.Match(row).status(now).equals("Result pending"))
            throw new AssertionError("A half-time score is not a final result");
        results.put(new JSONObject().put("resultTypeID", 2).put("pointsTeam1", 2).put("pointsTeam2", 2));
        JSONObject pending = new JSONObject(row.toString()).put("matchIsFinished", false)
                .put("matchDateTimeUTC", "2026-11-04T10:00:00Z");
        String json = new JSONArray().put(pending).put(row).toString();
        Scoreboard board = new Scoreboard(Scoreboard.League.pl, json);
        if (!board.matches.get(0).score.equals("2 - 2") || !board.matches.get(0).home.equals("Home")
                || board.matches.get(1).score != null || !board.matches.get(1).status(now).equals("Scheduled"))
            throw new AssertionError("Incorrect match order or premature final");
        try {
            new Scoreboard(Scoreboard.League.bl1, json);
            throw new AssertionError("Wrong league accepted");
        } catch (JSONException expected) {
            // A feed for a different competition cannot replace the selected one.
        }
    }
}
