package com.grahambartley.moredoors.lock.pick;

import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.LockOutcome;

public final class PickDecision {

  private PickDecision() {}

  public static LockOutcome decide(
      final boolean holdingLockpick, final DoorLock lock, final boolean pickingEnabled) {
    if (!holdingLockpick || lock == null || !lock.locked() || !pickingEnabled) {
      return LockOutcome.PASS;
    }
    return PickTiers.isPickable(lock.metal()) ? LockOutcome.PICKING : LockOutcome.PICK_UNPICKABLE;
  }
}
