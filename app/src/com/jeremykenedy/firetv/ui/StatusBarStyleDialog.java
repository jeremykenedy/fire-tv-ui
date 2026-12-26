package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import java.io.IOException;

public final class StatusBarStyleDialog {
    private StatusBarStyleDialog() {}

    public static void show(final Context context, final Runnable refresh) {
        new AlertDialog.Builder(context).setTitle("Status bar style")
                .setSingleChoiceItems(StatusBarStyle.NAMES, StatusBarStyle.selected(DeviceSettings.prefs(context)),
                        new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface dialog, final int choice) {
                                dialog.dismiss();
                                confirm(context, refresh, choice);
                            }
                        }).setNegativeButton("Cancel", null).show();
    }

    private static void confirm(final Context context, final Runnable refresh, final int choice) {
        String change = choice == 2 ? "Remove the status bar's custom colors and turn off tint."
                : choice == 0 ? "Use a solid dark status bar with light text and icons."
                : "Use a solid light status bar with dark text and icons.";
        new AlertDialog.Builder(context).setTitle(StatusBarStyle.NAMES[choice])
                .setMessage(change + " Position, minimal mode, visibility, clock format, weather and other settings stay as they are.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton(choice == 2 ? "Restore colors" : "Use style", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        try {
                            SavedSetupSettings.apply(DeviceSettings.prefs(context), StatusBarStyle.values(choice));
                        } catch (IOException | RuntimeException failed) {
                            new AlertDialog.Builder(context).setTitle("Could not save status bar style")
                                    .setMessage("The style could not be saved. Try again.").setPositiveButton("Close", null).show();
                            return;
                        }
                        refresh.run();
                    }
                }).show();
    }
}
