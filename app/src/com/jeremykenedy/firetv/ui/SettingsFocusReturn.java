package com.jeremykenedy.firetv.ui;

import java.lang.ref.WeakReference;

/** Returns focus to a Home tile after settings or a card action. */
public final class SettingsFocusReturn {
    public interface Target {
        String[] identities();
        int selectedIndex();
        boolean settingsOpen();
        void focus(int index);
    }

    private static WeakReference<Object> owner = new WeakReference<>(null);
    private static Target target;
    private static String selected;
    private static int cardVisit;
    private static String returning;
    private static String setupId;
    private static int setupOffset;
    private static int index;
    private static int generation;
    private static boolean pending;
    private static boolean queued;
    private static boolean submenu;
    private static boolean submenuBack;
    private static boolean movedBeforeTiles;

    private SettingsFocusReturn() {}

    public static void register(Object home, Target current) {
        if (owner.get() != home) {
            reset();
            owner = new WeakReference<>(home);
        }
        target = current;
    }

    public static void selected(String identity) {
        if (!pending && identity != null) {
            selected = identity;
            movedBeforeTiles = false;
        }
    }

    static Runnable leavingCard() {
        final String app = selected;
        final int visit = ++cardVisit;
        return new Runnable() {
            @Override public void run() {
                if (visit != cardVisit || app == null || pending || target == null || target.settingsOpen()) return;
                String[] apps = target.identities();
                for (int i = 0; i < apps.length; i++) {
                    if (app.equals(apps[i])) {
                        target.focus(i);
                        return;
                    }
                }
            }
        };
    }

    static void rememberSetup(String id, int offset) {
        if (!pending) return;
        setupId = id;
        setupOffset = offset;
    }

    static String setupId() {
        return setupId;
    }

    static int setupOffset() {
        return setupOffset;
    }

    public static void submenu(boolean active) {
        submenu = active;
    }

    // Compose can finish closing its submenu between key down and key up.
    // Do not let that same Back press also close the parent panel.
    public static boolean consumeSubmenuBack(int action, int repeat) {
        if (action == 0 && repeat == 0) submenuBack = submenu;
        boolean consume = submenuBack && !submenu;
        if (action == 1) submenuBack = false;
        return consume;
    }

    public static boolean inSubmenu() {
        return submenu;
    }

    public static void opened() {
        submenu = false;
        setupId = null;
        generation++;
        returning = selected;
        index = target == null ? 0 : target.selectedIndex();
        pending = true;
        queued = false;
    }

    public static Runnable closing() {
        if (!pending || target == null) return null;
        queued = true;
        final int visit = ++generation;
        return new Runnable() {
            @Override public void run() {
                if (visit != generation || !pending) return;
                Target current = target;
                String identity = returning;
                int fallback = index;
                clearPending();
                if (owner.get() == null || current == null || current.settingsOpen()) return;
                String[] identities = current.identities();
                if (identities.length == 0) return;
                int position = Math.max(0, Math.min(fallback, identities.length - 1));
                for (int i = 0; i < identities.length; i++) {
                    if (identity != null && identity.equals(identities[i])) {
                        position = i;
                        break;
                    }
                }
                current.focus(position);
            }
        };
    }

    public static void direction() {
        if (selected == null && !pending && !movedBeforeTiles && target != null
                && !target.settingsOpen() && target.identities().length == 0) {
            movedBeforeTiles = true;
        }
    }

    public static boolean keepStartupFocus() {
        boolean keep = movedBeforeTiles;
        movedBeforeTiles = false;
        return keep;
    }

    public static void navigation() {
        cardVisit++;
        if (queued) clearPending();
    }

    public static void reset() {
        movedBeforeTiles = false;
        submenu = false;
        submenuBack = false;
        clearPending();
        owner.clear();
        target = null;
        selected = null;
    }

    private static void clearPending() {
        generation++;
        setupId = null;
        pending = false;
        queued = false;
        returning = null;
    }
}
