package com.jeremykenedy.firetv.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class AstronomyActivity extends CardActivity implements Runnable {
    private PlanetMap map;
    private TextView name, info, group;
    private LocalDate date;
    private int selected;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Daily Astronomy");
        LinearLayout row = new LinearLayout(this);
        card.addView(row, new LinearLayout.LayoutParams(-1, 0, 1));
        ScrollView scroll = new ScrollView(this);
        row.addView(scroll, new LinearLayout.LayoutParams(0, -1, 1));
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(body);
        name = text("", 24, INK);
        body.addView(name);
        info = text("", 17, INK);
        info.setPadding(0, dp(6), 0, dp(10));
        body.addView(info);
        TextView next = button("Next planet", new View.OnClickListener() {
            @Override public void onClick(View v) { select(selected + 1); }
        });
        addButton(body, next);
        addButton(body, button("Previous planet", new View.OnClickListener() {
            @Override public void onClick(View v) { select(selected - 1); }
        }));
        group = text("", 16, MUTED);
        body.addView(group);
        body.addView(text("1 AU is about 150 million km. Planet sizes are enlarged. Earth uses the Earth-Moon center of mass.\nApproximate orbits from NASA JPL.", 15, MUTED));
        map = new PlanetMap(this);
        map.setBackground(background(0xff0a162a, 18));
        row.addView(map, new LinearLayout.LayoutParams(0, -1, 1.1f));
        next.requestFocus();
        date = LocalDate.now();
        select(state == null ? Orbit.featured(date) : state.getInt("planet"));
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("planet", selected);
    }

    @Override protected void onResume() {
        super.onResume();
        run();
    }

    @Override protected void onPause() {
        card.removeCallbacks(this);
        super.onPause();
    }

    @Override public void run() {
        LocalDate today = LocalDate.now();
        if (!date.equals(today)) {
            date = today;
            select(Orbit.featured(date));
        }
        card.postDelayed(this, 60000);
    }

    private void select(int index) {
        if (!Orbit.supported(date)) {
            name.setText("Check TV date");
            info.setText("The orbit model covers 1800 to 2050.");
            group.setText("");
            map.setVisibility(View.GONE);
            return;
        }
        selected = Math.floorMod(index, Orbit.PLANETS.length);
        Orbit planet = Orbit.PLANETS[selected];
        name.setText(planet.name + "    " + date.format(DateTimeFormatter.ofPattern("MMM d, yyyy")));
        double distance = new Orbit.Path(planet, date).position().distance();
        info.setText(String.format(Locale.US, "Around noon UTC\n%.2f AU from the Sun\nAbout %,.1f million km",
                distance, distance * 149.5978707));
        group.setText(selected < 4 ? "From the Sun outwards\nMercury, Venus, Earth, Mars"
                : "From the Sun outwards\nJupiter, Saturn, Uranus, Neptune");
        map.setVisibility(View.VISIBLE);
        map.show(date, selected);
    }
}
