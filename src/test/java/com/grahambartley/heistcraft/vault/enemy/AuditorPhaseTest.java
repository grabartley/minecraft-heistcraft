package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AuditorPhaseTest {

  @ParameterizedTest
  @CsvSource({
    "1.0,READING",
    "0.67,READING",
    "0.66,PENALTIES",
    "0.34,PENALTIES",
    "0.33,FORECLOSURE",
    "0.0,FORECLOSURE"
  })
  void followsHealth(final double fraction, final AuditorPhase expected) {
    assertEquals(expected, AuditorPhase.of(fraction));
  }

  @Test
  void eachPhaseLeviesFasterAndWider() {
    assertTrue(
        AuditorPhase.READING.levyEveryTicks() > AuditorPhase.PENALTIES.levyEveryTicks()
            && AuditorPhase.PENALTIES.levyEveryTicks() > AuditorPhase.FORECLOSURE.levyEveryTicks());
    assertTrue(
        AuditorPhase.READING.levyLines() < AuditorPhase.PENALTIES.levyLines()
            && AuditorPhase.PENALTIES.levyLines() < AuditorPhase.FORECLOSURE.levyLines());
  }
}
