package com.grahambartley.heistcraft.config;

import static com.grahambartley.heistcraft.config.ConfigFixtures.with;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GunConfigTest {

  @ParameterizedTest
  @CsvSource({"100, 6.0, 6.0", "50, 6.0, 3.0", "10, 18.0, 1.8", "250, 2.5, 6.25", "500, 8.0, 40.0"})
  @DisplayName("gun damage scales a blow by its percentage")
  void scales(final int percent, final double blow, final double dealt) {
    assertEquals(dealt, with(GunConfig.GUN_DAMAGE, percent).guns().scaled(blow), 1.0E-9);
  }

  @ParameterizedTest
  @CsvSource({
    "true, false, false, true",
    "true, false, true, false",
    "false, true, false, false",
    "false, true, true, true",
    "true, true, true, true",
    "false, false, false, false"
  })
  @DisplayName("each setting decides breaking on its own side of a ward")
  void breakingFollowsTheWard(
      final boolean outside, final boolean inside, final boolean warded, final boolean breaks) {
    assertEquals(
        breaks,
        with(
                GunConfig.EXPLOSIVES_BREAK_BLOCKS,
                outside,
                GunConfig.EXPLOSIVES_BREAK_BLOCKS_IN_WARD,
                inside)
            .guns()
            .explosivesBreak(warded));
  }

  @ParameterizedTest(name = "clean {0}, start {1}, max {2} loads as {3}, {4}, {5}")
  @CsvSource({
    "60, 2, 15, 60, 2, 15",
    "9, 2, 15, 10, 2, 15",
    "501, 2, 15, 500, 2, 15",
    "60, 51, 90, 60, 50, 90",
    "60, 2, 91, 60, 2, 90",
    "60, 20, 15, 60, 15, 15",
    "60, 2, 0, 60, 0, 0"
  })
  @DisplayName(
      "a saved jam setting is kept in range, and the first chance never passes the highest")
  void jamsLoadInOrder(
      final int clean,
      final int start,
      final int max,
      final int loadedClean,
      final int loadedStart,
      final int loadedMax,
      @TempDir final Path world)
      throws IOException {
    final GunConfig guns =
        ConfigFixtures.loaded(
                world,
                "guns",
                "{\"gunCleanShots\": %d, \"gunJamStart\": %d, \"gunJamMax\": %d}"
                    .formatted(clean, start, max))
            .guns();
    assertEquals(loadedClean, guns.gunCleanShots());
    assertEquals(loadedStart, guns.gunJamStart());
    assertEquals(loadedMax, guns.gunJamMax());
  }
}
