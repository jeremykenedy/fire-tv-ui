package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.json.JSONException;

final class RemindersView extends MinuteWidget {
    private final boolean counts;

    RemindersView(Context context, boolean counts) {
        super(context);
        this.counts = counts;
    }

    @Override boolean update(Instant instant) {
        status.setText("Reminders");
        try {
            ZonedDateTime now = instant.atZone(ZoneId.systemDefault());
            HouseholdReminder next = null;
            int due = 0;
            for (HouseholdReminder task : new Reminders(getContext()).tasks) {
                if (!task.due(now).isAfter(now)) due++;
                if (next == null || task.due(now).isBefore(next.due(now))) next = task;
            }
            if (next == null) {
                title.setText("Add reminder");
                detail.setText("Select to set up");
                return false;
            }
            if (counts) {
                title.setText(due + " due");
                detail.setText("Select to open");
                return true;
            }
            status.setText(due > 0 ? due + " due" : "Up next");
            title.setText(next.name);
            detail.setText(Reminders.DATE.format(next.due(now)));
            return true;
        } catch (JSONException | RuntimeException failure) {
            title.setText("Unavailable");
            detail.setText("Select to retry");
            return false;
        }
    }
}
