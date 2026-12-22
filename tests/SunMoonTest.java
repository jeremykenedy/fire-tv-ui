package com.jeremykenedy.firetv.ui;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

public final class SunMoonTest {
    public static void main(String[] args) throws Exception {
        Instant june = Instant.parse("2026-06-22T12:00:00Z");
        for (String line : Files.readAllLines(Paths.get("app/zone-locations.txt"))) {
            String[] fields = line.split(" ");
            require(fields[0].contains("/") && Math.abs(Double.parseDouble(fields[1])) <= 90
                    && Math.abs(Double.parseDouble(fields[2])) <= 180);
        }
        String london = "Europe/London 51.50833 -0.12528";
        String[] times = new SunMoon(june, london).daylight.split(" to ");
        require(Math.abs(LocalTime.parse(times[0]).toSecondOfDay() - 16980) <= 300);
        require(Math.abs(LocalTime.parse(times[1]).toSecondOfDay() - 76860) <= 300);
        require(new SunMoon(june, "Pacific/Kiritimati 1.86667 -157.33333").date.equals(LocalDate.of(2026, 6, 23)));
        require(new SunMoon(june, "Arctic/Longyearbyen 78.22 15.65").daylight.equals("Polar day"));
        require(new SunMoon(Instant.parse("2026-12-22T00:00:00Z"), "Arctic/Longyearbyen 78.22 15.65")
                .daylight.equals("Polar night"));
        require(new SunMoon(Instant.parse("2026-06-29T23:56:00Z"), london).phase.equals("Full moon"));
        require(new SunMoon(Instant.parse("2026-01-18T19:52:00Z"), london).phase.equals("New moon"));
        require(new SunMoon(Instant.parse("2026-07-07T19:29:00Z"), london).phase.equals("Last quarter"));
        System.out.println("Sun times, date line, polar conditions and moon phases passed.");
    }

    private static void require(boolean test) {
        if (!test) throw new AssertionError();
    }
}
