package com.grahambartley.moredoors.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SlidingDoorConfigTest {

  @Test
  @DisplayName("sliding doors are on by default")
  void documentedDefaults() {
    assertTrue(SlidingDoorConfig.DEFAULT.slidingDoorsEnabled());
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  @DisplayName("the configured value is kept as given")
  void valueIsKept(final boolean enabled) {
    assertEquals(enabled, new SlidingDoorConfig(enabled).slidingDoorsEnabled());
  }
}
