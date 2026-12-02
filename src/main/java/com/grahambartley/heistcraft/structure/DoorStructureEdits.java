package com.grahambartley.heistcraft.structure;

public final class DoorStructureEdits {

  private static boolean inProgress;

  private DoorStructureEdits() {}

  public static boolean inProgress() {
    return inProgress;
  }

  public static boolean run(final Runnable edit) {
    if (inProgress) {
      return false;
    }
    inProgress = true;
    try {
      edit.run();
    } finally {
      inProgress = false;
    }
    return true;
  }
}
