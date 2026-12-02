package com.grahambartley.heistcraft.advancement;

import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public record DoorbellGetaway(RegistryKey<World> dimension, BlockPos bell, long rungAt) {

  public static final double ESCAPE_DISTANCE = 16.0;
  public static final long WINDOW_TICKS = 100L;

  public boolean isOverAt(final long now) {
    return now - rungAt > WINDOW_TICKS;
  }

  public boolean isEscapedBy(final RegistryKey<World> runnerDimension, final Vec3d runner) {
    return dimension.equals(runnerDimension)
        && runner.squaredDistanceTo(Vec3d.ofCenter(bell)) >= ESCAPE_DISTANCE * ESCAPE_DISTANCE;
  }
}
