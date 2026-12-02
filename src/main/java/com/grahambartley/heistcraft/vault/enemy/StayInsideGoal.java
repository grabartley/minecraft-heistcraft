package com.grahambartley.heistcraft.vault.enemy;

import java.util.EnumSet;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.BlockPos;

public final class StayInsideGoal extends Goal {

  private static final int GIVE_UP_TICKS = 200;
  private static final int REPATH_TICKS = 20;
  private static final double RETURN_SPEED = 1.2;

  private final CountingOrderEntity mob;
  private int outside;

  public StayInsideGoal(final CountingOrderEntity mob) {
    this.mob = mob;
    setControls(EnumSet.of(Control.MOVE, Control.TARGET));
  }

  @Override
  public boolean canStart() {
    return !mob.isInsideSite();
  }

  @Override
  public boolean shouldContinue() {
    return !mob.isInsideSite();
  }

  @Override
  public void start() {
    outside = 0;
    mob.setTarget(null);
    mob.stopRiding();
    walkHome();
  }

  @Override
  public boolean shouldRunEveryTick() {
    return true;
  }

  @Override
  public void tick() {
    outside++;
    if (outside >= GIVE_UP_TICKS) {
      final BlockPos post = mob.post();
      mob.refreshPositionAndAngles(post, mob.getYaw(), mob.getPitch());
      mob.getNavigation().stop();
    } else if (outside % REPATH_TICKS == 0 || mob.getNavigation().isIdle()) {
      walkHome();
    }
  }

  private void walkHome() {
    final BlockPos post = mob.post();
    mob.getNavigation().startMovingTo(post.getX(), post.getY(), post.getZ(), RETURN_SPEED);
  }
}
