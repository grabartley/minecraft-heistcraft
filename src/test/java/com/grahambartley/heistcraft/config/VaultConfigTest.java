package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultConfigTest {

  @TempDir Path world;

  @ParameterizedTest(name = "{0}, {1}, {2}")
  @CsvSource({
    "1,2,3,1,2,3",
    "10,50,100,10,50,100",
    "95,60,90,25,60,90",
    "25,25,90,25,60,90",
    "25,90,90,25,60,90",
    "3,2,1,25,60,90"
  })
  @DisplayName("a file's heat bands out of order all go back to their defaults together")
  void disorderedBandsFallBack(
      final int stirring,
      final int alarm,
      final int failsafe,
      final int keptStirring,
      final int keptAlarm,
      final int keptFailsafe)
      throws IOException {
    final VaultConfig vaults =
        ConfigFixtures.loaded(
                world,
                "vaults",
                """
                {"heatStirring": %d, "heatAlarm": %d, "heatFailsafe": %d}
                """
                    .formatted(stirring, alarm, failsafe))
            .vaults();

    assertEquals(keptStirring, vaults.heatStirring());
    assertEquals(keptAlarm, vaults.heatAlarm());
    assertEquals(keptFailsafe, vaults.heatFailsafe());
  }
}
