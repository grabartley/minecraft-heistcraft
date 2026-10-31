package com.grahambartley.moredoors.config;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HatchConfigTest {

  @Test
  @DisplayName("locks fit trapdoors by default")
  void documentedDefaults() {
    assertTrue(HatchConfig.DEFAULT.trapdoorLocksEnabled());
  }

  @Test
  @DisplayName("the setting can be turned off")
  void changesTheSetting() {
    assertFalse(HatchConfig.DEFAULT.withTrapdoorLocksEnabled(false).trapdoorLocksEnabled());
  }
}
