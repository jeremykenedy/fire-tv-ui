package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.net.URI;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class SmartLightsActivity extends CardActivity {
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private EncryptedFile file;
    private SmartLights lights;
    private LinearLayout body;
    private TextView message;
    private String selected;
    private boolean active;
    private boolean filePresent;
    private int request;
    private AlertDialog confirmation;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        file = new EncryptedFile(this, "smart_lights");
        title("Smart-home favorites");
        message = text("", 17, MUTED);
        message.setPadding(0, 0, 0, dp(12));
        card.addView(message);
        body = scrollBody();
    }

    @Override protected void onResume() {
        super.onResume();
        active = true;
        final int current = busy("Loading favorites...");
        WORKER.execute(new Runnable() {
            @Override public void run() { reload(current, null); }
        });
    }

    @Override protected void onPause() {
        active = false;
        request++;
        if (confirmation != null) confirmation.dismiss();
        super.onPause();
    }

    private void render(String status) {
        body.removeAllViews();
        message.setText(status);
        TextView focus = null;
        if (lights != null) {
            for (final String id : lights.favorites) {
                TextView row = button(id, new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        selected = id;
                        checkLight(id, null, null);
                    }
                });
                addButton(body, row);
                if (id.equals(selected)) focus = row;
            }
        }
        if (lights == null ? !filePresent : lights.favorites.size() < SmartLights.LIMIT) {
            addButton(body, button(lights == null ? "Connect Home Assistant" : "Add light", new View.OnClickListener() {
                @Override public void onClick(View v) { add(); }
            }));
        }
        if (lights != null && !lights.favorites.isEmpty()) {
            addButton(body, button("Remove a favorite", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    new AlertDialog.Builder(SmartLightsActivity.this).setTitle("Remove a favorite")
                            .setItems(lights.favorites.toArray(new String[0]), new DialogInterface.OnClickListener() {
                                @Override public void onClick(DialogInterface dialog, int which) {
                                    String id = lights.favorites.get(which);
                                    lights.favorites.remove(which);
                                    save(lights, "Removed " + id + ".");
                                }
                            }).show();
                }
            }));
        }
        if (lights != null || filePresent) {
            addButton(body, button("Disconnect Home Assistant", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    new AlertDialog.Builder(SmartLightsActivity.this).setTitle("Forget this connection and all lights?")
                            .setMessage("This removes the saved token from this TV. Revoke it separately in Home Assistant.")
                            .setNegativeButton("Cancel", null)
                            .setPositiveButton("Disconnect", new DialogInterface.OnClickListener() {
                                @Override public void onClick(DialogInterface dialog, int which) {
                                    save(null, "Disconnected.");
                                }
                            }).show();
                }
            }));
        }
        body.addView(text("Select a light to check its state before choosing an action. Anyone with this remote can use these favorites. Removing the widget keeps the connection.", 16, MUTED));
        (focus == null ? body.getChildAt(0) : focus).requestFocus();
    }

    private EditText field(String hint, boolean secret) {
        EditText input = new EditText(this);
        input.setSingleLine();
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
                | (secret ? InputType.TYPE_TEXT_VARIATION_PASSWORD : InputType.TYPE_TEXT_VARIATION_URI));
        input.setHint(hint);
        input.setSaveEnabled(false);
        input.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        input.setId(View.generateViewId());
        return input;
    }

    private void add() {
        final boolean connect = lights == null;
        final EditText server = field("https://home.example:8123", false);
        final EditText entity = field("light.living_room", false);
        final EditText token = field("Long-lived access token", true);
        LinearLayout fields = new LinearLayout(this);
        fields.setOrientation(LinearLayout.VERTICAL);
        fields.setPadding(dp(20), 0, dp(20), 0);
        if (connect) fields.addView(server);
        fields.addView(entity);
        if (connect) fields.addView(token);
        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        scroll.addView(fields);
        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(connect ? "Connect Home Assistant" : "Add light")
                .setMessage(connect ? "Enter your HTTPS server, a light ID and a token for a dedicated user. Check and save sends the token to this server and saves it encrypted on this TV."
                        : "Enter a light ID on " + lights.server)
                .setView(scroll).setPositiveButton("Check and save", null).setNegativeButton("Cancel", null).create();
        dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        dialog.show();
        View apply = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
        server.setNextFocusDownId(entity.getId());
        entity.setNextFocusDownId(connect ? token.getId() : apply.getId());
        token.setNextFocusDownId(apply.getId());
        apply.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String id = entity.getText().toString().trim();
                URI host = connect ? LightAddress.server(server.getText().toString().trim()) : lights.server;
                if (host == null) {
                    server.setError("Use an HTTPS server without credentials, path or query.");
                    server.requestFocus();
                    return;
                }
                if (!LightAddress.valid(id) || (!connect && lights.favorites.contains(id))) {
                    entity.setError("Use a new light ID such as light.living_room.");
                    entity.requestFocus();
                    return;
                }
                SmartLights target = lights;
                if (connect) {
                    try {
                        target = new SmartLights(host, token.getText().toString().trim());
                    } catch (IllegalArgumentException invalid) {
                        token.setError("Enter a valid access token.");
                        token.requestFocus();
                        return;
                    }
                }
                token.setText("");
                dialog.dismiss();
                selected = id;
                if (connect) authorize(id, target);
                else checkLight(id, target, null);
            }
        });
        (connect ? server : entity).requestFocus();
    }

    private void authorize(final String id, final SmartLights target) {
        confirmation = new AlertDialog.Builder(this).setTitle("Connect to this server?")
                .setMessage(target.server + "\n\nSend the token to this server to check " + id
                        + "? Anyone with the remote can add and control lights on this account.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Connect", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        checkLight(id, target, null);
                    }
                }).show();
        confirmation.getButton(DialogInterface.BUTTON_NEGATIVE).requestFocus();
    }

    private void confirm(final String id, final boolean on) {
        String action = on ? "Turn off" : "Turn on";
        confirmation = new AlertDialog.Builder(this).setTitle(id + " is " + (on ? "on" : "off"))
                .setMessage(action + " " + id + " on " + lights.server + "?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton(action, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        checkLight(id, null, !on);
                    }
                }).show();
        confirmation.getButton(DialogInterface.BUTTON_NEGATIVE).requestFocus();
    }

    private int busy(String text) {
        body.removeAllViews();
        message.setText(text);
        return ++request;
    }

    private void save(final SmartLights target, final String status) {
        final int current = busy("Saving...");
        WORKER.execute(new Runnable() {
            @Override public void run() {
                try {
                    if (target == null) file.delete();
                    else target.save(file);
                    finishRequest(current, target, status, null);
                } catch (Exception failed) {
                    reload(current, "Could not save this change.");
                }
            }
        });
    }

    private void reload(int current, String note) {
        try {
            SmartLights saved = SmartLights.load(file);
            finishRequest(current, saved, note != null ? note : saved == null
                    ? "Connect a light to get started." : "Home Assistant on " + saved.server, null);
        } catch (Exception failed) {
            finishRequest(current, null, "Cannot read this connection. Disconnect and reconnect.", null);
        }
    }

    private void checkLight(final String id, final SmartLights adding, final Boolean desired) {
        final int current = busy(desired == null ? "Checking..." : "Sending request and checking state...");
        final SmartLights target = adding == null ? lights : adding;
        WORKER.execute(new Runnable() {
            @Override public void run() {
                try {
                    boolean on = desired == null ? target.state(id) : target.set(id, desired);
                    if (adding != null) {
                        target.favorites.add(id);
                        target.save(file);
                    }
                    String status = id + " reported " + (on ? "on" : "off") + ".";
                    if (desired != null && on != desired) status += " Change not confirmed. Check again.";
                    finishRequest(current, target, status, adding == null && desired == null ? on : null);
                } catch (Exception failed) {
                    String error = failed instanceof SmartLights.Problem ? failed.getMessage()
                            : "Could not check the light. Check the HTTPS connection and TV storage.";
                    reload(current, desired == null ? error : "Change not confirmed. " + error);
                }
            }
        });
    }

    private void finishRequest(final int current, final SmartLights result, final String status, final Boolean on) {
        runOnUiThread(new Runnable() {
            @Override public void run() {
                if (request != current || !active || isFinishing()) return;
                lights = result;
                filePresent = file.exists();
                render(status);
                if (on != null) confirm(selected, on);
            }
        });
    }
}
