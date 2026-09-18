package com.grahambartley.moredoors.lock;

import java.util.Optional;
import java.util.UUID;

public final class PickInterruption {

  private PickInterruption() {}

  public static PickEnding of(
      final boolean holdingLockpick,
      final boolean strayed,
      final boolean pickingAllowed,
      final Optional<DoorLock> fitted,
      final UUID lockId) {
    if (!pickingAllowed) {
      return PickEnding.TAKEN_AWAY;
    }
    if (!holdingLockpick || strayed) {
      return PickEnding.ABANDONED;
    }
    return fitted.filter(lock -> lock.id().equals(lockId) && lock.locked()).isPresent()
        ? PickEnding.CARRY_ON
        : PickEnding.TAKEN_AWAY;
  }
}
