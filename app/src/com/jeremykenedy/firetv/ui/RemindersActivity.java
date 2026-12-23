package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.time.LocalDate;
import java.util.Locale;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import org.json.JSONException;

public final class RemindersActivity extends CardActivity {
    private static final String[] TASKS = {"Take out trash", "Feed pets", "Water plants", "Clean kitchen", "Custom task"};
    private Reminders reminders;
    private LinearLayout body;
    private TextView message;
    private HouseholdReminder draft;
    private int editing;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Household reminders");
        message = text("", 16, MUTED);
        message.setPadding(0, 0, 0, dp(10));
        card.addView(message);
        body = scrollBody();
        render(0);
    }

    private void render(int focus) {
        draft = null;
        body.removeAllViews();
        ZonedDateTime now = ZonedDateTime.now();
        message.setText("Anyone using this TV can see and complete tasks. Times follow " + now.getZone() + ".");
        try {
            reminders = new Reminders(this);
        } catch (JSONException | RuntimeException failure) {
            message.setText("Could not read reminders. Press Back and try again.");
            return;
        }
        for (int i = 0; i < reminders.tasks.size(); i++) {
            final int index = i;
            HouseholdReminder task = reminders.tasks.get(i);
            String status = task.done(now) ? "Done. Next " : task.due(now).isAfter(now) ? "Next " : "Due ";
            addButton(body, button(task.name + "    " + task.repeat() + "    " + status + Reminders.DATE.format(task.due(now)),
                    new View.OnClickListener() {
                        @Override public void onClick(View v) { actions(index); }
                    }));
        }
        if (reminders.tasks.size() < Reminders.LIMIT) {
            addButton(body, button("Add reminder", new View.OnClickListener() {
                @Override public void onClick(View v) { chooseTask(); }
            }));
        }
        body.getChildAt(Math.min(focus, body.getChildCount() - 1)).requestFocus();
    }

    private void chooseTask() {
        new AlertDialog.Builder(this).setTitle("Add reminder").setItems(TASKS, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface dialog, int which) {
                editing = reminders.tasks.size();
                draft = new HouseholdReminder(TASKS[which], LocalDate.now(), which == 0 ? 7 : which == 2 ? 3 : 1, 480, null);
                editor();
                if (which == TASKS.length - 1) rename(true);
            }
        }).show();
    }

    private void actions(final int index) {
        final HouseholdReminder task = reminders.tasks.get(index);
        final ZonedDateTime now = ZonedDateTime.now();
        final boolean canComplete = !task.occurrence(now).isAfter(now);
        String toggle = task.done(now) ? "Undo completion" : "Mark done";
        String[] choices = canComplete ? new String[]{toggle, "Edit", "Delete"} : new String[]{"Edit", "Delete"};
        new AlertDialog.Builder(this).setTitle(task.name).setItems(choices, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface dialog, int which) {
                switch (canComplete ? which : which + 1) {
                    case 0:
                        LocalDate done = task.done(now) ? null : task.occurrence(now).toLocalDate();
                        reminders.tasks.set(index, new HouseholdReminder(task.name, task.first, task.days, task.minute, done));
                        save(index);
                        break;
                    case 1:
                        editing = index;
                        draft = task;
                        editor();
                        break;
                    case 2:
                        confirmDelete(index);
                        break;
                }
            }
        }).show();
    }

    private void confirmDelete(final int index) {
        new AlertDialog.Builder(this).setTitle("Delete " + reminders.tasks.get(index).name + "?")
                .setNegativeButton("Cancel", null).setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        reminders.tasks.remove(index);
                        save(index);
                    }
                }).show();
    }

    private void save(int index) {
        try {
            reminders.save();
        } catch (JSONException | IllegalStateException failure) {
            error(failure);
        }
        render(index);
    }

    private void editor() {
        body.removeAllViews();
        message.setText("Left and Right adjust each value. Times follow " + ZonedDateTime.now().getZone()
                + ". Changing the schedule clears completion. Back cancels.");
        addButton(body, button("Task    " + draft.name, new View.OnClickListener() {
            @Override public void onClick(View v) { rename(false); }
        }));
        for (int i = 0; i < 4; i++) addButton(body, field(i));
        addButton(body, button("Save reminder", new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (editing == reminders.tasks.size()) reminders.tasks.add(draft);
                else reminders.tasks.set(editing, draft);
                save(editing);
            }
        }));
        body.getChildAt(0).requestFocus();
    }

    private void rename(final boolean creating) {
        final EditText input = new EditText(this);
        input.setSingleLine();
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(48)});
        input.setHint("Enter a task");
        if (!creating) input.setText(draft.name);
        input.setSelectAllOnFocus(true);
        final AlertDialog dialog = new AlertDialog.Builder(this).setTitle("Task").setView(input)
                .setNegativeButton("Cancel", null).setPositiveButton("Apply", null).show();
        if (creating) dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override public void onDismiss(DialogInterface ignored) {
                render(editing);
            }
        });
        View apply = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
        input.setNextFocusDownId(apply.getId());
        apply.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String name = input.getText().toString().trim();
                if (name.isEmpty()) {
                    input.setError("Enter a task");
                    return;
                }
                draft = new HouseholdReminder(name, draft.first, draft.days, draft.minute, draft.completed);
                dialog.setOnDismissListener(null);
                dialog.dismiss();
                editor();
            }
        });
        input.requestFocus();
    }

    private String label(int field) {
        if (field == 0) return "First day    " + draft.first.format(DateTimeFormatter.ofPattern("EEE MMM d, uuuu"));
        if (field == 1) return "Repeat    " + draft.repeat();
        return String.format(Locale.ROOT, field == 2 ? "Hour    %02d" : "Minute    %02d",
                field == 2 ? draft.minute / 60 : draft.minute % 60);
    }

    private TextView field(final int field) {
        TextView row = button(label(field), new View.OnClickListener() {
            @Override public void onClick(View v) { adjust(field, 1); }
        });
        row.setOnKeyListener(new View.OnKeyListener() {
            @Override public boolean onKey(View v, int key, KeyEvent event) {
                if (key != KeyEvent.KEYCODE_DPAD_LEFT && key != KeyEvent.KEYCODE_DPAD_RIGHT) return false;
                if (event.getAction() == KeyEvent.ACTION_DOWN) adjust(field, key == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : 1);
                return true;
            }
        });
        return row;
    }

    private void adjust(int field, int direction) {
        LocalDate first = draft.first;
        int days = draft.days, hour = draft.minute / 60, minute = draft.minute % 60;
        switch (field) {
            case 0: first = first.plusDays(direction); break;
            case 1: days = (days - 1 + direction + 31) % 31 + 1; break;
            case 2: hour = (hour + direction + 24) % 24; break;
            case 3: minute = (minute + direction + 60) % 60; break;
        }
        draft = new HouseholdReminder(draft.name, first, days, hour * 60 + minute, null);
        for (int i = 0; i < 4; i++) ((TextView) body.getChildAt(i + 1)).setText(label(i));
    }

    @Override public void onBackPressed() {
        if (draft != null) render(editing);
        else super.onBackPressed();
    }
}
