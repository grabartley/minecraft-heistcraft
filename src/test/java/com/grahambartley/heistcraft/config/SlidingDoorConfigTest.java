package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SlidingDoorConfigTest {

  @ParameterizedTest(name = "sliding {0}, automatic {1}")
  @CsvSource({
    "true, true, true",
    "true, false, false",
    "false, true, false",
    "false, false, false"
  })
  @DisplayName("automatic doors open on approach only while sliding and automatic opening are on")
  void automaticDoorsNeedBothSwitches(
      final boolean sliding, final boolean automatic, final boolean opens) {
    assertEquals(
        opens,
        new SlidingDoorConfig(sliding, new AutomaticDoorConfig(automatic, 3))
            .opensAutomaticDoorsOnApproach());
  }
}
