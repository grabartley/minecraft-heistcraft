package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DrillBitSpinTest {

  @Test
  @DisplayName("a stopped drill rests at zero")
  void stopped() {
    assertEquals(0.0f, DrillBitSpin.degreesAt(false, 123.5));
  }

  @Test
  @DisplayName("a running drill turns with time and stays inside one turn")
  void running() {
    assertEquals(DrillBitSpin.DEGREES_PER_TICK, DrillBitSpin.degreesAt(true, 1.0));
    final float late = DrillBitSpin.degreesAt(true, 1_000_000.25);
    assertTrue(late >= 0.0f && late < 360.0f);
  }
}
