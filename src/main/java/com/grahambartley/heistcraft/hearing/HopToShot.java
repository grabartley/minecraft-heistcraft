package com.grahambartley.heistcraft.hearing;

import java.util.Optional;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class HopToShot {

  static final int CHECKED_EVERY_TICKS = 100;

  private final Approach approach = new Approach();
  private long checkedAt;

  public Optional<Float> yaw(final MobEntity mob) {
    final Optional<Vec3d> shot =
        HeardNoises.of(mob)
            .filter(HeardNoise::gunshot)
            .map(heard -> Vec3d.ofBottomCenter(heard.pos()));
    if (shot.isEmpty()) {
      approach.reset();
      return Optional.empty();
    }
    final Vec3d at = shot.get();
    if (ShotReactions.hasReached(mob, at) || hasStalled(mob, at)) {
      HeardNoises.forget(mob);
      return Optional.empty();
    }
    return Optional.of(yawAlong(at.x - mob.getX(), at.z - mob.getZ()));
  }

  private boolean hasStalled(final MobEntity mob, final Vec3d at) {
    final BlockPos to = BlockPos.ofFloored(at);
    final long now = mob.getWorld().getTime();
    if (approach.isHeadingFor(to) && now - checkedAt < CHECKED_EVERY_TICKS) {
      return false;
    }
    checkedAt = now;
    return approach.isStuck(to, Math.sqrt(mob.squaredDistanceTo(at)));
  }

  static float yawAlong(final double east, final double south) {
    return (float) Math.toDegrees(Math.atan2(-east, south));
  }
}
