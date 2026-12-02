package com.grahambartley.heistcraft.lock.pick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.lock.LockOutcome;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class PickDecisionTest {

  private static final UUID LOCK = UUID.fromString("11111111-2222-3333-4444-555555555555");

  private static DoorLock locked(final LockMetal metal) {
    return new DoorLock(LOCK, metal, true);
  }

  @ParameterizedTest
  @EnumSource(
      value = LockMetal.class,
      names = {"GOLD", "COPPER", "IRON", "DIAMOND"})
  @DisplayName("a lockpick against a locked door of a pickable metal starts an attempt")
  void aPickableMetalStartsAnAttempt(final LockMetal metal) {
    assertEquals(LockOutcome.PICKING, PickDecision.decide(true, locked(metal), true));
  }

  @Test
  @DisplayName("netherite is refused outright rather than running a timer that cannot finish")
  void netheriteIsRefusedOutright() {
    assertEquals(
        LockOutcome.PICK_UNPICKABLE, PickDecision.decide(true, locked(LockMetal.NETHERITE), true));
  }

  @ParameterizedTest
  @EnumSource(LockMetal.class)
  @DisplayName("an unlocked door has nothing to pick, whatever its metal")
  void anUnlockedDoorHasNothingToPick(final LockMetal metal) {
    assertEquals(
        LockOutcome.PASS, PickDecision.decide(true, new DoorLock(LOCK, metal, false), true));
  }

  @ParameterizedTest
  @EnumSource(LockMetal.class)
  @DisplayName("with lockpicking switched off a pick does nothing, netherite included")
  void switchedOffAPickDoesNothing(final LockMetal metal) {
    assertEquals(LockOutcome.PASS, PickDecision.decide(true, locked(metal), false));
  }

  @ParameterizedTest
  @EnumSource(LockMetal.class)
  @DisplayName("holding anything but a lockpick is left alone")
  void holdingSomethingElseIsLeftAlone(final LockMetal metal) {
    assertEquals(LockOutcome.PASS, PickDecision.decide(false, locked(metal), true));
  }

  @Test
  @DisplayName("a door with no lock on it is left alone")
  void aDoorWithNoLockIsLeftAlone() {
    assertEquals(LockOutcome.PASS, PickDecision.decide(true, null, true));
  }
}
