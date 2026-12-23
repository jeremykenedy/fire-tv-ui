package com.jeremykenedy.firetv.ui;
import android.app.Activity;
import android.os.Handler;
import java.util.*;

public final class HomeContentSettingsTest {
    private static void fails(Runnable action) {
        try { action.run(); throw new AssertionError("Expected save failure"); }
        catch (IllegalStateException expected) {}
    }
    public static void main(String[] args) {
        final Activity c = new Activity();
        c.prefs.values.put("enable_widgets", false);
        c.prefs.values.put("featured_feed_order", new HashSet<>(Arrays.asList("unchanged")));
        c.prefs.values.put("widgets_config", "[[{\"id\":\"clock\",\"type\":\"DigitalClock\",\"size\":\"Big\"}],[{\"id\":\"weather\",\"type\":\"Weather\",\"size\":\"Small\"},{\"id\":\"date\",\"type\":\"Calendar\",\"size\":\"Small\"}]]");
        HomeContentOrder.initialize(c);
        if (HomeContentOrder.enabled()) throw new AssertionError("Mixed enabled by default");
        HomeContentOrder.enabled(c, true);
        c.prefs.failures = 1;
        fails(new Runnable(){public void run(){HomeContentOrder.enabled(c,false);}});
        if (!HomeContentOrder.enabled()) throw new AssertionError("Failed toggle remained effective");
        final List<FeedOrder.Feed> entries = HomeContentOrder.read(c, Collections.<FeedOrder.Feed>emptyList());
        if (!entries.get(0).label.contains("Digital Clock") || !entries.get(1).label.contains("Weather + Calendar")) throw new AssertionError("Widget labels");
        c.prefs.failures = 1;
        fails(new Runnable(){public void run(){HomeContentOrder.move(c,entries,entries.get(1).key,-1);}});
        if (c.prefs.values.containsKey(HomeContentOrderRules.SETTING)) throw new AssertionError("Failed first save remained effective");
        HomeContentOrder.move(c,entries,entries.get(1).key,-1);
        final Set<String> previous = new HashSet<>(HomeContentOrder.saved(c));
        c.prefs.failures = 1;
        fails(new Runnable(){public void run(){HomeContentOrder.reset(c);}});
        if (!HomeContentOrder.saved(c).equals(previous)) throw new AssertionError("Failed reset changed order");
        List<HomeContentSlot> slots = HomeContentOrder.slots(new String[]{HomeContentOrderRules.column(3)});
        if (slots.get(0).column != 1) throw new AssertionError("Shared order not applied");
        List<String> columns = Arrays.asList(entries.get(0).key, entries.get(1).key);
        c.dashboards.values.put("enabled", true);
        c.dashboards.values.put("A", HomeContentOrderRules.encode(columns));
        c.dashboards.values.put("B", previous);
        int[] refreshes = {0};
        DashboardRotation.start(c, () -> refreshes[0]++);
        if (!HomeContentOrder.order(columns).equals(columns)) throw new AssertionError("First dashboard missing");
        c.focused = false;
        Handler.pending.run();
        if (refreshes[0] != 0) throw new AssertionError("Rotated behind another window");
        c.focused = true;
        Handler.pending.run();
        if (refreshes[0] != 1 || !HomeContentOrder.order(columns).get(0).equals(columns.get(1)))
            throw new AssertionError("Second dashboard missing");
        Handler.pending.run();
        DashboardRotation.stop();
        if (Handler.pending != null || !HomeContentOrder.saved(c).equals(previous)
                || !HomeContentOrder.order(columns).get(0).equals(columns.get(1)))
            throw new AssertionError("Stop did not restore the regular order");
        c.prefs.values.put("hide_watch_next", true);
        if (HomeContentOrder.slots(new String[]{FeaturedCardRules.key("feed.app",false,"a","")}).size()!=4) throw new AssertionError("Hidden cards shown");
        if (!Boolean.FALSE.equals(c.prefs.values.get("enable_widgets")) || !c.prefs.values.get("featured_feed_order").equals(new HashSet<>(Arrays.asList("unchanged")))) throw new AssertionError("Legacy choices changed");
        HomeContentOrder.reset(c);
        if (!HomeContentOrder.saved(c).isEmpty()) throw new AssertionError();
        List<String> remembered = new ArrayList<>();
        for (int i=0;i<HomeContentOrderRules.LIMIT;i++) remembered.add(FeaturedCardRules.key("saved.feed",false,"feed:"+i,""));
        Set<String> full = HomeContentOrderRules.move(Collections.<String>emptySet(),remembered,remembered.get(0),1);
        c.prefs.values.put(HomeContentOrderRules.SETTING,full);
        List<String> newColumns = Arrays.asList(HomeContentOrderRules.column(0),HomeContentOrderRules.column(1));
        if (!HomeContentOrder.order(newColumns).equals(newColumns) || !HomeContentOrder.saved(c).equals(full))
            throw new AssertionError("Overflow fallback must keep saved unavailable positions intact");
        if (HomeContentOrder.read(c,Collections.<FeedOrder.Feed>emptyList()).size()!=4 || !HomeContentOrder.saved(c).equals(full))
            throw new AssertionError("Overflow editor fallback changed saved order");
        System.out.println("Mixed mode defaults, widget labels and failed-save rollback checks passed");
    }
}
