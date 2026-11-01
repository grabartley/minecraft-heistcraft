package com.grahambartley.moredoors.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ClerkPatienceTest {

  private static int ticksUntilCall(final ClerkPatience patience) {
    int ticks = 1;
    while (!patience.tick(true, false)) {
      ticks++;
    }
    return ticks;
  }

  @Test
  void callsOnceIgnoredForLongEnough() {
    assertEquals(ClerkPatience.IGNORED_TICKS, ticksUntilCall(new ClerkPatience()));
  }

  @Test
  void aCallStartsTheWaitAgain() {
    final ClerkPatience patience = new ClerkPatience();
    ticksUntilCall(patience);
    assertEquals(ClerkPatience.IGNORED_TICKS, ticksUntilCall(patience));
  }

  @Test
  void beingHurtStartsTheWaitAgain() {
    final ClerkPatience patience = new ClerkPatience();
    for (int tick = 1; tick < ClerkPatience.IGNORED_TICKS; tick++) {
      assertFalse(patience.tick(true, false));
    }
    assertFalse(patience.tick(true, true));
    assertFalse(patience.tick(true, false));
  }

  @Test
  void nobodyNearbyStartsTheWaitAgain() {
    final ClerkPatience patience = new ClerkPatience();
    for (int tick = 1; tick < ClerkPatience.IGNORED_TICKS; tick++) {
      patience.tick(true, false);
    }
    assertFalse(patience.tick(false, false));
    assertEquals(ClerkPatience.IGNORED_TICKS, ticksUntilCall(patience));
    assertTrue(ClerkPatience.IGNORED_TICKS > 1);
  }
}
