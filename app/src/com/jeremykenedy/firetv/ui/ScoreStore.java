package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;
import org.json.JSONObject;

final class ScoreStore {
    private static final String BASE = "https://api.openligadb.de/";
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final long HOUR = 3600000L;
    private final SharedPreferences prefs;
    private final String id;
    private int generation;

    interface Listener {
        void display(Scoreboard.League league, Scoreboard scores, String status);
    }

    ScoreStore(Context context, String id) {
        prefs = context.getSharedPreferences("sports_scores", Context.MODE_PRIVATE);
        this.id = "choice/" + id;
    }

    Scoreboard.League league() {
        return Scoreboard.League.from(prefs.getString(id, null));
    }

    void select(Scoreboard.League league) {
        prefs.edit().putString(id, league.name()).apply();
    }

    boolean saved(Scoreboard.League league) {
        return prefs.contains(league.name() + "/errors");
    }

    void cancel() { generation++; }

    void load(final Listener listener) {
        final int request = ++generation;
        final Scoreboard.League league = league();
        if (league == null) {
            listener.display(null, null, "Choose a league");
            return;
        }
        WORKER.execute(new Runnable() {
            @Override public void run() {
                final Scoreboard scores = read(league);
                final String status = status(league, scores);
                MAIN.post(new Runnable() {
                    @Override public void run() {
                        if (request == generation && league == league()) listener.display(league, scores, status);
                    }
                });
            }
        });
    }

    private String status(Scoreboard.League league, Scoreboard scores) {
        String key = league.name();
        long checked = prefs.getLong(key + "/checked", 0);
        if (scores == null) return "Scores unavailable. Automatic retry scheduled.";
        String time = DateTimeFormatter.ofPattern("MMM d HH:mm z").format(
                Instant.ofEpochMilli(checked).atZone(ZoneId.systemDefault()));
        return (saved(league) ? "Saved " : "Checked ") + time;
    }

    private Scoreboard read(Scoreboard.League league) {
        String key = league.name();
        long now = System.currentTimeMillis();
        long remaining = prefs.getLong(key + "/next", 0) - now;
        Scoreboard old = null;
        String raw = prefs.getString(key + "/data", null);
        if (raw != null) {
            try {
                old = new Scoreboard(league, raw);
            } catch (Exception invalid) {
                prefs.edit().remove(key + "/data").apply();
            }
        }
        if (remaining > 0 && remaining <= 25 * HOUR) return old;
        try {
            String version = "";
            if (old != null && new JSONObject(WidgetData.get(BASE + "getcurrentgroup/" + key))
                    .getInt("groupID") == old.group) {
                version = WidgetData.get(BASE + "getlastchangedate/" + key + "/" + old.season + "/" + old.round).trim();
            }
            Scoreboard result = old;
            if (version.isEmpty() || !version.equals(prefs.getString(key + "/version", ""))) {
                raw = WidgetData.get(BASE + "getmatchdata/" + key);
                result = new Scoreboard(league, raw);
                if (old == null || old.group != result.group) version = "";
            }
            long jitter = ThreadLocalRandom.current().nextInt(600000);
            prefs.edit().putString(key + "/data", raw).putString(key + "/version", version)
                    .putLong(key + "/checked", now).putLong(key + "/next", now + 8 * HOUR + jitter)
                    .remove(key + "/errors").apply();
            return result;
        } catch (Exception unavailable) {
            int failures = Math.min(6, prefs.getInt(key + "/errors", 0) + 1);
            long retry = Math.min(24 * HOUR, HOUR << (failures - 1));
            prefs.edit().putInt(key + "/errors", failures).putLong(key + "/next", now + retry).apply();
            return old;
        }
    }
}
