package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.vault.alarm.VaultAudience;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.shared.awareness.api.LastSighting;
import com.grahambartley.shared.awareness.api.Watcher;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class BailiffPursuitGoal extends Goal {

  private static final double ON_POST_SQUARED = 2.0;
  private static final double SWING_REACH_SQUARED = 7.0;
  private static final double BASH_REACH_SQUARED = 9.0;
  private static final double WALK_SPEED = 1.0;
  private static final int WIND_UP_TICKS = 14;
  private static final int BASH_COOLDOWN_TICKS = 40;
  private static final int REPATH_TICKS = 10;

  private final BailiffEntity mob;
  private ServerPlayerEntity held;
  private int cooldown;
  private int windUp;
  private int sinceRepath;

  public BailiffPursuitGoal(final BailiffEntity mob) {
    this.mob = mob;
    setControls(EnumSet.of(Control.MOVE, Control.LOOK));
  }

  @Override
  public boolean canStart() {
    return keeps(mob.getTarget()) || alarmTarget().isPresent() || !isOnPost() && !isElsewhere();
  }

  boolean huntsNobody() {
    return mob.getTarget() == null && alarmTarget().isEmpty();
  }

  private boolean isElsewhere() {
    return mob.shiftBreak().isPresent() || searching();
  }

  private boolean searching() {
    return mob.getWorld() instanceof ServerWorld world
        && HeistWatchers.CHANNEL.searchesAnyone(Watcher.of(mob), world);
  }

  @Override
  public boolean shouldContinue() {
    return windUp > 0 || canStart();
  }

  @Override
  public boolean shouldRunEveryTick() {
    return true;
  }

  @Override
  public void stop() {
    mob.setWindingUp(false);
    mob.setAttacking(false);
    windUp = 0;
    holdOn(null);
  }

  @Override
  public void tick() {
    letGoOfAPlayerWhoLeft();
    answerTheAlarm();
    cooldown = Math.max(0, cooldown - 1);
    sinceRepath++;
    final LivingEntity target = mob.getTarget();
    holdOn(target);
    mob.setAttacking(target != null);
    if (target != null) {
      mob.getLookControl().lookAt(target);
    }
    if (windUp > 0) {
      windUpBash(target);
      return;
    }
    switch (PursuitOrder.of(target != null, isOnPost())) {
      case PURSUE -> pursue(target);
      case RETURN -> walkTo(mob.post());
      case HOLD -> mob.getNavigation().stop();
    }
  }

  private void holdOn(final LivingEntity target) {
    final ServerPlayerEntity player =
        target instanceof ServerPlayerEntity quarry && mob.alertedTo(quarry) ? quarry : null;
    if (player == held) {
      return;
    }
    if (held != null) {
      HeistWatchers.CHANNEL.release(Watcher.of(mob), held);
    }
    held = player;
    if (held != null) {
      HeistWatchers.CHANNEL.holdUntilReleased(Watcher.of(mob), held);
    }
  }

  private boolean keeps(final LivingEntity target) {
    return target != null && target.isAlive() && mob.inHisVault(target);
  }

  private void letGoOfAPlayerWhoLeft() {
    final LivingEntity target = mob.getTarget();
    if (target != null && !keeps(target)) {
      mob.setTarget(null);
      holdOn(null);
    }
  }

  private void answerTheAlarm() {
    if (mob.getTarget() == null) {
      alarmTarget().ifPresent(mob::setTarget);
    }
  }

  private Optional<ServerPlayerEntity> alarmTarget() {
    if (keeps(mob.getTarget()) || !(mob.getWorld() instanceof ServerWorld world)) {
      return Optional.empty();
    }
    return mob.site()
        .filter(site -> site.run().band().atLeast(HeatBand.ALARM))
        .flatMap(
            site ->
                VaultAudience.of(world, site).stream()
                    .filter(mob::canTarget)
                    .min(Comparator.comparingDouble(mob::squaredDistanceTo)));
  }

  private void pursue(final LivingEntity target) {
    if (cooldown == 0 && mob.squaredDistanceTo(target) <= SWING_REACH_SQUARED) {
      mob.getNavigation().stop();
      mob.setWindingUp(true);
      windUp = WIND_UP_TICKS;
      return;
    }
    walkTo(BlockPos.ofFloored(spotOf(target)));
  }

  private Vec3d spotOf(final LivingEntity target) {
    if (target instanceof ServerPlayerEntity player
        && !HeistWatchers.CHANNEL.inSight(Watcher.of(mob), player)) {
      return HeistWatchers.CHANNEL
          .lastSighting(Watcher.of(mob), player)
          .map(LastSighting::at)
          .orElse(target.getPos());
    }
    return target.getPos();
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
