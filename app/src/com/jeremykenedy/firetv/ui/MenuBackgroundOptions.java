package com.jeremykenedy.firetv.ui;

/** Portable menu-only animation choices; the existing wallpaper is never replaced in storage. */
public final class MenuBackgroundOptions {
    static final String STYLE = "menu_animation";
    static final String FROZEN = "menu_animation_frozen";
    static final String PALETTE = "menu_background_palette";
    static final String OVERLAY = "menu_overlay";
    static final String OVERLAY_FROZEN = "menu_overlay_frozen";
    static final String OVERLAY_SPEED = "menu_overlay_speed";
    static final String OVERLAY_INTENSITY = "menu_overlay_intensity";
    static final String OVERLAY_OPACITY = "menu_overlay_opacity";
    static final String OVERLAY_PALETTE = "menu_overlay_palette";
    static final String SPEED = "menu_animation_speed";
    static final String INTENSITY = "menu_animation_intensity";
    static final String BRIGHTNESS = "menu_animation_brightness";
    static final String[] STYLES = {"off", "particles", "aurora", "constellation", "prism",
            "silk", "bokeh", "stars", "embers", "waves", "rain", "orbits", "rays",
            "still_midnight", "still_graphite", "still_forest", "still_plum",
            "snow", "snowflakes", "leaves", "hearts_falling", "hearts_floating", "petals", "lanterns", "contours", "fireflies",
            "scene_halloween", "scene_christmas", "scene_winter", "scene_hanukkah", "scene_diwali",
            "scene_new_year", "scene_lunar_new_year", "scene_ramadan", "scene_eid_fitr", "scene_spring", "scene_autumn",
            "scene_valentine", "scene_st_patrick", "scene_easter", "scene_kwanzaa", "scene_thanksgiving", "scene_summer",
            "scene_epiphany", "scene_eid_adha", "scene_passover", "scene_rosh_hashanah", "scene_yom_kippur",
            "scene_sukkot", "scene_purim", "scene_holi", "scene_navratri", "scene_janmashtami",
            "scene_ganesh_chaturthi", "scene_vaisakhi", "scene_gurpurab", "scene_vesak", "scene_losar",
            "scene_obon", "scene_mahavir_jayanti", "scene_paryushan", "scene_naw_ruz", "scene_ridvan",
            "scene_nowruz", "scene_mehrgan", "scene_independence", "scene_juneteenth", "moonlit_lake"};
    static final String[] LABELS = {"Off: use my wallpaper", "Quiet particles", "Aurora ribbons",
            "Connected lights", "Prism light", "Flowing silk", "Soft bokeh", "Drifting stars",
            "Warm embers", "Ocean ribbons", "Gentle rain", "Orbital arcs", "Light rays",
            "Still: Midnight blue", "Still: Warm graphite", "Still: Forest dusk", "Still: Plum velvet",
            "Falling snow", "Drifting snowflakes", "Falling leaves", "Falling hearts", "Floating hearts",
            "Drifting petals", "Floating lights", "Contour field", "Firefly drift", "Halloween scene", "Christmas scene",
            "Winter solstice scene", "Hanukkah scene", "Diwali scene", "New Year scene", "Lunar New Year scene",
            "Ramadan scene", "Eid al-Fitr scene", "Spring equinox scene", "Autumn equinox scene",
            "Valentine's Day scene", "St. Patrick's Day scene", "Easter scene", "Kwanzaa scene",
            "Thanksgiving scene", "Summer solstice scene",
            "Epiphany scene", "Eid al-Adha scene", "Passover scene", "Rosh Hashanah scene", "Yom Kippur scene",
            "Sukkot scene", "Purim scene", "Holi scene", "Navratri scene", "Janmashtami scene",
            "Ganesh Chaturthi scene", "Vaisakhi scene", "Gurpurab scene", "Vesak scene", "Losar scene",
            "Obon scene", "Mahavir Jayanti scene", "Paryushan scene", "Naw-Ruz scene", "Ridvan scene",
            "Nowruz scene", "Mehregan scene", "Independence Day scene", "Juneteenth scene", "Moonlit Lake"};
    static final int LAKE = style("moonlit_lake");
    static final int[] SPEEDS = {25, 50, 100};
    static final int[] LEVELS = {25, 50, 75, 100};

    private MenuBackgroundOptions() {}

    static int style(String value) {
        for (int i = 0; i < STYLES.length; i++) if (STYLES[i].equals(value)) return i;
        return 0;
    }

    // Keep the renderer IDs stable while placing the new scene next to Off.
    static int[] pickerOrder() {
        int[] order = new int[STYLES.length];
        order[1] = LAKE;
        int next = 2;
        for (int i = 1; i < order.length; i++) if (i != LAKE) order[next++] = i;
        return order;
    }

    static boolean animated(int style) {
        return style > 0 && style < STYLES.length && (style < 13 || style >= 17);
    }

    static String holidayScene(int style) {
        switch (style) {
            case 26: return "halloween";
            case 27: return "christmas";
            case 28: return "winter";
            case 29: return "hanukkah";
            case 30: return "diwali";
            case 31: return "new_year";
            case 32: return "lunar_new_year";
            case 33: return "ramadan";
            case 34: return "eid_fitr";
            case 35: return "spring";
            case 36: return "autumn";
            case 37: return "valentine";
            case 38: return "st_patrick";
            case 39: return "easter";
            case 40: return "kwanzaa";
            case 41: return "thanksgiving";
            case 42: return "summer";
            case 43: return "epiphany";
            case 44: return "eid_adha";
            case 45: return "passover";
            case 46: return "rosh_hashanah";
            case 47: return "yom_kippur";
            case 48: return "sukkot";
            case 49: return "purim";
            case 50: return "holi";
            case 51: return "navratri";
            case 52: return "janmashtami";
            case 53: return "ganesh_chaturthi";
            case 54: return "vaisakhi";
            case 55: return "gurpurab";
            case 56: return "vesak";
            case 57: return "losar";
            case 58: return "obon";
            case 59: return "mahavir_jayanti";
            case 60: return "paryushan";
            case 61: return "naw_ruz";
            case 62: return "ridvan";
            case 63: return "nowruz";
            case 64: return "mehrgan";
            case 65: return "independence";
            case 66: return "juneteenth";
            default: return null;
        }
    }

    static int seasonalStyle(int style) {
        if (style == 26) return 19;
        if (style == 27 || style == 28) return 17;
        if (style == 29 || style == 30 || style >= 31 && style <= 34) return 23;
        if (style == 35) return 22;
        if (style == 36) return 19;
        if (style == 37) return 21;
        if (style == 38 || style == 41) return 19;
        if (style == 39) return 22;
        if (style == 40 || style == 42) return 23;
        String scene = holidayScene(style);
        HolidayThemes.Theme theme = HolidayThemes.find(scene);
        if (theme != null) {
            int motion = style(theme.motif);
            return motion >= 17 && motion <= 23 ? motion : 23;
        }
        return style;
    }

    static int level(int value) {
        for (int level : LEVELS) if (level == value) return value;
        return 50;
    }

    static int speed(int value) {
        for (int speed : SPEEDS) if (speed == value) return value;
        return 50;
    }
}
