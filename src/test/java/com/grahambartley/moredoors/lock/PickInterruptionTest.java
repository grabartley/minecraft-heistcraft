package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PickInterruptionTest {

  private static final UUID LOCK = UUID.fromString("11111111-2222-3333-4444-555555555555");
  private static final UUID OTHER_LOCK = UUID.fromString("66666666-7777-8888-9999-aaaaaaaaaaaa");

  private static Optional<DoorLock> fitted(final UUID id, final boolean locked) {
    return Optional.of(new DoorLock(id, LockMetal.IRON, locked));
  }

  @Test
  @DisplayName("a player stood still with the pick in hand on the same locked door carries on")
  void anUndisturbedAttemptCarriesOn() {
    assertEquals(
        PickEnding.CARRY_ON, PickInterruption.of(true, false, true, fitted(LOCK, true), LOCK));
  }

  @ParameterizedTest
  @CsvSource({"false,false", "true,true", "false,true"})
  @DisplayName("putting the pick away or walking off is the player abandoning the attempt")
  void thePlayerLettingGoIsAbandonment(final boolean holdingLockpick, final boolean strayed) {
    assertEquals(
        PickEnding.ABANDONED,
        PickInterruption.of(holdingLockpick, strayed, true, fitted(LOCK, true), LOCK));
  }

  @Test
  @DisplayName("breaking the door out from under the attempt takes it away from the player")
  void theLockGoingAwayIsOutOfThePlayersHands() {
    assertEquals(
        PickEnding.TAKEN_AWAY, PickInterruption.of(true, false, true, Optional.empty(), LOCK));
  }

  @Test
  @DisplayName("somebody unlocking the door first takes the attempt away from the player")
  void theDoorBeingUnlockedIsOutOfThePlayersHands() {
    assertEquals(
        PickEnding.TAKEN_AWAY, PickInterruption.of(true, false, true, fitted(LOCK, false), LOCK));
  }

  @Test
  @DisplayName("a different lock landing on the door takes the attempt away from the player")
  void aDifferentLockIsOutOfThePlayersHands() {
    assertEquals(
        PickEnding.TAKEN_AWAY,
        PickInterruption.of(true, false, true, fitted(OTHER_LOCK, true), LOCK));
  }

  @ParameterizedTest
  @CsvSource({"true,false", "false,false", "true,true", "false,true"})
  @DisplayName("picking switched off mid-attempt ends it without blaming the player")
  void switchingPickingOffIsOutOfThePlayersHands(
      final boolean holdingLockpick, final boolean strayed) {
    assertEquals(
        PickEnding.TAKEN_AWAY,
        PickInterruption.of(holdingLockpick, strayed, false, fitted(LOCK, true), LOCK));
  }
}
