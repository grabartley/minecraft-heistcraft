package com.grahambartley.moredoors.lock;

import java.util.UUID;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public record PickAttempt(
    UUID lockId, BlockPos anchor, Vec3d origin, int totalTicks, int elapsedTicks) {

  private static final int PERCENT = 100;

  public PickAttempt {
    if (lockId == null || anchor == null || origin == null) {
      throw new IllegalArgumentException(
          "A pick attempt needs a lock, a door, and a player stood" + " somewhere");
    }
    if (totalTicks < 1) {
      throw new IllegalArgumentException("A pick attempt cannot be shorter than a tick");
    }
    elapsedTicks = Math.clamp((long) elapsedTicks, 0, totalTicks);
  }

  public static PickAttempt starting(
      final UUID lockId, final BlockPos anchor, final Vec3d origin, final int totalTicks) {
    return new PickAttempt(lockId, anchor, origin, totalTicks, 0);
  }

  public PickAttempt advanced() {
    return new PickAttempt(lockId, anchor, origin, totalTicks, elapsedTicks + 1);
  }

  public boolean isComplete() {
    return elapsedTicks >= totalTicks;
  }

  public int percent() {
    return elapsedTicks * PERCENT / totalTicks;
  }

  public boolean strayedFrom(final Vec3d where, final double allowance) {
    return where == null || origin.squaredDistanceTo(where) > allowance * allowance;
  }
}
