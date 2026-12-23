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
        String feed = FeaturedCardRules.key("test.feed", true, "feed:watch-next", "");
        List<FeedOrder.Feed> mixed = HomeContentOrder.read(c, Arrays.asList(new FeedOrder.Feed(feed, "Test")));
        HomeContentOrder.move(c, mixed, feed, -1);
        c.prefs.failures = 1;
        fails(() -> HomeContentOrder.reserve(c, true));
        if (HomeContentOrder.slots(new String[0]).size() != 4) throw new AssertionError("Unexpected gap");
        HomeContentOrder.reserve(c, true);
        slots = HomeContentOrder.slots(new String[0]);
        HomeContentSlot missing = slots.get(3);
        if (!feed.equals(missing.key) || missing.column != -1 || missing.card != -1 || slots.get(4).column != 3)
            throw new AssertionError("Missing feed displaced the next column");
        if (HomeContentOrder.slots(new String[]{feed}).get(3).card != 0) throw new AssertionError("Feed did not return");
        c.prefs.values.put("hide_watch_next", true);
        if (HomeContentOrder.slots(new String[]{feed}).size() != 4) throw new AssertionError("Widgets only left a gap");
        c.prefs.values.remove("hide_watch_next");
        HomeContentOrder.reserve(c, false);
        if (HomeContentOrder.slots(new String[0]).size() != 4) throw new AssertionError("Gap remained after disabling");
        c.prefs.values.put(HomeContentOrderRules.SETTING, previous);
        List<String> columns = Arrays.asList(entries.get(0).key, entries.get(1).key);
        c.dashboards.values.put("enabled", true);
        c.dashboards.values.put("A", HomeContentOrderRules.encode(columns));
        c.dashboards.values.put("B", previous);
        c.dashboards.values.put(DashboardRotation.hiddenKey("A"), Collections.singleton(feed));
        int[] refreshes = {0};
        DashboardRotation.start(c, () -> refreshes[0]++);
        if (!HomeContentOrder.order(columns).equals(columns)) throw new AssertionError("First dashboard missing");
        if (HomeContentOrder.slots(new String[]{feed}).size() != 4)
            throw new AssertionError("Dashboard A included its hidden feed");
        c.focused = false;
        Handler.pending.run();
        if (refreshes[0] != 0) throw new AssertionError("Rotated behind another window");
        c.focused = true;
        Handler.pending.run();
        if (HomeContentOrder.slots(new String[]{feed}).size() != 5)
            throw new AssertionError("Dashboard B inherited hidden feeds from A");
        if (refreshes[0] != 1 || !HomeContentOrder.order(columns).get(0).equals(columns.get(1)))
            throw new AssertionError("Second dashboard missing");
        Handler.pending.run();
        DashboardRotation.stop();
        if (Handler.pending != null || !HomeContentOrder.saved(c).equals(previous)
                || !HomeContentOrder.order(columns).get(0).equals(columns.get(1)))
            throw new AssertionError("Stop did not restore the regular order");
        if (HomeContentOrder.slots(new String[]{feed}).size() != 5)
            throw new AssertionError("Regular order inherited a dashboard filter");
        int[] starts = {840, 1320, 360};
        if (DashboardRotation.mostRecent(starts, 3, 0) != 1 || DashboardRotation.mostRecent(starts, 3, 359) != 1
                || DashboardRotation.mostRecent(starts, 3, 360) != 2 || DashboardRotation.mostRecent(starts, 3, 840) != 0)
            throw new AssertionError("Local schedule did not wrap at midnight or switch at the start minute");
        c.dashboards.values.put("mode", "A");
        DashboardRotation.start(c, () -> refreshes[0]++);
        DashboardRotation.postpone();
        if (Handler.pending != null || !HomeContentOrder.order(columns).equals(columns))
            throw new AssertionError("Manual choice started a timer or showed the wrong order");
        DashboardRotation.stop();
        c.dashboards.values.put("start_B", 450);
        DashboardRotation.select(c.dashboards, DashboardRotation.TIMER);
        DashboardRotation.select(c.dashboards, DashboardRotation.DAILY);
        if (!"A".equals(DashboardRotation.manual(c.dashboards))) throw new AssertionError("Lost manual dashboard");
        DashboardRotation.select(c.dashboards, DashboardRotation.manual(c.dashboards));
        if (!DashboardRotation.DAILY.equals(DashboardRotation.schedule(c.dashboards))
                || DashboardRotation.startMinute(c.dashboards, 1) != 450)
            throw new AssertionError("Returning to A lost the last schedule or start time");
        DashboardRotation.select(c.dashboards, DashboardRotation.schedule(c.dashboards));
        DashboardRotation.removeDashboard(c.dashboards, "B");
        if (!"A".equals(DashboardRotation.mode(c.dashboards)) || !c.dashboards.contains(DashboardRotation.hiddenKey("A")))
            throw new AssertionError("Removing B did not restore A and its feed choices");
        c.dashboards.values.put("B", previous);
        DashboardRotation.select(c.dashboards, DashboardRotation.TIMER);
        DashboardRotation.removeDashboard(c.dashboards, "A");
        if (!DashboardRotation.REGULAR.equals(DashboardRotation.mode(c.dashboards))
                || !DashboardRotation.REGULAR.equals(DashboardRotation.manual(c.dashboards))
                || c.dashboards.contains(DashboardRotation.hiddenKey("A")))
            throw new AssertionError("Deleted manual dashboard retained");
        c.dashboards.values.put("mode", DashboardRotation.DAILY);
        DashboardRotation.start(c, () -> refreshes[0]++);
        if (Handler.pending != null) throw new AssertionError("Schedule ran without two dashboards");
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
