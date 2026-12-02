package com.grahambartley.heistcraft.lock.pick;

public final class PickInterruption {

  private PickInterruption() {}

  public static PickEnding of(
      final boolean holdingLockpick,
      final boolean strayed,
      final boolean pickingAllowed,
      final boolean lockStillThere) {
    if (!pickingAllowed) {
      return PickEnding.TAKEN_AWAY;
    }
    if (!holdingLockpick || strayed) {
      return PickEnding.ABANDONED;
    }
    return lockStillThere ? PickEnding.CARRY_ON : PickEnding.TAKEN_AWAY;
  }
}
