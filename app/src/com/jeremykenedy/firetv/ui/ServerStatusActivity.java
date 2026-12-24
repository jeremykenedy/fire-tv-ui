package com.jeremykenedy.firetv.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.net.URI;
import java.util.Date;

public final class ServerStatusActivity extends CardActivity implements ServerStatus.Listener, Runnable {
    private ServerStatus server;
    private TextView state, endpoint, details, change, refresh, clear;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        String id = getIntent().getStringExtra("widget");
        if (id == null) { finish(); return; }
        server = new ServerStatus(this, id);
        title("Home server");
        LinearLayout body = scrollBody();
        state = text("", 24, INK);
        endpoint = text("", 17, MUTED);
        details = text("", 17, MUTED);
        body.addView(state);
        body.addView(endpoint);
        body.addView(details);
        details.setPadding(0, 0, 0, dp(12));
        change = button("Add server", new View.OnClickListener() {
            @Override public void onClick(View v) { edit(); }
        });
        addButton(body, change);
        refresh = button("Check now", new View.OnClickListener() {
            @Override public void onClick(View v) { run(); }
        });
        addButton(body, refresh);
        clear = button("Remove server", new View.OnClickListener() {
            @Override public void onClick(View v) {
                new AlertDialog.Builder(ServerStatusActivity.this).setTitle("Stop checks and remove this address?")
                        .setPositiveButton("Remove", new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface dialog, int which) {
                                server.save(null);
                                run();
                                change.requestFocus();
                            }
                        }).setNegativeButton("Cancel", null).show();
            }
        });
        addButton(body, clear);
        body.addView(text("This TV sends a HEAD request once a minute while active. Checks stop at redirects. Only use a server you manage. Anyone with the remote can see the address.", 16, MUTED));
        change.requestFocus();
    }

    @Override protected void onResume() {
        super.onResume();
        if (server != null) run();
    }

    @Override protected void onPause() {
        card.removeCallbacks(this);
        if (server != null) server.cancel();
        super.onPause();
    }

    @Override public void run() {
        card.removeCallbacks(this);
        server.check(this);
        card.postDelayed(this, 60000);
    }

    @Override public void show(URI address, ServerCheck result) {
        boolean configured = address != null;
        state.setText(!configured ? "Check a web service" : result == null ? "Checking..." : result.status);
        endpoint.setText(configured ? address.toString() : "Use an HTTPS address or HTTP on a private IPv4 address.");
        details.setText(!configured ? "Keep passwords, tokens and query strings out of the address."
                : result == null ? "Waiting for a response" : result.detail + "    Checked "
                + DateFormat.getTimeFormat(this).format(new Date(result.checked)));
        change.setText(configured ? "Change address" : "Add server");
        refresh.setVisibility(configured ? View.VISIBLE : View.GONE);
        clear.setVisibility(refresh.getVisibility());
    }

    private void edit() {
        final EditText input = new EditText(this);
        input.setSingleLine();
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(512)});
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setText(server.address());
        input.setSelectAllOnFocus(true);
        input.setHint("https://server.example/status");
        final AlertDialog dialog = new AlertDialog.Builder(this).setTitle("Server address")
                .setMessage("Use a public status path without credentials. HTTP on a private network is unencrypted.")
                .setView(input).setNegativeButton("Cancel", null).setPositiveButton("Save and check", null).show();
        View apply = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
        input.setNextFocusDownId(apply.getId());
        apply.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String address = input.getText().toString().trim();
                if (ServerCheck.address(address) == null) {
                    input.setError("Use HTTPS or a private HTTP IPv4 address without credentials, query or fragment.");
                    input.requestFocus();
                    return;
                }
                dialog.dismiss();
                server.save(address);
                run();
                refresh.requestFocus();
            }
        });
        input.requestFocus();
    }
}
