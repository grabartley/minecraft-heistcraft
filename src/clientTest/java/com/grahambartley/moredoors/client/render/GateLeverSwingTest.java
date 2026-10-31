package com.grahambartley.moredoors.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GateLeverSwingTest {

  private static final float DELTA = 0.001f;

  @ParameterizedTest(name = "raised {0}, {1} ticks")
  @CsvSource({
    "true,0,-32",
    "true,3,0",
    "true,6,32",
    "true,1000000,32",
    "false,0,32",
    "false,3,0",
    "false,6,-32"
  })
  @DisplayName("the handle throws from one side to the other")
  void throwsAcross(final boolean raised, final double ticks, final float expected) {
    assertEquals(expected, GateLeverSwing.tiltDegrees(raised, ticks), DELTA);
  }

  @Test
  @DisplayName("the handle never overshoots while moving")
  void staysInside() {
    for (double tick = 0.0; tick < GateLeverSwing.PULL_TICKS; tick += 0.25) {
      assertTrue(Math.abs(GateLeverSwing.tiltDegrees(true, tick)) <= GateLeverSwing.THROW_DEGREES);
    }
  }
}
