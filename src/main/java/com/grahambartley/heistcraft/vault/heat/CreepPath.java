package com.grahambartley.heistcraft.vault.heat;

public final class CreepPath {

  private CreepPath() {}

  public static int[] stepToward(final int fromX, final int fromZ, final int toX, final int toZ) {
    final int acrossX = toX - fromX;
    final int acrossZ = toZ - fromZ;
    return Math.abs(acrossX) >= Math.abs(acrossZ)
        ? new int[] {fromX + Integer.signum(acrossX), fromZ}
        : new int[] {fromX, fromZ + Integer.signum(acrossZ)};
  }
}
