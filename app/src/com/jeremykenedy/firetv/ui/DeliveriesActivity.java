package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public final class DeliveriesActivity extends CardActivity implements Deliveries.Callback {
    private Deliveries store;
    private List<Delivery> items;
    private TextView message;
    private LinearLayout body;
    private int selected;
    private boolean saving;
    private AlertDialog trackingCode;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Package tracking");
        message = text("Loading...", 17, MUTED);
        card.addView(message);
        body = scrollBody();
        store = new Deliveries(this);
        store.load(this);
    }

    @Override public void loaded(List<Delivery> result, String error) {
        if (isFinishing() || isDestroyed()) return;
        saving = false;
        if (result != null) items = result;
        body.removeAllViews();
        message.setText(error != null ? error
                : "Dates and statuses are set here. Open the carrier page for live tracking.");
        if (items == null) {
            addButton(body, button("Retry", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    v.setEnabled(false);
                    store.load(DeliveriesActivity.this);
                }
            }));
        } else {
            for (int i = 0; i < items.size(); i++) {
                final int index = i;
                Delivery item = items.get(i);
                addButton(body, button(item.label() + "    " + item.summary(LocalDate.now()),
                        new View.OnClickListener() {
                            @Override public void onClick(View view) { actions(index); }
                        }));
            }
            if (items.size() < 20) {
                addButton(body, button("Add package", new View.OnClickListener() {
                    @Override public void onClick(View view) { carrier(); }
                }));
            }
        }
        body.getChildAt(Math.min(selected, body.getChildCount() - 1)).requestFocus();
    }

    private void carrier() {
        final Delivery.Carrier[] options = Delivery.Carrier.values();
        String[] labels = new String[options.length];
        for (int i = 0; i < options.length; i++) labels[i] = options[i].label;
        new AlertDialog.Builder(this).setTitle("Choose a carrier")
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) { number(options[which]); }
                }).show();
    }

    private void number(final Delivery.Carrier carrier) {
        final EditText input = new EditText(this);
        input.setSingleLine();
        input.setSaveEnabled(false);
        input.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(64)});
        final AlertDialog dialog = new AlertDialog.Builder(this).setTitle(carrier.label + " tracking number")
                .setMessage("Saved on this TV. Anyone using the remote can open the carrier page.")
                .setView(input).setPositiveButton("Save", null).setNegativeButton("Cancel", null).show();
        View save = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
        input.setNextFocusDownId(save.getId());
        save.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                Delivery item;
                try {
                    item = new Delivery(carrier, input.getText().toString(), 0, null);
                } catch (IllegalArgumentException invalid) {
                    input.setError("Use 8 to 34 letters or digits. Spaces and hyphens are optional.");
                    input.requestFocus();
                    return;
                }
                for (Delivery saved : items) {
                    if (saved.carrier == carrier && saved.number.equals(item.number)) {
                        input.setError("Already saved");
                        input.requestFocus();
                        return;
                    }
                }
                dialog.dismiss();
                save(items.size(), item);
            }
        });
        input.requestFocus();
    }

    private void actions(final int index) {
        final Delivery item = items.get(index);
        String[] choices = {"Open " + item.carrier.label + " tracking", "Set expected date",
                "Change status", "Remove package", "Track on phone"};
        new AlertDialog.Builder(this).setTitle(item.label()).setItems(choices,
                new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        switch (which) {
                            case 0: open(item); break;
                            case 1: date(index, item); break;
                            case 2: status(index, item); break;
                            case 3: remove(index, item); break;
                            case 4: confirmPhone(item); break;
                        }
                    }
                }).show();
    }

    private void confirmPhone(final Delivery item) {
        AlertDialog prompt = new AlertDialog.Builder(this).setTitle("Show tracking code?")
                .setMessage(item.label() + ". Anyone who scans this code gets the full tracking link. "
                        + "The code closes after one minute.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Show code", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) { showCode(item); }
                }).show();
        prompt.getButton(DialogInterface.BUTTON_NEGATIVE).requestFocus();
    }

    private void showCode(Delivery item) {
        final TrackingCode code = new TrackingCode(this, item);
        final AlertDialog dialog = new AlertDialog.Builder(this).setTitle("Scan with your phone")
                .setView(code).setPositiveButton("Close", null).create();
        dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        final Runnable hide = new Runnable() {
            @Override public void run() { dialog.dismiss(); }
        };
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override public void onDismiss(DialogInterface dismissed) {
                card.removeCallbacks(hide);
                if (trackingCode == dialog) trackingCode = null;
            }
        });
        trackingCode = dialog;
        dialog.show();
        card.postDelayed(hide, 60000);
    }

    @Override protected void onPause() {
        if (trackingCode != null) trackingCode.dismiss();
        super.onPause();
    }

    private void open(final Delivery item) {
        new AlertDialog.Builder(this).setTitle("Open " + item.carrier.label + " tracking?")
                .setMessage("This shares the full number with the browser or app and the carrier. It may stay in browsing history.")
                .setPositiveButton("Open", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        try {
                            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(item.url()))
                                    .addCategory(Intent.CATEGORY_BROWSABLE));
                        } catch (android.content.ActivityNotFoundException | SecurityException unavailable) {
                            Toast.makeText(DeliveriesActivity.this, "No browser available", Toast.LENGTH_LONG).show();
                        }
                    }
                }).setNegativeButton("Cancel", null).show();
    }

    private void date(final int index, final Delivery item) {
        final LocalDate today = LocalDate.now();
        DateTimeFormatter format = DateTimeFormatter.ofPattern("EEE, MMM d");
        String[] days = new String[32];
        days[0] = "No expected date";
        for (int i = 1; i < days.length; i++)
            days[i] = (i == 1 ? "Today, " : i == 2 ? "Tomorrow, " : "") + today.plusDays(i - 1).format(format);
        new AlertDialog.Builder(this).setTitle("Expected delivery").setItems(days,
                new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        save(index, new Delivery(item.carrier, item.number, item.state,
                                which == 0 ? null : today.plusDays(which - 1)));
                    }
                }).show();
    }

    private void status(final int index, final Delivery item) {
        new AlertDialog.Builder(this).setTitle("Change status")
                .setSingleChoiceItems(Delivery.STATES, item.state, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        save(index, new Delivery(item.carrier, item.number, which, item.expected));
                    }
                }).show();
    }

    private void remove(final int index, Delivery item) {
        new AlertDialog.Builder(this).setTitle("Remove " + item.label() + "?")
                .setPositiveButton("Remove", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) { save(index, null); }
                }).setNegativeButton("Cancel", null).show();
    }

    private void save(int index, Delivery value) {
        if (saving) return;
        List<Delivery> updated = new ArrayList<>(items);
        if (value == null) updated.remove(index);
        else if (index == updated.size()) updated.add(value);
        else updated.set(index, value);
        selected = index;
        saving = true;
        message.setText("Saving...");
        body.removeAllViews();
        store.save(updated, this);
    }
}
