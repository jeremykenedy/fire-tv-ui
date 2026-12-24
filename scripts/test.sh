#!/usr/bin/env bash
set -euo pipefail
TASK_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$TASK_ROOT"
mkdir -p .build/tests
javac -encoding UTF-8 -d .build/tests \
  app/src/com/jeremykenedy/firetv/ui/Screensavers.java \
  app/src/com/jeremykenedy/firetv/ui/TimeoutValues.java \
  app/src/com/jeremykenedy/firetv/ui/SleepTimerOptions.java \
  app/src/com/jeremykenedy/firetv/ui/InputValues.java \
  app/src/com/jeremykenedy/firetv/ui/DiagnosticValues.java \
  app/src/com/jeremykenedy/firetv/ui/StorageValues.java \
  app/src/com/jeremykenedy/firetv/ui/IdleDispatch.java \
  app/src/com/jeremykenedy/firetv/ui/AmbientSignal.java \
  app/src/com/jeremykenedy/firetv/ui/BreathingBreak.java \
  app/src/com/jeremykenedy/firetv/ui/DailyPuzzle.java \
  app/src/com/jeremykenedy/firetv/ui/Recipe.java \
  app/src/com/jeremykenedy/firetv/ui/HouseholdReminder.java \
  app/src/com/jeremykenedy/firetv/ui/CalendarRelease.java \
  app/src/com/jeremykenedy/firetv/ui/Countdown.java \
  tests/AmbientSignalTest.java \
  tests/BreathingBreakTest.java \
  tests/DailyPuzzleTest.java \
  tests/RecipeTest.java \
  tests/HouseholdReminderTest.java \
  tests/CalendarReleaseTest.java \
  tests/CountdownTest.java \
  app/src/com/jeremykenedy/firetv/ui/WorldClock.java \
  tests/WorldClockTest.java \
  app/src/com/jeremykenedy/firetv/ui/PhotoSample.java \
  tests/PhotoSampleTest.java \
  app/src/com/jeremykenedy/firetv/ui/TimerState.java \
  tests/TimerStateTest.java \
  app/src/com/jeremykenedy/firetv/ui/SunMoon.java \
  tests/SunMoonTest.java \
  app/src/com/jeremykenedy/firetv/ui/Horoscope.java \
  app/src/com/jeremykenedy/firetv/ui/Inspiration.java \
  app/src/com/jeremykenedy/firetv/ui/GradientPixels.java \
  app/src/com/jeremykenedy/firetv/ui/DailyWord.java \
  app/src/com/jeremykenedy/firetv/ui/WatchFilters.java \
  app/src/com/jeremykenedy/firetv/ui/LiveSchedule.java \
  app/src/com/jeremykenedy/firetv/ui/TonightOrder.java \
  app/src/com/jeremykenedy/firetv/ui/TonightPicks.java \
  tests/HoroscopeTest.java \
  app/src/com/jeremykenedy/firetv/ui/AgendaEntry.java \
  tests/AgendaEntryTest.java \
  app/src/com/jeremykenedy/firetv/ui/Trivia.java \
  tests/TriviaTest.java \
  app/src/com/jeremykenedy/firetv/ui/Delivery.java \
  app/src/com/jeremykenedy/firetv/ui/Commute.java \
  app/src/com/jeremykenedy/firetv/ui/ServerCheck.java \
  app/src/com/jeremykenedy/firetv/ui/LightAddress.java \
  app/src/com/jeremykenedy/firetv/ui/MusicLevels.java \
  app/src/com/jeremykenedy/firetv/ui/DailyComic.java \
  app/src/com/jeremykenedy/firetv/ui/PublicEvents.java \
  app/src/com/jeremykenedy/firetv/ui/ParkCamera.java \
  app/src/com/jeremykenedy/firetv/ui/RadarRegion.java \
  tests/DeliveryTest.java \
  tests/CommuteTest.java \
  tests/ServerCheckTest.java \
  tests/LightAddressTest.java \
  tests/MusicLevelsTest.java \
  tests/DailyComicTest.java \
  tests/PublicEventsTest.java \
  tests/ParkCameraTest.java \
  tests/RadarRegionTest.java \
  app/src/com/jeremykenedy/firetv/ui/Orbit.java \
  tests/OrbitTest.java \
  tests/InspirationTest.java \
  tests/GradientPixelsTest.java \
  tests/DailyWordTest.java \
  tests/WatchFiltersTest.java \
  tests/LiveScheduleTest.java \
  tests/TonightOrderTest.java \
  tests/TonightPicksTest.java \
  app/src/com/jeremykenedy/firetv/ui/GuardReport.java \
  app/src/com/jeremykenedy/firetv/ui/SettingsFocusReturn.java \
  tests/SettingsFocusReturnTest.java \
  tests/GuardReportTest.java \
  tests/IdleDispatchTest.java \
  tests/StorageValuesTest.java \
  tests/DiagnosticValuesTest.java \
  tests/InputValuesTest.java \
  tests/ScreensaversTest.java
