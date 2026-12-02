package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LockInteractionTest {

  private static final UUID ID = UUID.fromString("11111111-2222-3333-4444-555555555555");

  private static DoorLock lock(final boolean locked) {
    return new DoorLock(ID, LockMetal.IRON, locked);
  }

  @ParameterizedTest
  @CsvSource({
    "false,false,false,PASS",
    "true,false,false,REFUSED",
    "true,true,true,UNLOCKED",
    "false,true,true,LOCKED",
    "true,true,false,NO_KEY",
    "false,true,false,PASS"
  })
  @DisplayName("every row of the lock interaction table resolves to its documented outcome")
  void theInteractionTable(
      final boolean locked,
      final boolean holdingKey,
      final boolean keyFits,
      final LockOutcome expected) {
    assertEquals(expected, LockInteraction.decide(lock(locked), holdingKey, keyFits));
  }

  @Test
  @DisplayName("an unlocked door opens as usual unless the key that fits it is in hand")
  void anUnlockedDoorIsLeftAloneWithoutItsKey() {
    assertEquals(LockOutcome.PASS, LockInteraction.decide(lock(false), true, false));
    assertEquals(LockOutcome.PASS, LockInteraction.decide(lock(false), false, false));
  }

  @Test
  @DisplayName("using the fitting key turns the lock and never opens the door")
  void theFittingKeyInHandTurnsTheLock() {
    assertEquals(LockOutcome.UNLOCKED, LockInteraction.decide(lock(true), true, true));
  }

  @ParameterizedTest
  @CsvSource({"false,false", "false,true", "true,false", "true,true"})
  @DisplayName("a door carrying no lock is left entirely to the door itself")
  void noLockMeansNoOpinion(final boolean holdingKey, final boolean keyFits) {
    assertEquals(LockOutcome.PASS, LockInteraction.decide(null, holdingKey, keyFits));
  }
}
