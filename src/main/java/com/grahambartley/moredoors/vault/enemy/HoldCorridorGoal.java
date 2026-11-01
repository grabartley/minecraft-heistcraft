package com.grahambartley.moredoors.vault.enemy;

import java.util.EnumSet;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.BlockPos;

public final class HoldCorridorGoal extends Goal {

  private static final double ON_POST_SQUARED = 1.5;
  private static final double BASH_REACH_SQUARED = 9.0;
  private static final double WALK_SPEED = 1.0;
  private static final int BASH_COOLDOWN_TICKS = 30;

  private final BailiffEntity mob;
  private int cooldown;

  public HoldCorridorGoal(final BailiffEntity mob) {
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
  public void tick() {
    cooldown = Math.max(0, cooldown - 1);
    final BlockPos post = mob.post();
    if (mob.getBlockPos().getSquaredDistance(post) > ON_POST_SQUARED) {
      if (mob.getNavigation().isIdle()) {
        mob.getNavigation().startMovingTo(post.getX(), post.getY(), post.getZ(), WALK_SPEED);
      }
    } else {
      mob.getNavigation().stop();
    }
    final LivingEntity target = mob.getTarget();
    mob.setAttacking(target != null);
    if (target == null) {
      return;
    }
    mob.getLookControl().lookAt(target);
    mob.setBodyYaw(mob.getHeadYaw());
    if (cooldown == 0 && mob.squaredDistanceTo(target) <= BASH_REACH_SQUARED) {
      mob.bash(target);
      cooldown = BASH_COOLDOWN_TICKS;
    }
  }
}
