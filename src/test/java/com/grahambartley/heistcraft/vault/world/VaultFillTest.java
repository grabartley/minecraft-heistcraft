package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultFillTest {

  @ParameterizedTest
  @CsvSource({"-64, 100, 36", "-64, 0, -64", "-64, -60, -64"})
  @DisplayName("filling stops 64 blocks down or at the bottom of the world")
  void stopsAtTheLimit(final int bottomY, final int fromY, final int lowest) {
    assertEquals(lowest, VaultFill.lowest(bottomY, fromY));
  }
}
