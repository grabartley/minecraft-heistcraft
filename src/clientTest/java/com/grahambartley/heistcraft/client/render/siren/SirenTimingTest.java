package com.grahambartley.heistcraft.client.render.siren;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SirenTimingTest {

  private static final double TOLERANCE = 1.0e-9;

  @ParameterizedTest
  @CsvSource({"0,0", "10,60", "60,0", "1000,240"})
  @DisplayName("every lamp reads its angle from world time alone")
  void beamsTurnWithWorldTime(final double ticks, final double degrees) {
    assertEquals(degrees, SirenTiming.beamDegrees(ticks), TOLERANCE);
  }

  @ParameterizedTest
  @CsvSource({"0,0", "20,1", "40,0", "60,1"})
  @DisplayName("the room pulse rises and falls over its period")
  void pulseRisesAndFalls(final double ticks, final double level) {
    assertEquals(level, SirenTiming.pulse(ticks), TOLERANCE);
  }

  @Test
  @DisplayName("nothing flashes faster than three times a second")
  void neverTooFast() {
    final double ticksPerSweep = 180.0 / SirenTiming.DEGREES_PER_TICK;
    assertTrue(20.0 / ticksPerSweep <= 3.0);
    assertTrue(20.0 / SirenTiming.PULSE_TICKS <= 3.0);
  }
}
