package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.hearing.HeardNoise;
import java.util.EnumSet;
import java.util.Optional;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.util.math.BlockPos;

abstract class GuardErrandGoal extends Goal {

  private static final double ARRIVED_SQUARED = 6.0;
  private static final int REPATH_TICKS = 20;

  protected final CountingOrderEntity mob;
  private final double speed;
  private BlockPos to;
  private int sinceRepath;

  protected GuardErrandGoal(final CountingOrderEntity mob, final double speed) {
    this.mob = mob;
    this.speed = speed;
    setControls(EnumSet.of(Control.MOVE));
  }

  protected abstract Optional<BlockPos> destination();

  @Override
  public final boolean canStart() {
    to = mob.getTarget() == null ? destination().orElse(null) : null;
    return to != null;
  }

  @Override
  public final boolean shouldContinue() {
    return canStart();
  }

  @Override
  public void start() {
    setOff();
  }

  @Override
  public void tick() {
    sinceRepath++;
    if (sinceRepath >= REPATH_TICKS) {
      setOff();
    }
  }

  protected final void setOff() {
    sinceRepath = 0;
    mob.getNavigation().startMovingAlong(pathTo(to).orElse(null), speed);
  }

  protected final Optional<Path> pathTo(final BlockPos place) {
    final Path path = mob.getNavigation().findPathTo(place.getX(), place.getY(), place.getZ(), 1);
    if (path != null) {
      stopWhereHeGoesNoFurther(path);
    }
    return Optional.ofNullable(path);
  }

  protected boolean willStep(final BlockPos from, final BlockPos onto) {
    return mob.isInWalkTargetRange(onto);
  }

  private void stopWhereHeGoesNoFurther(final Path path) {
    for (int step = 1; step < path.getLength(); step++) {
      if (!willStep(path.getNodePos(step - 1), path.getNodePos(step))) {
        path.setLength(step);
        return;
      }
    }
  }

  protected final BlockPos bound() {
    return to;
  }

  protected final BlockPos placeOf(final HeardNoise heard) {
    return mob.site().map(site -> site.nearestInside(heard.pos())).orElse(heard.pos());
  }

  protected final boolean hasReached(final HeardNoise heard) {
    return mob.getBlockPos().getSquaredDistance(placeOf(heard)) <= ARRIVED_SQUARED;
  }
}
