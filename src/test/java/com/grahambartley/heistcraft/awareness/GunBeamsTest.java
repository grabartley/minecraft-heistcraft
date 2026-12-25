package com.grahambartley.heistcraft.awareness;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GunBeamsTest {

  @Test
  @DisplayName("a flashlight blinds a guard within 8 blocks for a second")
  void blinding() {
    assertEquals(8.0, GunBeams.BLINDS_WITHIN);
    assertEquals(20, GunBeams.BLIND_TICKS);
  }
}
