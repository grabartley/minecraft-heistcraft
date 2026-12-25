package com.grahambartley.heistcraft.hearing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.GunStats;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SubsonicHushTest {

  private static GunStats stats(final double heardAt, final boolean suppressed) {
    return GunStats.DEFAULTS
        .with(GunStat.HEARD_AT, heardAt)
        .with(GunStat.SUPPRESSED, suppressed ? 1.0 : 0.0);
  }

  @ParameterizedTest(name = "{0} heard at {1}, suppressed {2}: {3}")
  @CsvSource({
    "SUBSONIC_PISTOL, 4, true, 4",
    "SUBSONIC_PISTOL, 24, false, 24",
    "SUBSONIC_RIFLE, 2, true, 4",
    "SUBSONIC_RIFLE, 3, true, 4",
    "SUBSONIC_RIFLE, 6, true, 4",
    "SUBSONIC_RIFLE, 40, false, 40",
    "PISTOL, 8, true, 8",
    "RIFLE, 12, true, 12",
    "RIFLE, 80, false, 80"
  })
  @DisplayName("a suppressed subsonic shot is heard at 4 blocks, and any other keeps its range")
  void heardAt(
      final Round round, final double before, final boolean suppressed, final double expected) {
    assertEquals(
        expected,
        SubsonicHush.over(Optional.of(round), stats(before, suppressed)).get(GunStat.HEARD_AT));
  }

  @Test
  @DisplayName("a suppressed gun with nothing of ours chambered keeps the very stats it came with")
  void leavesAnUnknownRoundAlone() {
    final GunStats stats = stats(8.0, true);
    assertSame(stats, SubsonicHush.over(Optional.empty(), stats));
  }
}
