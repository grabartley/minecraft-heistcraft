package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
  @DisplayName("hatches run from one to five blocks and split by default")
  void documentedSizes() {
    assertEquals(1, HatchConfig.DEFAULT.minHatchSize());
    assertEquals(5, HatchConfig.DEFAULT.maxHatchSize());
    assertTrue(HatchConfig.DEFAULT.splitWideHatches());
  }

  @Test
  @DisplayName("sizes out of range are clamped")
  void clampsSizes() {
    final HatchConfig clamped = new HatchConfig(9, 0, true, true);

    assertEquals(1, clamped.maxHatchSize());
    assertEquals(1, clamped.minHatchSize());
  }

  @Test
  @DisplayName("the smallest hatch cannot pass the largest")
  void flagsCrossedBounds() {
    assertTrue(HatchConfig.violationOf(6, 5).isPresent());
    assertTrue(HatchConfig.violationOf(5, 5).isEmpty());
  }

  @Test
  @DisplayName("the setting can be turned off")
  void changesTheSetting() {
    assertFalse(HatchConfig.DEFAULT.withTrapdoorLocksEnabled(false).trapdoorLocksEnabled());
  }
}
