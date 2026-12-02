package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.block.VaultSwing;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultMechanismTest {

  private static final double TOLERANCE = 1.0e-6;

  @Test
  @DisplayName("the wheel rests at the start and finishes its turns before the leaf moves")
  void theWheelTurnsWhileTheLeafWaits() {
    assertEquals(0.0f, VaultMechanism.wheelDegreesAt(0.0), TOLERANCE);
    assertEquals(
        VaultMechanism.WHEEL_TURNS_DEGREES,
        VaultMechanism.wheelDegreesAt(VaultSwing.WHEEL_ENDS),
        TOLERANCE);
    assertEquals(VaultMechanism.WHEEL_TURNS_DEGREES, VaultMechanism.wheelDegreesAt(1.0), TOLERANCE);
  }

  @Test
  @DisplayName("the bolts stay home until the wheel stops, and are drawn before the leaf moves")
  void theBoltsDrawBeforeTheLeafMoves() {
    assertEquals(0.0, VaultMechanism.boltDrawnAt(VaultSwing.WHEEL_ENDS), TOLERANCE);
    assertEquals(
        VaultMechanism.BOLT_TRAVEL, VaultMechanism.boltDrawnAt(VaultSwing.BOLTS_END), TOLERANCE);
  }

  @ParameterizedTest
  @CsvSource({"1,2,1.0", "2,5,1.5", "5,5,3.0", "5,2,1.5"})
  @DisplayName("the wheel grows with the smaller side of its leaf")
  void theWheelGrowsWithItsLeaf(final int width, final int height, final float scale) {
    assertEquals(scale, VaultMechanism.wheelScale(width, height), TOLERANCE);
  }
}
