package com.grahambartley.heistcraft.vault.deed;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class DeedConfirmationsTest {

  private static final UUID FIRST = new UUID(1L, 1L);
  private static final UUID SECOND = new UUID(2L, 2L);

  @Test
  void aSecondUseConfirmsInsideTheWindowOnTheSameVault() {
    final DeedConfirmations confirmations = new DeedConfirmations();
    confirmations.ask(FIRST, 5L, 100L);
    assertTrue(confirmations.isConfirming(FIRST, 5L, 100L + DeedConfirmations.WINDOW_TICKS));
    assertFalse(confirmations.isConfirming(FIRST, 5L, 101L + DeedConfirmations.WINDOW_TICKS));
    assertFalse(confirmations.isConfirming(FIRST, 6L, 100L));
  }

  @Test
  void oneAskConfirmsOnlyThatPlayer() {
    final DeedConfirmations confirmations = new DeedConfirmations();
    confirmations.ask(FIRST, 5L, 100L);
    assertFalse(confirmations.isConfirming(SECOND, 5L, 100L));
  }
}
