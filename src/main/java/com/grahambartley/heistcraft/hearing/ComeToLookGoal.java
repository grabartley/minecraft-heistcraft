package com.grahambartley.heistcraft.hearing;

import java.util.EnumSet;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class ComeToLookGoal extends Goal {

  private static final double SPEED = 1.0;
  private static final double ARRIVED_SQUARED = 9.0;
  private static final double LEAST_PROGRESS = 1.0;

  private final PathAwareEntity mob;
  private HeardNoise heard;
  private BlockPos headingFor;
  private double leftBefore;

  public ComeToLookGoal(final PathAwareEntity mob) {
    this.mob = mob;
    setControls(EnumSet.of(Control.MOVE));
  }

  @Override
  public boolean canStart() {
    heard =
        mob.getTarget() == null
            ? HeardNoises.of(mob).filter(HeardNoise::gunshot).orElse(null)
            : null;
    return heard != null;
  }

  @Override
  public void start() {
    headingFor = null;
    mob.getNavigation().stop();
  }

  @Override
  public void stop() {
    mob.getNavigation().stop();
  }

  @Override
  public void tick() {
    final Vec3d at = Vec3d.ofBottomCenter(heard.pos());
    if (mob.squaredDistanceTo(at) <= ARRIVED_SQUARED) {
      HeardNoises.forget(mob);
    } else if (mob.getNavigation().isIdle()) {
      walkOn(at);
    }
  }

  private void walkOn(final Vec3d at) {
    final double left = Math.sqrt(mob.squaredDistanceTo(at));
    final boolean stuck = heard.pos().equals(headingFor) && left > leftBefore - LEAST_PROGRESS;
    headingFor = heard.pos();
    leftBefore = left;
    if (stuck || !mob.getNavigation().startMovingTo(at.x, at.y, at.z, SPEED)) {
      HeardNoises.forget(mob);
    }
  }
}
