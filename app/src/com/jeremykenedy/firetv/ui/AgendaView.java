package com.jeremykenedy.firetv.ui;

import android.content.Context;

final class AgendaView extends StatusWidget {
    private final Agenda agenda;
    private int request;

    AgendaView(Context context, String id) {
        super(context, 60000);
        agenda = new Agenda(context, id);
        status.setText("Calendar Agenda");
        title.setText("Checking...");
    }

    @Override void update() {
        final int current = ++request;
        Agenda.WORKER.execute(new Runnable() {
            @Override public void run() {
                final Agenda.Schedule schedule = agenda.read(false);
                post(new Runnable() {
                    @Override public void run() {
                        if (request != current || !isAttachedToWindow() || !hasWindowFocus()) return;
                        boolean access = agenda.allowed();
                        title.setText(access ? schedule.message : "Access off");
                        int count = schedule.entries.size();
                        detail.setText(!access || count == 0 ? "Select to open"
                                : count + (count == 1 ? " event" : " events") + " in 7 days");
                    }
                });
            }
        });
    }
}
