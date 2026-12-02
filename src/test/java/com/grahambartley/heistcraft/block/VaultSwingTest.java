package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultSwingTest {

  @ParameterizedTest
  @CsvSource({"0.0,WHEEL", "0.25,WHEEL", "0.3,BOLTS", "0.4,PAUSE", "0.5,LEAF", "1.0,LEAF"})
  @DisplayName("the swing runs wheel, bolts, pause, then leaf")
  void phasesRunInOrder(final double progress, final VaultSwing.Phase phase) {
    assertEquals(phase, VaultSwing.phaseAt(progress));
  }

  @Test
  @DisplayName("a second is twenty ticks")
  void secondsBecomeTicks() {
    assertEquals(120, VaultSwing.ticksFor(6));
  }

  @ParameterizedTest
  @CsvSource({"0.0, 0.0", "0.42, 0.0", "0.71, 0.5", "1.0, 1.0", "1.5, 1.0"})
  void turnsTheLeafOnlyOnceItHasUnbolted(final double progress, final double expected) {
    assertEquals(expected, VaultSwing.leafAt(progress), 1.0e-9);
  }
}
