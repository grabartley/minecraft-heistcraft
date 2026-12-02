package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AutomaticDoorConfigTest {

  @Test
  @DisplayName("automatic doors open for a player three blocks out by default")
  void documentedDefaults() {
    assertTrue(AutomaticDoorConfig.DEFAULT.enabled());
    assertEquals(3, AutomaticDoorConfig.DEFAULT.detectionDistance());
  }

  @ParameterizedTest(name = "{0} becomes {1}")
  @CsvSource({"-4, 1", "0, 1", "1, 1", "5, 5", "8, 8", "9, 8", "100, 8"})
  @DisplayName("the detection distance is held between one and eight blocks")
  void theDistanceIsClamped(final int given, final int kept) {
    assertEquals(kept, new AutomaticDoorConfig(true, given).detectionDistance());
  }

  @Test
  @DisplayName("each change replaces only its own value")
  void eachChangeReplacesOnlyItsOwnValue() {
    final AutomaticDoorConfig start = new AutomaticDoorConfig(true, 4);

    assertEquals(new AutomaticDoorConfig(false, 4), start.withEnabled(false));
    assertEquals(new AutomaticDoorConfig(true, 7), start.withDetectionDistance(7));
  }
}
