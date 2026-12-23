package com.jeremykenedy.firetv.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

final class HomeContentOrderRules {
    static final String SETTING = "home_content_order";
    static final String GROUP = FeaturedCardRules.key("fire-tv-ui", false, "mixed-home-content", "");
    static final int LIMIT = 512;

    private HomeContentOrderRules() {}

    static String column(int index) {
        if (index < 0 || index > 3) throw new IllegalArgumentException("Invalid widget column.");
        return FeaturedCardRules.key("fire-tv-ui", false, "widget-column:" + index, "");
    }

    static boolean valid(Set<String> saved) {
        if (saved.size() > LIMIT) return false;
        Set<String> items = new LinkedHashSet<>();
        Set<Integer> ranks = new LinkedHashSet<>();
        for (String record : saved) {
            if (!CardOrderRules.valid(record) || !record.startsWith(GROUP + ":")
                    || Integer.parseInt(record.substring(65, 69)) >= LIMIT) return false;
            if (!items.add(record.substring(70)) || !ranks.add(Integer.parseInt(record.substring(65, 69)))) return false;
        }
        return true;
    }

    static List<String> all(Set<String> saved, List<String> available) {
        if (!valid(saved)) throw new IllegalArgumentException("Invalid widgets and cards order.");
        List<String> records = new ArrayList<>(saved);
        Collections.sort(records, new Comparator<String>() {
            @Override public int compare(String a, String b) { return a.compareTo(b); }
        });
        List<String> result = new ArrayList<>();
        for (String record : records) result.add(record.substring(70));
        for (String key : available) {
            if (!FeaturedCardRules.validKey(key)) throw new IllegalArgumentException("Invalid Home slot.");
            if (!result.contains(key)) result.add(key);
        }
        if (result.size() > LIMIT) throw new IllegalStateException("There are too many Home positions.");
        return result;
    }

    static List<String> visible(Set<String> saved, List<String> available) {
        List<String> result = all(saved, available);
        result.retainAll(available);
        return result;
    }

    static Set<String> move(Set<String> saved, List<String> available, String key, int direction) {
        if (direction != -1 && direction != 1) throw new IllegalArgumentException("Invalid move.");
        List<String> order = all(saved, available);
        List<String> visible = visible(saved, available);
        int from = visible.indexOf(key);
        if (from < 0) throw new IllegalArgumentException("This Home item is no longer available.");
        int to = Math.max(0, Math.min(visible.size() - 1, from + direction));
        Collections.swap(order, order.indexOf(key), order.indexOf(visible.get(to)));
        return encode(order);
    }

    static Set<String> encode(List<String> order) {
        Set<String> result = new LinkedHashSet<>();
        for (int i = 0; i < order.size(); i++)
            result.add(GROUP + ":" + String.format(java.util.Locale.ROOT, "%04d", i) + ":" + order.get(i));
        return result;
    }
}
