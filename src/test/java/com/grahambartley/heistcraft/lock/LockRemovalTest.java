package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.grahambartley.heistcraft.attachment.DoorRemovalCause;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class LockRemovalTest {

  @ParameterizedTest
  @CsvSource({"BROKEN,true", "REPLACED,true", "MOVED,false"})
  @DisplayName("a lock is recovered from every removal except a piston carrying its door away")
  void recoveredFromRealRemovals(final DoorRemovalCause cause, final boolean expected) {
    assertEquals(expected, LockRemoval.dropsItem(cause, false, true, false));
  }

  @ParameterizedTest
  @EnumSource(DoorRemovalCause.class)
  @DisplayName("breaking a door in creative drops nothing, exactly as vanilla does")
  void creativeBreakingDropsNothing(final DoorRemovalCause cause) {
    assertFalse(LockRemoval.dropsItem(cause, true, true, false));
    assertFalse(LockRemoval.dropsItem(cause, true, true, true));
  }

  @Test
  @DisplayName("with dropping switched off, breaking a locked door destroys its lock")
  void destroysALockedLockWhenConfigured() {
    assertFalse(LockRemoval.dropsItem(DoorRemovalCause.BROKEN, false, false, true));
  }

  @Test
  @DisplayName("with dropping switched off, an unlocked lock still comes back")
  void keepsAnUnlockedLockWhenConfigured() {
    assertEquals(true, LockRemoval.dropsItem(DoorRemovalCause.BROKEN, false, false, false));
  }
}