java -cp .build/tests com.jeremykenedy.firetv.ui.SettingsFocusReturnTest
java -cp .build/tests com.jeremykenedy.firetv.ui.ScreensaversTest
java -cp .build/tests com.jeremykenedy.firetv.ui.StorageValuesTest
java -cp .build/tests com.jeremykenedy.firetv.ui.DiagnosticValuesTest
java -cp .build/tests com.jeremykenedy.firetv.ui.InputValuesTest
java -cp .build/tests com.jeremykenedy.firetv.ui.IdleDispatchTest
java -cp .build/tests com.jeremykenedy.firetv.ui.GuardReportTest
java -cp .build/tests com.jeremykenedy.firetv.ui.AmbientSignalTest
java -cp .build/tests com.jeremykenedy.firetv.ui.BreathingBreakTest
java -cp .build/tests com.jeremykenedy.firetv.ui.DailyPuzzleTest
java -cp .build/tests com.jeremykenedy.firetv.ui.RecipeTest
java -cp .build/tests com.jeremykenedy.firetv.ui.HouseholdReminderTest
java -cp .build/tests com.jeremykenedy.firetv.ui.CalendarReleaseTest
java -cp .build/tests com.jeremykenedy.firetv.ui.CountdownTest
java -cp .build/tests com.jeremykenedy.firetv.ui.WorldClockTest
java -cp .build/tests com.jeremykenedy.firetv.ui.PhotoSampleTest
java -cp .build/tests com.jeremykenedy.firetv.ui.TimerStateTest
java -cp .build/tests com.jeremykenedy.firetv.ui.SunMoonTest
java -cp .build/tests com.jeremykenedy.firetv.ui.HoroscopeTest
java -cp .build/tests com.jeremykenedy.firetv.ui.InspirationTest
java -cp .build/tests com.jeremykenedy.firetv.ui.GradientPixelsTest
java -cp .build/tests com.jeremykenedy.firetv.ui.DailyWordTest
java -cp .build/tests com.jeremykenedy.firetv.ui.WatchFiltersTest
java -cp .build/tests com.jeremykenedy.firetv.ui.LiveScheduleTest
java -cp .build/tests com.jeremykenedy.firetv.ui.TonightOrderTest
java -cp .build/tests com.jeremykenedy.firetv.ui.TonightPicksTest
java -cp .build/tests com.jeremykenedy.firetv.ui.OrbitTest
java -cp .build/tests com.jeremykenedy.firetv.ui.DeliveryTest
java -cp .build/tests com.jeremykenedy.firetv.ui.CommuteTest
java -cp .build/tests com.jeremykenedy.firetv.ui.ServerCheckTest
java -cp .build/tests com.jeremykenedy.firetv.ui.LightAddressTest
java -cp .build/tests com.jeremykenedy.firetv.ui.MusicLevelsTest
java -cp .build/tests com.jeremykenedy.firetv.ui.DailyComicTest
java -cp .build/tests com.jeremykenedy.firetv.ui.PublicEventsTest
java -cp .build/tests com.jeremykenedy.firetv.ui.ParkCameraTest
java -cp .build/tests com.jeremykenedy.firetv.ui.RadarRegionTest
java -cp .build/tests com.jeremykenedy.firetv.ui.TriviaTest
java -cp .build/tests com.jeremykenedy.firetv.ui.AgendaEntryTest
python3 -m unittest discover -s tests -p 'test_*.py' -v
