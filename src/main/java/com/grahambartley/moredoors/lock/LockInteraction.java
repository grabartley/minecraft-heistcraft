package com.grahambartley.moredoors.lock;

public final class LockInteraction {

  private LockInteraction() {}

  public static LockOutcome decide(
      final DoorLock lock, final boolean sneaking, final boolean hasMatchingKey) {
    if (lock == null) {
      return LockOutcome.PASS;
    }
    if (!sneaking) {
      return lock.locked() ? LockOutcome.REFUSED : LockOutcome.PASS;
    }
    if (!hasMatchingKey) {
      return lock.locked() ? LockOutcome.NO_KEY : LockOutcome.PASS;
    }
    return lock.locked() ? LockOutcome.UNLOCKED : LockOutcome.LOCKED;
  }
}
