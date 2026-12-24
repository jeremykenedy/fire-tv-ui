package com.jeremykenedy.firetv.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

final class ReleaseEditor {
    private final Activity activity;
    private final ReleaseDates dates;
    private final Runnable refresh;

    ReleaseEditor(Activity activity, ReleaseDates dates, Runnable refresh) {
        this.activity = activity;
        this.dates = dates;
        this.refresh = refresh;
    }

    void add() {
        new AlertDialog.Builder(activity).setTitle("Movie or game platform")
                .setItems(CalendarRelease.TYPES, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        title(CalendarRelease.TYPES[which], null);
                    }
                }).show();
    }

    void options(final CalendarRelease item) {
        new AlertDialog.Builder(activity).setTitle(item.title)
                .setItems(new String[]{"Change release date", "Rename", "Remove release"},
                        new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface dialog, int which) {
                                if (which == 0) month(item.type, item.title, item);
                                else if (which == 1) title(item.type, item);
                                else remove(item);
                            }
                        }).show();
    }

    private void title(final String type, final CalendarRelease old) {
        final EditText input = new EditText(activity);
        input.setSingleLine();
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(80)});
        if (old != null) input.setText(old.title);
        input.setSelectAllOnFocus(true);
        final AlertDialog prompt = new AlertDialog.Builder(activity).setTitle(type + " title").setView(input)
                .setNegativeButton("Cancel", null).setPositiveButton(old == null ? "Next" : "Save", null).show();
        View accept = prompt.getButton(DialogInterface.BUTTON_POSITIVE);
        input.setNextFocusDownId(accept.getId());
        accept.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String title = input.getText().toString().trim();
                if (title.isEmpty()) {
                    input.setError("Enter a title");
                    input.requestFocus();
                    return;
                }
                prompt.dismiss();
                if (old == null) month(type, title, null);
                else save(old, new CalendarRelease(title, type, old.date));
            }
        });
        input.requestFocus();
    }

    private void month(final String type, final String title, final CalendarRelease old) {
        final YearMonth start = YearMonth.now();
        String[] months = new String[36];
        DateTimeFormatter format = DateTimeFormatter.ofPattern("MMMM uuuu");
        for (int i = 0; i < months.length; i++) months[i] = start.plusMonths(i).format(format);
        new AlertDialog.Builder(activity).setTitle("Release month").setItems(months,
                new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        day(type, title, old, start.plusMonths(which));
                    }
                }).show();
    }

    private void day(final String type, final String title, final CalendarRelease old, YearMonth month) {
        LocalDate today = LocalDate.now();
        final LocalDate first = month.equals(YearMonth.from(today)) ? today : month.atDay(1);
        String[] days = new String[month.lengthOfMonth() - first.getDayOfMonth() + 1];
        DateTimeFormatter format = DateTimeFormatter.ofPattern("EEE, MMM d, uuuu");
        for (int i = 0; i < days.length; i++) days[i] = first.plusDays(i).format(format);
        new AlertDialog.Builder(activity).setTitle("Release day").setItems(days,
                new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        save(old, new CalendarRelease(title, type, first.plusDays(which)));
                    }
                }).show();
    }

    private void remove(final CalendarRelease item) {
        AlertDialog confirm = new AlertDialog.Builder(activity).setTitle("Remove " + item.title + "?")
                .setMessage(item.type + "   |   " + ReleaseChart.DATE.format(item.date))
                .setNegativeButton("Cancel", null).setPositiveButton("Remove", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) { save(item, null); }
                }).show();
        confirm.getButton(DialogInterface.BUTTON_NEGATIVE).requestFocus();
    }

    private void save(CalendarRelease old, CalendarRelease replacement) {
        if (dates.change(old, replacement)) refresh.run();
        else Toast.makeText(activity, "Already on your calendar", Toast.LENGTH_SHORT).show();
    }
}
