package com.jeremykenedy.firetv.ui;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

public final class CalendarReleaseTest {
    public static void main(String[] args) {
        LocalDate today = LocalDate.of(2028, 2, 28);
        CalendarRelease game = new CalendarRelease("Orbit | Two", "Xbox", today.plusDays(1));
        List<CalendarRelease> list = CalendarRelease.read(new HashSet<>(Arrays.asList(
                "2028-02-27|Movie|Past", game.stored(), "2028-02-28|Nintendo|Now",
                "2028-02-30|PC|Invalid", "invalid", "2028-03-01|Movie|Next")));
        if (list.size() != 4 || !"Now".equals(CalendarRelease.next(list, today).title))
            throw new AssertionError("Show a release due today ahead of future releases");
        CalendarRelease leap = CalendarRelease.next(list, today.plusDays(1));
        if (!game.stored().equals(leap.stored()) || !"Tomorrow".equals(leap.countdown(today))
                || !"Today".equals(leap.countdown(today.plusDays(1)))
                || !"In 2 days".equals(list.get(3).countdown(today))
                || CalendarRelease.next(list, today.plusDays(3)) != null)
            throw new AssertionError("Advance dates across leap day and skip past releases");
    }
}
