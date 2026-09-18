package com.grahambartley.moredoors.lock;

import java.util.Optional;
import java.util.UUID;

public final class PickInterruption {

  private PickInterruption() {}

  public static boolean interrupted(
      final boolean holdingLockpick,
      final Optional<DoorLock> fitted,
      final UUID lockId,
      final boolean strayed) {
    return !holdingLockpick
        || strayed
        || fitted.filter(lock -> lock.id().equals(lockId) && lock.locked()).isEmpty();
  }
}
