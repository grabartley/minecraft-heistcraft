package com.grahambartley.heistcraft.explosive;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BlastsTest {

  @Test
  @DisplayName("a frag blasts with power 2.5 and a sticky bomb with power 3")
  void matchesTheSpec() {
    assertEquals(2.5f, Blasts.FRAG_POWER);
    assertEquals(3.0f, Blasts.STICKY_BOMB_POWER);
  }
}
