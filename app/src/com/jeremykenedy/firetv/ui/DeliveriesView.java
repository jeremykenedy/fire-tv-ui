package com.jeremykenedy.firetv.ui;

import android.content.Context;
import java.time.LocalDate;
import java.util.List;

final class DeliveriesView extends StatusWidget implements Deliveries.Callback {
    private final Deliveries store;
    private final boolean counts;
    private boolean loading;

    DeliveriesView(Context context, boolean counts) {
        super(context, 60000);
        this.counts = counts;
        store = new Deliveries(context);
        status.setText("Package tracking");
        title.setText("Loading...");
    }

    @Override void update() {
        if (!loading) {
            loading = true;
            store.load(this);
        }
    }

    @Override public void loaded(List<Delivery> items, String error) {
        loading = false;
        if (!isAttachedToWindow()) return;
        if (error != null) {
            title.setText("Unavailable");
            detail.setText("Select to retry");
            return;
        }
        int pending = 0;
        for (Delivery item : items) if (!item.delivered()) pending++;
        Delivery next = Delivery.next(items);
        title.setText(counts ? pending + " pending" : items.isEmpty() ? "Add package"
                : next == null ? "All delivered" : next.carrier.label + "  |  " + pending + " pending");
        detail.setText(counts || next == null ? "Select to open" : next.summary(LocalDate.now()));
    }
}
