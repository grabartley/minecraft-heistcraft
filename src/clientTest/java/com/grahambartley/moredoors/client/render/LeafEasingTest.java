package com.grahambartley.moredoors.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.block.VaultSwing;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LeafEasingTest {

  private static final double TOLERANCE = 1.0e-9;

  @ParameterizedTest
  @ValueSource(doubles = {-1.0, 0.0})
  @DisplayName("smooth easing holds at nothing until it starts")
  void smoothStartsAtNothing(final double progress) {
    assertEquals(0.0, LeafEasing.smooth(progress), TOLERANCE);
  }

  @ParameterizedTest
  @ValueSource(doubles = {1.0, 2.0})
  @DisplayName("smooth easing holds at the end once it arrives")
  void smoothEndsAtTheEnd(final double progress) {
    assertEquals(1.0, LeafEasing.smooth(progress), TOLERANCE);
  }

  @Test
  @DisplayName("smooth easing starts slower than constant speed and passes through the middle")
  void smoothEasesIn() {
    assertTrue(LeafEasing.smooth(0.1) < 0.1);
    assertEquals(0.5, LeafEasing.smooth(0.5), TOLERANCE);
  }

  @Test
  @DisplayName("a vault leaf does not move until it has finished unbolting")
  void vaultWaitsForItsBolts() {
    assertEquals(0.0, LeafEasing.vault(VaultSwing.LEAF_STARTS), TOLERANCE);
    assertTrue(LeafEasing.vault(VaultSwing.LEAF_STARTS + 0.1) > 0.0);
    assertEquals(1.0, LeafEasing.vault(1.0), TOLERANCE);
  }

  @Test
  @DisplayName("a heavy leaf starts and settles slower than a smooth one")
  void heavyStartsAndSettlesSlower() {
    assertTrue(LeafEasing.heavy(0.1) < LeafEasing.smooth(0.1));
    assertTrue(LeafEasing.heavy(0.9) > LeafEasing.smooth(0.9));
    assertEquals(0.5, LeafEasing.heavy(0.5), TOLERANCE);
  }
}
