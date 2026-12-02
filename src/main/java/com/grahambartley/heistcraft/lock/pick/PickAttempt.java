package com.grahambartley.heistcraft.lock.pick;

import java.util.UUID;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public record PickAttempt(
    UUID lockId,
    RegistryKey<World> world,
    BlockPos anchor,
    Vec3d origin,
    int totalTicks,
    int elapsedTicks) {

  private static final int PERCENT = 100;

  public PickAttempt {
    if (lockId == null || world == null || anchor == null || origin == null) {
      throw new IllegalArgumentException(
          "A pick attempt needs a lock, a world, a door, and a player");
    }
    if (totalTicks < 1) {
      throw new IllegalArgumentException("A pick attempt cannot be shorter than a tick");
    }
    elapsedTicks = Math.clamp((long) elapsedTicks, 0, totalTicks);
  }

  public static PickAttempt starting(
      final UUID lockId,
      final RegistryKey<World> world,
      final BlockPos anchor,
      final Vec3d origin,
      final int totalTicks) {
    return new PickAttempt(lockId, world, anchor, origin, totalTicks, 0);
  }

  public boolean isIn(final ServerWorld candidate) {
    return candidate != null && world.equals(candidate.getRegistryKey());
  }

  public PickAttempt advanced() {
    return new PickAttempt(lockId, world, anchor, origin, totalTicks, elapsedTicks + 1);
  }

  public boolean isComplete() {
    return elapsedTicks >= totalTicks;
  }

  public int percent() {
    return (int) ((long) elapsedTicks * PERCENT / totalTicks);
  }

  public boolean strayedFrom(final Vec3d where, final double allowance) {
    return where == null || origin.squaredDistanceTo(where) > allowance * allowance;
  }
}
