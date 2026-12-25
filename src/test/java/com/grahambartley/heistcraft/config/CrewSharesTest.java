package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CrewSharesTest {

  private static final CrewShares SHARES = new CrewShares(List.of(100, 75, 60, 50, 45));

  @TempDir Path world;

  @ParameterizedTest
  @CsvSource({"0,100", "1,100", "2,75", "3,60", "4,50", "5,45", "8,45"})
  @DisplayName("each crew size has its share, and five or more share the last one")
  void sharesBySize(final int crewSize, final int percent) {
    assertEquals(percent, SHARES.percentFor(crewSize));
  }

  @Test
  @DisplayName("a file's share for a bigger crew comes down to the share of a smaller one")
  void sharesNeverRise() throws IOException {
    final HeistCraftConfig config =
        ConfigFixtures.loaded(
            world,
            "heists",
            """
            {"crewShareScale": {"1": 80, "2": 40, "3": 90, "4": 10, "5": 50}}
            """);

    assertEquals(List.of(80, 40, 40, 10, 10), config.heists().crewShares().percents());
  }

  @Test
  @DisplayName("every listed size needs a share")
  void everySizeNeedsAShare() {
    assertThrows(IllegalArgumentException.class, () -> new CrewShares(List.of(100, 50)));
  }
}
