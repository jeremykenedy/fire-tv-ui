package com.jeremykenedy.firetv.ui;

public final class SettingsFocusReturnTest {
    private static final class Home implements SettingsFocusReturn.Target {
        String[] apps = {"first", "middle", "last"};
        int selected = 1;
        int focused = -1;
        boolean open;
        public String[] identities() { return apps; }
        public int selectedIndex() { return selected; }
        public boolean settingsOpen() { return open; }
        public void focus(int index) { focused = index; }
    }

    private static Home visit(String selected) {
        SettingsFocusReturn.reset();
        Home home = new Home();
        SettingsFocusReturn.register(home, home);
        SettingsFocusReturn.selected(selected);
        SettingsFocusReturn.opened();
        return home;
    }

    private static void expect(int expected, Home home) {
        if (home.focused != expected) throw new AssertionError(expected + " != " + home.focused);
    }

    private static void startupFocus() {
        Home home = new Home();
        home.apps = new String[0];
        SettingsFocusReturn.register(home, home);
        if (SettingsFocusReturn.keepStartupFocus()) throw new AssertionError("Untouched startup lost tile focus");
        SettingsFocusReturn.direction();
        home.apps = new String[]{"first"};
        SettingsFocusReturn.register(home, home);
        if (!SettingsFocusReturn.keepStartupFocus()) throw new AssertionError("App discovery stole navigation");
        SettingsFocusReturn.direction();
        if (SettingsFocusReturn.keepStartupFocus()) throw new AssertionError("Later tile focus suppressed");

        home.apps = new String[0];
        SettingsFocusReturn.direction();
        Home next = new Home();
        SettingsFocusReturn.register(next, next);
        if (SettingsFocusReturn.keepStartupFocus()) throw new AssertionError("Navigation leaked to another Home");
    }

    private static void backDuringSubmenuTransition() {
        visit("middle");
        SettingsFocusReturn.submenu(true);
        if (SettingsFocusReturn.consumeSubmenuBack(0, 0)) throw new AssertionError("Submenu missed Back");
        SettingsFocusReturn.submenu(false);
        if (!SettingsFocusReturn.consumeSubmenuBack(0, 1)) throw new AssertionError("Repeat reached parent");
        if (!SettingsFocusReturn.consumeSubmenuBack(1, 0)) throw new AssertionError("Release closed parent");
        if (SettingsFocusReturn.consumeSubmenuBack(0, 0) || SettingsFocusReturn.consumeSubmenuBack(1, 0))
            throw new AssertionError("Parent missed the next Back press");
    }

    public static void main(String[] args) {
        startupFocus();
        backDuringSubmenuTransition();
        Home home = visit("middle");
        SettingsFocusReturn.selected(null);
        SettingsFocusReturn.selected("first");
        SettingsFocusReturn.closing().run();
        expect(1, home);
        if (SettingsFocusReturn.closing() != null) throw new AssertionError("Completed visit retained");

        home = visit("middle");
        home.apps = new String[]{"last", "first", "middle"};
        SettingsFocusReturn.closing().run();
        expect(2, home);

        home = visit("middle");
        home.apps = new String[]{"first", "last"};
        SettingsFocusReturn.closing().run();
        expect(1, home);

        home = visit("last");
        home.selected = 2;
        home.apps = new String[]{"first"};
        SettingsFocusReturn.closing().run();
        expect(0, home);

        for (String selected : new String[]{"first", "last"}) {
            home = visit(selected);
            SettingsFocusReturn.closing().run();
            expect(selected.equals("first") ? 0 : 2, home);
        }

        home = visit("middle");
        home.apps = new String[0];
        SettingsFocusReturn.closing().run();
        expect(-1, home);

        home = visit("middle");
        Runnable older = SettingsFocusReturn.closing();
        SettingsFocusReturn.opened();
        older.run();
        expect(-1, home);
        SettingsFocusReturn.closing().run();
        expect(1, home);

        home = visit("middle");
        older = SettingsFocusReturn.closing();
        SettingsFocusReturn.navigation();
        older.run();
        expect(-1, home);
        if (SettingsFocusReturn.closing() != null) throw new AssertionError("Cancelled visit retained");

        home = visit("middle");
        older = SettingsFocusReturn.closing();
        Home replacement = new Home();
        SettingsFocusReturn.register(replacement, replacement);
        older.run();
        expect(-1, home);
        expect(-1, replacement);

        home = visit("middle");
        home.open = true;
        SettingsFocusReturn.closing().run();
        expect(-1, home);
        if (SettingsFocusReturn.closing() != null) throw new AssertionError("New popup retained old visit");

        home = visit("middle");
        older = SettingsFocusReturn.closing();
        SettingsFocusReturn.reset();
        older.run();
        expect(-1, home);
        home = visit("middle");
        SettingsFocusReturn.rememberSetup("six", 320);
        if (!"six".equals(SettingsFocusReturn.setupId()) || SettingsFocusReturn.setupOffset() != 320) {
            throw new AssertionError("Saved setup position lost within Settings");
        }
        SettingsFocusReturn.closing().run();
        SettingsFocusReturn.opened();
        if (SettingsFocusReturn.setupId() != null) throw new AssertionError("Stale setup after leaving Settings");
        SettingsFocusReturn.reset();
        SettingsFocusReturn.register(home, home);
        SettingsFocusReturn.selected("last");
        Runnable restore = SettingsFocusReturn.leavingCard();
        SettingsFocusReturn.register(replacement, replacement);
        SettingsFocusReturn.selected("first");
        restore.run();
        expect(2, replacement);
        replacement.focused = -1;
        restore = SettingsFocusReturn.leavingCard();
        SettingsFocusReturn.navigation();
        restore.run();
        expect(-1, replacement);
        System.out.println("Settings return identity, fallback and cancellation checks passed");
    }
}
