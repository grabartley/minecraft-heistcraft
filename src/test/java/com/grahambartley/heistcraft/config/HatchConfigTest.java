package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HatchConfigTest {

  @TempDir Path world;

  @ParameterizedTest(name = "from {0} to {1}")
  @CsvSource({"1,5,1", "5,5,5", "6,5,5", "9,1,1"})
  @DisplayName("a file's smallest hatch comes down to the largest when it is above it")
  void theSmallestNeverPassesTheLargest(final int min, final int max, final int kept)
      throws IOException {
    final HatchConfig config =
        ConfigFixtures.loaded(
                world,
                "hatches",
                "{\"minHatchSize\": %d, \"maxHatchSize\": %d}".formatted(min, max))
            .hatches();

    assertEquals(new HatchConfig(kept, max, true, true), config);
  }
}
