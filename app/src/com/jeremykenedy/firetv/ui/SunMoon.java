package com.jeremykenedy.firetv.ui;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

final class SunMoon {
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");
    private static final long NEW_MOON = Instant.parse("2026-06-15T02:54:00Z").toEpochMilli();
    private static final String[] PHASES = {"New moon", "Waxing crescent", "First quarter", "Waxing gibbous",
            "Full moon", "Waning gibbous", "Last quarter", "Waning crescent"};

    final String zone;
    final LocalDate date;
    final String phase, daylight;

    SunMoon(Instant now, String location) {
        String[] parts = location.split(" ");
        zone = parts[0];
        ZoneId city = ZoneId.of(zone);
        date = now.atZone(city).toLocalDate();
        double days = (now.toEpochMilli() - NEW_MOON) / 86400000.0;
        int index = (int) Math.round(days * 8 / 29.53059);
        phase = PHASES[Math.floorMod(index, PHASES.length)];
        daylight = daylight(city, Double.parseDouble(parts[1]), Double.parseDouble(parts[2]));
    }

    private String daylight(ZoneId city, double latitude, double longitude) {
        // NOAA's fractional-year approximation at local noon, with standard horizon refraction.
        double angle = 2 * Math.PI * (date.getDayOfYear() - 1) / date.lengthOfYear();
        double equation = 229.18 * (0.000075 + 0.001868 * Math.cos(angle) - 0.032077 * Math.sin(angle)
                - 0.014615 * Math.cos(2 * angle) - 0.040849 * Math.sin(2 * angle));
        double declination = 0.006918 - 0.399912 * Math.cos(angle) + 0.070257 * Math.sin(angle)
                - 0.006758 * Math.cos(2 * angle) + 0.000907 * Math.sin(2 * angle)
                - 0.002697 * Math.cos(3 * angle) + 0.00148 * Math.sin(3 * angle);
        double lat = Math.toRadians(latitude);
        double cosine = (Math.cos(Math.toRadians(90.833)) - Math.sin(lat) * Math.sin(declination))
                / (Math.cos(lat) * Math.cos(declination));
        if (cosine < -1) return "Polar day";
        if (cosine > 1) return "Polar night";
        double halfDay = 4 * Math.toDegrees(Math.acos(cosine));
        double noonMinutes = 720 - 4 * longitude - equation;
        ZonedDateTime midnight = date.atStartOfDay(ZoneOffset.UTC).withZoneSameInstant(city);
        LocalDate solarDate = midnight.plusMinutes(Math.round(noonMinutes)).toLocalDate();
        midnight = midnight.plusHours(24 * (date.toEpochDay() - solarDate.toEpochDay()));
        return CLOCK.format(midnight.plusMinutes(Math.round(noonMinutes - halfDay))) + " to "
                + CLOCK.format(midnight.plusMinutes(Math.round(noonMinutes + halfDay)));
    }
}
