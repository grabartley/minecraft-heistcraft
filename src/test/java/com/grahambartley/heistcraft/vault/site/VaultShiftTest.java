package com.grahambartley.heistcraft.vault.site;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class VaultShiftTest {

  @Test
  @DisplayName("each counter moves on its own")
  void countersAreIndependent() {
    assertEquals(new VaultShift(1L, 0L), VaultShift.FIRST.nextArming());
    assertEquals(new VaultShift(0L, 1L), VaultShift.FIRST.nextAlarm());
    assertEquals(new VaultShift(1L, 1L), VaultShift.FIRST.nextArming().nextAlarm());
  }
}
