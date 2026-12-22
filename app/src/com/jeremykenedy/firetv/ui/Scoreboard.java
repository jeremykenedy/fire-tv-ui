package com.jeremykenedy.firetv.ui;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class Scoreboard {
    enum League {
        pl("Premier League"), ucl("Champions League"), bl1("Bundesliga"),
        bl2("2. Bundesliga"), bl3("3. Liga"), ffb1("Women's Bundesliga");

        final String label;
        League(String label) { this.label = label; }

        static League from(String key) {
            for (League league : values()) if (league.name().equals(key)) return league;
            return null;
        }
    }

    static final class Match {
        final Instant kickoff;
        final String home, away, score;

        Match(JSONObject match) throws JSONException {
            kickoff = Instant.parse(match.getString("matchDateTimeUTC"));
            home = team(match.getJSONObject("team1"));
            away = team(match.getJSONObject("team2"));
            score = result(match);
        }

        private static String team(JSONObject team) throws JSONException {
            String name = team.optString("shortName", "").trim();
            if (name.isEmpty() || name.equals("null")) name = team.getString("teamName").trim();
            if (name.isEmpty()) throw new JSONException("Missing team");
            return name;
        }

        private static String result(JSONObject match) throws JSONException {
            if (!match.optBoolean("matchIsFinished")) return null;
            JSONArray results = match.optJSONArray("matchResults");
            if (results == null) return null;
            for (int i = 0; i < results.length(); i++) {
                JSONObject row = results.getJSONObject(i);
                if (row.optInt("resultTypeID") != 2) continue;
                int a = row.optInt("pointsTeam1", -1), b = row.optInt("pointsTeam2", -1);
                if (a >= 0 && b >= 0) return a + " - " + b;
            }
            return null;
        }

        String status(Instant now) {
            return score != null ? "Final" : kickoff.isAfter(now) ? "Scheduled" : "Result pending";
        }

        String line(Instant now) {
            return DateTimeFormatter.ofPattern("MMM d HH:mm").format(kickoff.atZone(ZoneId.systemDefault()))
                    + "    " + home + "  " + (score == null ? "vs" : score) + "  " + away + "    " + status(now);
        }
    }

    final List<Match> matches = new ArrayList<>();
    final int season, round, group;

    Scoreboard(League league, String json) throws JSONException {
        JSONArray data = new JSONArray(json);
        JSONObject first = data.getJSONObject(0);
        season = first.getInt("leagueSeason");
        round = first.getJSONObject("group").getInt("groupOrderID");
        group = first.getJSONObject("group").getInt("groupID");
        for (int i = 0; i < data.length(); i++) {
            JSONObject row = data.getJSONObject(i);
            if (!league.name().equalsIgnoreCase(row.getString("leagueShortcut"))
                    || row.getJSONObject("group").getInt("groupID") != group) {
                throw new JSONException("Unexpected league or round");
            }
            matches.add(new Match(row));
        }
        matches.sort(new Comparator<Match>() {
            @Override public int compare(Match a, Match b) {
                if (a.score == null && b.score == null) return a.kickoff.compareTo(b.kickoff);
                if (a.score == null) return 1;
                if (b.score == null) return -1;
                return b.kickoff.compareTo(a.kickoff);
            }
        });
    }
}
