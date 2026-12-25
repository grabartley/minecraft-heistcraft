package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MultiBlockConfigTest {

  @TempDir Path world;

  @ParameterizedTest(name = "from {0} to {1}")
  @CsvSource({"2,5,2", "5,5,5", "5,3,3", "99,2,2"})
  @DisplayName("a file's shortest door comes down to the tallest, and the width is left alone")
  void theShortestNeverPassesTheTallest(final int min, final int max, final int kept)
      throws IOException {
    assertEquals(new MultiBlockConfig(kept, max, 2, 4, true), loaded(min, max, 2, 4));
  }

  @ParameterizedTest(name = "from {0} to {1}")
  @CsvSource({"1,5,1", "5,5,5", "5,2,2", "99,1,1"})
  @DisplayName("a file's narrowest door comes down to the widest, and the height is left alone")
  void theNarrowestNeverPassesTheWidest(final int min, final int max, final int kept)
      throws IOException {
    assertEquals(new MultiBlockConfig(3, 4, kept, max, true), loaded(3, 4, min, max));
  }

  private MultiBlockConfig loaded(
      final int minHeight, final int maxHeight, final int minWidth, final int maxWidth)
      throws IOException {
    return ConfigFixtures.loaded(
            world,
            "multiBlock",
            """
            {"minDoorHeight": %d, "maxDoorHeight": %d, "minDoorWidth": %d, "maxDoorWidth": %d}
            """
                .formatted(minHeight, maxHeight, minWidth, maxWidth))
        .multiBlock();
  }
}
