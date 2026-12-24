package com.grahambartley.heistcraft.hearing;

import net.minecraft.util.math.BlockPos;

public record HeardNoise(BlockPos pos, long tick, boolean gunshot) {

  public static HeardNoise noise(final BlockPos pos, final long tick) {
    return new HeardNoise(pos.toImmutable(), tick, false);
  }

  public static HeardNoise gunshot(final BlockPos pos, final long tick) {
    return new HeardNoise(pos.toImmutable(), tick, true);
  }

  public boolean isGunshotWithin(final long now, final int ticks) {
    return gunshot && now - tick < ticks;
  }

  public HeardNoise orShotAtOnce(final HeardNoise later) {
    return gunshot && !later.gunshot && later.tick == tick ? this : later;
  }
}
