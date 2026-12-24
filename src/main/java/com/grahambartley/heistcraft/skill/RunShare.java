package com.grahambartley.heistcraft.skill;

public final class RunShare {

  private static final double UNFINISHED = 0.25;

  private RunShare() {}

  public static int due(final int full, final boolean succeeded, final int alreadyPaid) {
    final int target = succeeded ? full : (int) Math.round(full * UNFINISHED);
    return Math.max(0, target - alreadyPaid);
  }
}
