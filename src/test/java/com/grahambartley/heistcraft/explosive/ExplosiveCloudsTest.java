package com.grahambartley.heistcraft.explosive;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ExplosiveCloudsTest {

  @Test
  @DisplayName("sleep gas sleeps mobs for a minute and blinds and slows players for five seconds")
  void matchesTheSpec() {
    assertEquals(1200, ExplosiveClouds.SLEEP_TICKS);
    assertEquals(100, ExplosiveClouds.GAS_EFFECT_TICKS);
    assertEquals(3, ExplosiveClouds.SLOWNESS_IV);
  }
}
