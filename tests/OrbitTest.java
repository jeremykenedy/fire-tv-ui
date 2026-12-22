package com.jeremykenedy.firetv.ui;

import java.time.LocalDate;

public final class OrbitTest {
    public static void main(String[] args) {
        // JPL Horizons vectors, Sun center, ecliptic J2000, 2026-12-22 12:00 TDB in AU.
        double[][] reference = {
            {-0.141802, -0.443531, -0.023242}, {-0.422312, 0.580364, 0.032343},
            {-0.004601, 0.983704, -0.000062}, {-0.922366, 1.355703, 0.051027},
            {-3.942556, 3.590370, 0.073295}, {9.136287, 2.215304, -0.402262},
            {8.638440, 17.399879, -0.047384}, {29.822329, 1.640102, -0.721027}
        };
        LocalDate day = LocalDate.of(2026, 12, 22);
        for (int i = 0; i < reference.length; i++) {
            Orbit planet = Orbit.PLANETS[i];
            Orbit.Point p = new Orbit.Path(planet, day).position();
            double[] ref = reference[i];
            double error = Math.hypot(Math.hypot(p.x - ref[0], p.y - ref[1]), p.z - ref[2]);
            if (!(error < (i < 4 ? 0.0005 : 0.02))) throw new AssertionError(planet.name);
        }
        if (Orbit.supported(LocalDate.of(2051, 1, 1)) || Orbit.supported(LocalDate.of(1799, 12, 31))
                || Orbit.featured(day) == Orbit.featured(day.plusDays(1))
                || Orbit.featured(day) != Orbit.featured(day.plusDays(8))) throw new AssertionError("Date handling");
    }
}
