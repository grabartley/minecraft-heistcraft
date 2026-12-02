package com.grahambartley.heistcraft.lock;

public final class LockInteraction {

  private LockInteraction() {}

  public static LockOutcome decide(
      final DoorLock lock, final boolean holdingKey, final boolean keyFits) {
    if (lock == null) {
      return LockOutcome.PASS;
    }
    if (!holdingKey) {
      return lock.locked() ? LockOutcome.REFUSED : LockOutcome.PASS;
    }
    if (!keyFits) {
      return lock.locked() ? LockOutcome.NO_KEY : LockOutcome.PASS;
    }
    return lock.locked() ? LockOutcome.UNLOCKED : LockOutcome.LOCKED;
  }
}
