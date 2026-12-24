package com.grahambartley.heistcraft.hearing;

import java.util.EnumSet;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.MemoryModuleState;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.brain.WalkTarget;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.ai.pathing.MobNavigation;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class ComeToLookGoal extends Goal {

  private static final int PRIORITY = 3;
  private static final float SPEED = 1.0f;
  private static final int LOOK_FROM = 2;

  private final PathAwareEntity mob;
  private final Approach approach = new Approach();
  private HeardNoise heard;

  private ComeToLookGoal(final PathAwareEntity mob) {
    this.mob = mob;
    setControls(EnumSet.of(Control.MOVE));
  }

  public static void giveIfNeeded(final PathAwareEntity mob, final GoalSelector goals) {
    if (ShotReaction.of(mob.getClass()) == ShotReaction.COME_TO_LOOK) {
      goals.add(PRIORITY, new ComeToLookGoal(mob));
    }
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
    approach.reset();
    standStill();
  }

  @Override
  public void stop() {
    standStill();
  }

  @Override
  public void tick() {
    final Vec3d at = Vec3d.ofBottomCenter(heard.pos());
    if (ShotReactions.hasReached(mob, at)) {
      HeardNoises.forget(mob);
    } else if (!isUnderWay() && !isMidAir()) {
      walkOn(at);
    }
  }

  private void walkOn(final Vec3d at) {
    final boolean stuck = approach.isStuck(heard.pos(), Math.sqrt(mob.squaredDistanceTo(at)));
    if (stuck || !setOff(at)) {
      HeardNoises.forget(mob);
    }
  }

  private boolean setOff(final Vec3d at) {
    if (!walksByBrain()) {
      return mob.getNavigation().startMovingTo(at.x, at.y, at.z, SPEED);
    }
    mob.getBrain()
        .remember(MemoryModuleType.WALK_TARGET, new WalkTarget(heard.pos(), SPEED, LOOK_FROM));
    return true;
  }

  private boolean isUnderWay() {
    return walksByBrain() ? isBrainSetOn(heard.pos()) : !mob.getNavigation().isIdle();
  }

  private boolean isBrainSetOn(final BlockPos pos) {
    return mob.getBrain()
        .getOptionalRegisteredMemory(MemoryModuleType.WALK_TARGET)
        .filter(target -> target.getLookTarget().getBlockPos().equals(pos))
        .isPresent();
  }

  private boolean isMidAir() {
    return mob.getNavigation() instanceof MobNavigation
        && !mob.isOnGround()
        && !mob.isInFluid()
        && !mob.hasVehicle();
  }

  private void standStill() {
    if (walksByBrain()) {
      mob.getBrain().forget(MemoryModuleType.WALK_TARGET);
    } else {
      mob.getNavigation().stop();
    }
  }

  private boolean walksByBrain() {
    final Brain<?> brain = mob.getBrain();
    return brain.isMemoryInState(MemoryModuleType.WALK_TARGET, MemoryModuleState.REGISTERED);
  }
}
