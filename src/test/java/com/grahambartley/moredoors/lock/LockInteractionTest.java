package com.grahambartley.moredoors.lock;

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
    "false,false,true,PASS",
    "true,false,false,REFUSED",
    "true,false,true,REFUSED",
    "true,true,true,UNLOCKED",
    "false,true,true,LOCKED",
    "true,true,false,NO_KEY",
    "false,true,false,PASS"
  })
  @DisplayName("every row of the lock interaction table resolves to its documented outcome")
  void theInteractionTable(
      final boolean locked,
      final boolean sneaking,
      final boolean hasKey,
      final LockOutcome expected) {
    assertEquals(expected, LockInteraction.decide(lock(locked), sneaking, hasKey));
  }

  @Test
  @DisplayName("a door left unlocked is nobody's business but the door's, key or no key")
  void anUnlockedDoorIsLeftAloneWithoutAKey() {
    assertEquals(LockOutcome.PASS, LockInteraction.decide(lock(false), true, false));
    assertEquals(LockOutcome.PASS, LockInteraction.decide(lock(false), false, false));
  }

  @Test
  @DisplayName("holding the matching key never opens a locked door on its own")
  void holdingTheKeyStillRattlesALockedDoor() {
    assertEquals(LockOutcome.REFUSED, LockInteraction.decide(lock(true), false, true));
  }

  @ParameterizedTest
  @CsvSource({"false,false", "false,true", "true,false", "true,true"})
  @DisplayName("a door carrying no lock is left entirely to the door itself")
  void noLockMeansNoOpinion(final boolean sneaking, final boolean hasKey) {
    assertEquals(LockOutcome.PASS, LockInteraction.decide(null, sneaking, hasKey));
  }
}
