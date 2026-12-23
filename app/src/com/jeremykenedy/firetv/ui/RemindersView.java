package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.json.JSONException;

final class RemindersView extends MinuteWidget {
    RemindersView(Context context) { super(context); }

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
