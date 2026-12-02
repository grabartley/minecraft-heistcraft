package com.grahambartley.heistcraft.lock.pick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PickInterruptionTest {

  @Test
  @DisplayName("a player stood still with the pick in hand on the same locked door carries on")
  void anUndisturbedAttemptCarriesOn() {
    assertEquals(PickEnding.CARRY_ON, PickInterruption.of(true, false, true, true));
  }

  @ParameterizedTest
  @CsvSource({"false,false", "true,true", "false,true"})
  @DisplayName("putting the pick away or walking off is the player abandoning the attempt")
  void thePlayerLettingGoIsAbandonment(final boolean holdingLockpick, final boolean strayed) {
    assertEquals(PickEnding.ABANDONED, PickInterruption.of(holdingLockpick, strayed, true, true));
  }

  @Test
  @DisplayName("the lock the attempt began against going away takes it out of the player's hands")
  void theLockGoingAwayIsOutOfThePlayersHands() {
    assertEquals(PickEnding.TAKEN_AWAY, PickInterruption.of(true, false, true, false));
  }

  @ParameterizedTest
  @CsvSource({"true,false,true", "false,false,true", "true,true,false", "false,true,false"})
  @DisplayName("picking switched off mid-attempt ends it without blaming the player")
  void switchingPickingOffIsOutOfThePlayersHands(
      final boolean holdingLockpick, final boolean strayed, final boolean lockStillThere) {
    assertEquals(
        PickEnding.TAKEN_AWAY,
        PickInterruption.of(holdingLockpick, strayed, false, lockStillThere));
  }
}
