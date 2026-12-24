package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.hearing.HeardNoise;
import com.grahambartley.heistcraft.hearing.HeardNoises;
import com.grahambartley.heistcraft.hearing.ShotReactions;
import java.util.EnumSet;
import java.util.Objects;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class TakeCoverGoal extends Goal {

  private static final double RUN_SPEED = 1.3;
  private static final int LONGEST_RUN_TICKS = 100;
  private static final int SPOTS_TRIED = 8;
  private static final double SAME_PLACE_SQUARED = 16.0;

  private final ClerkEntity mob;
  private HeardNoise heard;
  private int running;
  private int crouching;

  public TakeCoverGoal(final ClerkEntity mob) {
    this.mob = mob;
    setControls(EnumSet.of(Control.MOVE, Control.LOOK));
  }

  @Override
  public boolean canStart() {
    return HeardNoises.gunshotWithin(mob, ShotReactions.ANSWER_TICKS).isPresent();
  }

  @Override
  public boolean shouldContinue() {
    return running > 0 || crouching > 0;
  }

  @Override
  public boolean shouldRunEveryTick() {
    return true;
  }

  @Override
  public void start() {
    HeardNoises.of(mob).ifPresent(this::run);
  }

  @Override
  public void stop() {
    mob.takeCover(false);
    mob.getNavigation().stop();
    HeardNoises.forget(mob);
    running = 0;
    crouching = 0;
  }

  @Override
  public void tick() {
    HeardNoises.of(mob)
        .filter(latest -> latest.gunshot() && latest.tick() != heard.tick())
        .ifPresent(this::hearAgain);
    if (running > 0) {
      running = mob.getNavigation().isIdle() ? 0 : running - 1;
      if (running == 0) {
        crouch();
      }
      return;
    }
    crouching--;
    final Vec3d at = Vec3d.ofBottomCenter(heard.pos());
    mob.getLookControl().lookAt(at.x, at.y + mob.getStandingEyeHeight(), at.z);
  }

  private void hearAgain(final HeardNoise latest) {
    if (latest.pos().getSquaredDistance(heard.pos()) > SAME_PLACE_SQUARED
        && !CoverSpots.covered(mob.getBlockPos(), latest.pos(), this::isSolid)) {
      run(latest);
      return;
    }
    heard = new HeardNoise(heard.pos(), latest.tick(), true);
    if (crouching > 0) {
      crouching = ShotReactions.ANSWER_TICKS;
    }
  }

  private void run(final HeardNoise shot) {
    heard = shot;
    crouching = 0;
    mob.takeCover(false);
    final Path path =
        CoverSpots.nearestFirst(mob.getBlockPos(), shot.pos(), this::isSolid, this::isStandable)
            .limit(SPOTS_TRIED)
            .map(spot -> mob.getNavigation().findPathTo(spot, 0))
            .filter(Objects::nonNull)
            .filter(Path::reachesTarget)
            .findFirst()
            .orElse(null);
    if (path != null && mob.getNavigation().startMovingAlong(path, RUN_SPEED)) {
      running = LONGEST_RUN_TICKS;
    } else {
      crouch();
    }
  }

  private void crouch() {
    running = 0;
    crouching = ShotReactions.ANSWER_TICKS;
    mob.getNavigation().stop();
    mob.takeCover(true);
  }

  private boolean isSolid(final BlockPos block, final Direction side) {
    return mob.getWorld().getBlockState(block).isSideSolidFullSquare(mob.getWorld(), block, side);
  }

  private boolean isStandable(final BlockPos spot) {
    final World world = mob.getWorld();
    return isSolid(spot.down(), Direction.UP)
        && isClear(world, spot)
        && isClear(world, spot.up())
        && mob.isInWalkTargetRange(spot);
  }

  private static boolean isClear(final World world, final BlockPos pos) {
    return world.getBlockState(pos).getCollisionShape(world, pos).isEmpty()
        && world.getFluidState(pos).isEmpty();
  }
}
