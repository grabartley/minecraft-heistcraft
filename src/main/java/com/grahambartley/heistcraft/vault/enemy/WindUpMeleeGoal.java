package com.grahambartley.heistcraft.vault.enemy;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.util.Hand;

public final class WindUpMeleeGoal extends MeleeAttackGoal {

  private final CountingOrderEntity enemy;
  private final int windUpTicks;
  private int windUp;

  public WindUpMeleeGoal(
      final CountingOrderEntity enemy, final double speed, final int windUpTicks) {
    super(enemy, speed, true);
    this.enemy = enemy;
    this.windUpTicks = windUpTicks;
  }

  @Override
  protected void attack(final LivingEntity target) {
    if (windUp > 0) {
      enemy.getNavigation().stop();
      windUp--;
      if (windUp == 0) {
        strike(target);
      }
    } else if (canAttack(target)) {
      windUp = windUpTicks;
      enemy.setWindingUp(true);
    }
  }

  private void strike(final LivingEntity target) {
    final boolean reaches = canAttack(target);
    enemy.setWindingUp(false);
    resetCooldown();
    enemy.swingHand(Hand.MAIN_HAND);
    if (reaches) {
      enemy.tryAttack(target);
    }
  }

  @Override
  public void stop() {
    super.stop();
    windUp = 0;
    enemy.setWindingUp(false);
  }
}
