package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class SlidingDoorConfigTest {

  @Test
  @DisplayName("sliding doors are on by default")
  void documentedDefaults() {
    assertTrue(SlidingDoorConfig.DEFAULT.slidingDoorsEnabled());
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  @DisplayName("the enabled switch is kept as given")
  void enabledIsKept(final boolean enabled) {
    assertEquals(enabled, new SlidingDoorConfig(enabled).slidingDoorsEnabled());
  }

  @Test
  @DisplayName("the enabled wither changes only the enabled switch")
  void enabledWitherChangesOnlyItsOwnValue() {
    final AutomaticDoorConfig automatic = new AutomaticDoorConfig(false, 6);

    assertEquals(
        new SlidingDoorConfig(false, automatic),
        new SlidingDoorConfig(true, automatic).withSlidingDoorsEnabled(false));
  }

  @Test
  @DisplayName("automatic doors open on approach by default")
  void automaticDoorsOpenOnApproachByDefault() {
    assertEquals(AutomaticDoorConfig.DEFAULT, SlidingDoorConfig.DEFAULT.automatic());
    assertTrue(SlidingDoorConfig.DEFAULT.opensAutomaticDoorsOnApproach());
  }

  @ParameterizedTest(name = "sliding {0}, automatic {1}")
  @CsvSource({
    "true, true, true",
    "true, false, false",
    "false, true, false",
    "false, false, false"
  })
  @DisplayName(
      "automatic doors open on approach only while both sliding and automatic opening are on")
  void automaticDoorsNeedBothSwitches(
      final boolean sliding, final boolean automatic, final boolean opens) {
    assertEquals(
        opens,
        new SlidingDoorConfig(sliding, AutomaticDoorConfig.DEFAULT.withEnabled(automatic))
            .opensAutomaticDoorsOnApproach());
  }

  @Test
  @DisplayName("changing the automatic options keeps the enabled switch")
  void automaticWitherKeepsTheEnabledSwitch() {
    final SlidingDoorConfig start = new SlidingDoorConfig(false, new AutomaticDoorConfig(false, 6));

    assertEquals(
        new SlidingDoorConfig(false, AutomaticDoorConfig.DEFAULT),
        start.withAutomatic(AutomaticDoorConfig.DEFAULT));
  }

  @Test
  @DisplayName("missing automatic options fall back to their defaults")
  void missingAutomaticOptionsFallBack() {
    assertEquals(AutomaticDoorConfig.DEFAULT, new SlidingDoorConfig(true, null).automatic());
  }
}
