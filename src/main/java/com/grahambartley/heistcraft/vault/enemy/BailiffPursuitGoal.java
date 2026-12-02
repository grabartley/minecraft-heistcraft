package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.vault.alarm.VaultAudience;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import java.util.Comparator;
import java.util.EnumSet;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class BailiffPursuitGoal extends Goal {

  private static final double ON_POST_SQUARED = 2.0;
  private static final double FOUND_THE_SPOT_SQUARED = 4.0;
  private static final double SWING_REACH_SQUARED = 7.0;
  private static final double BASH_REACH_SQUARED = 9.0;
  private static final double WALK_SPEED = 1.0;
  private static final int WIND_UP_TICKS = 14;
  private static final int BASH_COOLDOWN_TICKS = 40;
  private static final int REPATH_TICKS = 10;

  private final BailiffEntity mob;
  private BlockPos lastSeen;
  private int cooldown;
  private int windUp;
  private int sinceRepath;

  public BailiffPursuitGoal(final BailiffEntity mob) {
    this.mob = mob;
    setControls(EnumSet.of(Control.MOVE, Control.LOOK));
  }

  @Override
  public boolean canStart() {
    return true;
  }

  @Override
  public boolean shouldRunEveryTick() {
    return true;
  }

  @Override
  public void stop() {
    mob.setWindingUp(false);
    windUp = 0;
  }

  @Override
  public void tick() {
    cooldown = Math.max(0, cooldown - 1);
    sinceRepath++;
    answerTheAlarm();
    final LivingEntity target = mob.getTarget();
    mob.setAttacking(target != null);
    if (target != null) {
      lastSeen = target.getBlockPos().toImmutable();
      mob.getLookControl().lookAt(target);
    }
    if (windUp > 0) {
      windUpBash(target);
      return;
    }
    switch (PursuitOrder.of(target != null, lastSeen != null, isOnPost())) {
      case PURSUE -> pursue(target);
      case SEARCH -> search();
      case RETURN -> walkTo(mob.post());
      case HOLD -> mob.getNavigation().stop();
    }
  }

  private void answerTheAlarm() {
    if (mob.getTarget() == null && mob.getWorld() instanceof ServerWorld world) {
      mob.site()
          .filter(site -> site.run().band().atLeast(HeatBand.ALARM))
          .flatMap(
              site ->
                  VaultAudience.of(world, site).stream()
                      .filter(mob::canTarget)
                      .min(Comparator.comparingDouble(mob::squaredDistanceTo)))
          .ifPresent(mob::setTarget);
    }
  }

  private void pursue(final LivingEntity target) {
    if (cooldown == 0 && mob.squaredDistanceTo(target) <= SWING_REACH_SQUARED) {
      mob.getNavigation().stop();
      mob.setWindingUp(true);
      windUp = WIND_UP_TICKS;
      return;
    }
    walkTo(target.getBlockPos());
  }

  private void windUpBash(final LivingEntity target) {
    mob.getNavigation().stop();
    windUp--;
    if (windUp == 0) {
      mob.setWindingUp(false);
      cooldown = BASH_COOLDOWN_TICKS;
      if (target != null && mob.squaredDistanceTo(target) <= BASH_REACH_SQUARED) {
        mob.bash(target);
      }
    }
  }

  private void search() {
    if (mob.getBlockPos().getSquaredDistance(lastSeen) <= FOUND_THE_SPOT_SQUARED) {
      lastSeen = null;
    } else {
      walkTo(lastSeen);
    }
  }

  private void walkTo(final BlockPos pos) {
    if (sinceRepath >= REPATH_TICKS || mob.getNavigation().isIdle()) {
      sinceRepath = 0;
      mob.getNavigation().startMovingTo(pos.getX(), pos.getY(), pos.getZ(), WALK_SPEED);
    }
  }

  private boolean isOnPost() {
    return mob.getBlockPos().getSquaredDistance(mob.post()) <= ON_POST_SQUARED;
  }
}
