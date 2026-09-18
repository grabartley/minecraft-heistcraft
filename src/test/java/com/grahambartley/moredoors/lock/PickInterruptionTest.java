package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PickInterruptionTest {

  private static final UUID LOCK = UUID.fromString("11111111-2222-3333-4444-555555555555");
  private static final UUID OTHER_LOCK = UUID.fromString("66666666-7777-8888-9999-aaaaaaaaaaaa");

  private static Optional<DoorLock> fitted(final UUID id, final boolean locked) {
    return Optional.of(new DoorLock(id, LockMetal.IRON, locked));
  }

  @Test
  @DisplayName("a player stood still with the pick in hand on the same locked door carries on")
  void anUndisturbedAttemptCarriesOn() {
    assertFalse(PickInterruption.interrupted(true, fitted(LOCK, true), LOCK, false));
  }

  @Test
  @DisplayName("putting the pick away ends the attempt")
  void switchingItemsEndsTheAttempt() {
    assertTrue(PickInterruption.interrupted(false, fitted(LOCK, true), LOCK, false));
  }

  @Test
  @DisplayName("walking away from the door ends the attempt")
  void strayingEndsTheAttempt() {
    assertTrue(PickInterruption.interrupted(true, fitted(LOCK, true), LOCK, true));
  }

  @Test
  @DisplayName("breaking the door out from under the attempt ends it")
  void theLockGoingAwayEndsTheAttempt() {
    assertTrue(PickInterruption.interrupted(true, Optional.empty(), LOCK, false));
  }

  @Test
  @DisplayName("somebody unlocking the door first ends the attempt")
  void theDoorBeingUnlockedEndsTheAttempt() {
    assertTrue(PickInterruption.interrupted(true, fitted(LOCK, false), LOCK, false));
  }

  @Test
  @DisplayName("a different lock landing on the door ends the attempt against the old one")
  void aDifferentLockEndsTheAttempt() {
    assertTrue(PickInterruption.interrupted(true, fitted(OTHER_LOCK, true), LOCK, false));
  }
}
