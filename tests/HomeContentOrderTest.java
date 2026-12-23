package com.jeremykenedy.firetv.ui;
import java.util.*;

public final class HomeContentOrderTest {
    public static void main(String[] args) {
        String a = HomeContentOrderRules.column(0), b = HomeContentOrderRules.column(1);
        String card = FeaturedCardRules.key("test.feed", false, "channel", "");
        List<String> available = Arrays.asList(a, card, b);
        Set<String> saved = HomeContentOrderRules.move(Collections.<String>emptySet(), available, card, -1);
        if (!HomeContentOrderRules.visible(saved, available).equals(Arrays.asList(card, a, b))) throw new AssertionError();
        // An unavailable feed keeps its rank while its visible neighbors move.
        saved = HomeContentOrderRules.move(saved, Arrays.asList(a, b), b, -1);
        if (!HomeContentOrderRules.all(saved, available).equals(Arrays.asList(card, b, a))) throw new AssertionError("Unavailable position lost");
        String c = HomeContentOrderRules.column(2);
        if (!HomeContentOrderRules.visible(saved, Arrays.asList(a,b,c)).equals(Arrays.asList(b,a,c))) throw new AssertionError("New slot replaced saved positions");
        Set<String> first = HomeContentOrderRules.encode(available);
        if (!HomeContentOrderRules.visible(first, Arrays.asList(b, c, a)).equals(Arrays.asList(a, b, c)))
            throw new AssertionError("Missing feed left a gap");
        if (!HomeContentOrderRules.visible(saved, available).equals(Arrays.asList(card, b, a))
                || !HomeContentOrderRules.visible(first, available).equals(available))
            throw new AssertionError("Switching dashboards changed a saved position");
        if (!HomeContentOrderRules.valid(saved)) throw new AssertionError();
        Set<String> invalid = new HashSet<>(saved);
        invalid.add(HomeContentOrderRules.GROUP + ":0000:" + c);
        if (HomeContentOrderRules.valid(invalid)) throw new AssertionError("Duplicate rank accepted");
        invalid = new HashSet<>();
        invalid.add(HomeContentOrderRules.GROUP + ":0512:" + c);
        if (HomeContentOrderRules.valid(invalid)) throw new AssertionError("Out-of-range rank accepted");
        invalid.clear();invalid.add("bad");
        if (HomeContentOrderRules.valid(invalid)) throw new AssertionError();
        if (!HomeContentOrderRules.visible(Collections.<String>emptySet(), available).equals(available)) throw new AssertionError("Reset order");
        if (!HomeContentOrderRules.visible(saved, Collections.<String>emptyList()).isEmpty()) throw new AssertionError();
        System.out.println("Shared Home order and unavailable position checks passed");
    }
}
