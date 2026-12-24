package com.jeremykenedy.firetv.ui;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

final class TonightOrder {
    private final Set<String> order = new LinkedHashSet<>();

    TonightOrder(String stored, Set<String> saved) {
        for (String id : stored.split(",")) if (saved.contains(id)) order.add(id);
    }

    List<String> visible(List<String> available) {
        Set<String> ids = new LinkedHashSet<>(order);
        ids.retainAll(new HashSet<>(available));
        ids.addAll(available);
        return new ArrayList<>(ids);
    }

    void move(List<String> available, String id, int position) {
        List<String> titles = visible(available);
        if (position < 0 || position >= titles.size() || !titles.remove(id))
            throw new IllegalArgumentException("This title or position is unavailable.");
        titles.add(position, id);
        // Fill visible slots in the new order while leaving missing titles in place.
        Set<String> visible = new HashSet<>(titles);
        order.addAll(available);
        List<String> result = new ArrayList<>();
        int index = 0;
        for (String key : order) result.add(visible.contains(key) ? titles.get(index++) : key);
        order.clear();
        order.addAll(result);
    }

    void remove(String id) { order.remove(id); }

    String stored() { return String.join(",", order); }
}
