package com.grahambartley.heistcraft.lock;

import com.grahambartley.heistcraft.attachment.DoorRemovalCause;

public final class LockRemoval {

  private LockRemoval() {}

  public static boolean dropsItem(
      final DoorRemovalCause cause,
      final boolean brokenByCreativePlayer,
      final boolean dropOnBreak,
      final boolean locked) {
    if (cause == DoorRemovalCause.MOVED || brokenByCreativePlayer) {
      return false;
    }
    return dropOnBreak || !locked;
  }
}
