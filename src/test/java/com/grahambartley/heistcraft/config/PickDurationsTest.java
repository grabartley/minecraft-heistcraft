package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PickDurationsTest {

  @TempDir Path world;

  @ParameterizedTest
  @CsvSource({"GOLD,10", "COPPER,20", "IRON,30", "DIAMOND,40"})
  @DisplayName("each tier reads its own duration")
  void eachTierReadsItsOwnDuration(final PickTier tier, final int ticks) {
    assertEquals(ticks, new PickDurations(10, 20, 30, 40).ticksFor(tier));
  }

  @ParameterizedTest(name = "{0}, {1}, {2}, {3}")
  @CsvSource({
    "40,60,100,160,60,100,160",
    "20,20,300,300,20,300,300",
    "60,40,100,160,60,100,160",
    "40,60,50,160,60,60,160",
    "40,60,100,99,60,100,100",
    "100,40,60,20,100,100,100"
  })
  @DisplayName("a file's metal that picks faster than a softer one is slowed to match it")
  void harderMetalsNeverPickFaster(
      final int gold,
      final int copper,
      final int iron,
      final int diamond,
      final int keptCopper,
      final int keptIron,
      final int keptDiamond)
      throws IOException {
    final PickDurations durations =
        ConfigFixtures.loaded(
                world,
                "locks",
                """
                {"pickDurations": {"gold": %d, "copper": %d, "iron": %d, "diamond": %d}}
                """
                    .formatted(gold, copper, iron, diamond))
            .locks()
            .picking()
            .durations();

    assertEquals(gold, durations.goldTicks());
    assertEquals(keptCopper, durations.copperTicks());
    assertEquals(keptIron, durations.ironTicks());
    assertEquals(keptDiamond, durations.diamondTicks());
  }
}
