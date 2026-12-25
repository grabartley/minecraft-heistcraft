package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GunConfigTest {

  @ParameterizedTest
  @CsvSource({"100, 6.0, 6.0", "50, 6.0, 3.0", "10, 18.0, 1.8", "250, 2.5, 6.25", "500, 8.0, 40.0"})
  @DisplayName("gun damage scales a blow by its percentage")
  void scales(final int percent, final double blow, final double dealt) {
    assertEquals(dealt, new GunConfig(percent, true, false).scaled(blow), 1.0E-9);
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
    assertEquals(breaks, new GunConfig(100, outside, inside).explosivesBreak(warded));
  }
}
