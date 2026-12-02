package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FenceConfigTest {

  @Test
  @DisplayName("the defaults are the ones the PRD states")
  void defaults() {
    assertTrue(FenceConfig.DEFAULT.fenceEnabled());
    assertEquals(33, FenceConfig.DEFAULT.hideoutChance());
    assertEquals(100, FenceConfig.DEFAULT.fencePriceScale());
    assertTrue(FenceConfig.DEFAULT.stolenOnly());
  }

  @ParameterizedTest
  @CsvSource({"-1,0", "50,50", "101,100"})
  @DisplayName("the hideout chance is a percentage")
  void chanceIsHeld(final int given, final int kept) {
    assertEquals(kept, FenceConfig.DEFAULT.withHideoutChance(given).hideoutChance());
  }

  @ParameterizedTest
  @CsvSource({"1,25", "200,200", "900,400"})
  @DisplayName("the price scale is held to its bounds")
  void scaleIsHeld(final int given, final int kept) {
    assertEquals(kept, FenceConfig.DEFAULT.withFencePriceScale(given).fencePriceScale());
  }

  @Test
  @DisplayName("stolen goods spend anywhere with either setting off")
  void eitherOffFreesTheMoney() {
    assertTrue(FenceConfig.DEFAULT.refusesStolenElsewhere());
    assertFalse(FenceConfig.DEFAULT.withStolenOnly(false).refusesStolenElsewhere());
    assertFalse(FenceConfig.DEFAULT.withFenceEnabled(false).refusesStolenElsewhere());
  }
}
