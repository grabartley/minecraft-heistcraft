package com.grahambartley.heistcraft.explosive;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GrenadeBurstsTest {

  @Test
  @DisplayName("shrapnel deals 4 damage to creatures within 5 blocks")
  void matchesTheSpec() {
    assertEquals(4.0f, GrenadeBursts.SHRAPNEL_DAMAGE);
    assertEquals(5.0, GrenadeBursts.SHRAPNEL_RADIUS);
  }
}
