package com.grahambartley.moredoors.attachment;

public enum DoorRemovalCause {
  BROKEN,
  REPLACED,
  MOVED;

  public static DoorRemovalCause of(final boolean moved, final boolean replacedByAir) {
    if (moved) {
      return MOVED;
    }
    return replacedByAir ? BROKEN : REPLACED;
  }
}
