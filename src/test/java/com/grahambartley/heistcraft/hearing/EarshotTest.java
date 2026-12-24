package com.grahambartley.heistcraft.hearing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.hearing.Earshot.Listener;
import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.GunStats;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EarshotTest {

  @ParameterizedTest
  @CsvSource({
    "47, 48, true",
    "48, 48, true",
    "49, 48, false",
    "79, 80, true",
    "81, 80, false",
    "0, 0, false"
  })
  @DisplayName("a shot carries as far as it is heard at and no further")
  void reachesItsRange(final double blocks, final double heardAt, final boolean heard) {
    assertEquals(heard, Earshot.reaches(blocks * blocks, heardAt));
  }

  @ParameterizedTest
  @CsvSource({"48, 0, 48", "80, 0, 80", "48, 1, 0", "-4, 0, 0"})
  @DisplayName("a suppressed gun is heard by nobody whatever its range")
  void suppressedGunsCarryNowhere(
      final double heardAt, final double suppressed, final double expected) {
    final GunStats stats =
        GunStats.DEFAULTS.with(GunStat.HEARD_AT, heardAt).with(GunStat.SUPPRESSED, suppressed);
    assertEquals(expected, Earshot.of(stats));
  }

  @Test
  void keepsOnlyThoseInRangeAndNamesEachOnce() {
    final Earshot<String> earshot =
        new Earshot<>(
            List.of(
                new Listener<>("near", 9.0),
                new Listener<>("far", 400.0),
                new Listener<>("near", 16.0)));
    assertEquals(List.of("near"), earshot.within(10.0));
    assertEquals(List.of("near", "far"), earshot.within(20.0));
  }
}
