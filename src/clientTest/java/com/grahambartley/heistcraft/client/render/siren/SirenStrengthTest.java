package com.grahambartley.heistcraft.client.render.siren;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SirenStrengthTest {

  private static final double TOLERANCE = 1.0e-9;

  @Test
  @DisplayName("strength climbs one step at a time and stops at full")
  void climbs() {
    assertEquals(SirenStrength.STEP_PER_TICK, SirenStrength.next(0.0, true), TOLERANCE);
    assertEquals(1.0, SirenStrength.next(0.995, true), TOLERANCE);
  }

  @Test
  @DisplayName("strength falls away once the alarm ends and stops at nothing")
  void falls() {
    assertEquals(1.0 - SirenStrength.STEP_PER_TICK, SirenStrength.next(1.0, false), TOLERANCE);
    assertEquals(0.0, SirenStrength.next(0.005, false), TOLERANCE);
  }
}
