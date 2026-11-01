package com.grahambartley.moredoors.vault.enemy;

import com.grahambartley.moredoors.sound.EnemySoundEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.EvokerFangsEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public final class AuditorLevyGoal extends Goal {

  private static final int LINE_LENGTH = 9;
  private static final double STEP = 1.25;
  private static final int LOOK_FOR_FLOOR = 4;
  private static final float SPREAD_DEGREES = 30.0f;
  private static final double MIN_REACH_SQUARED = 16.0;

  private final AuditorEntity mob;
  private int cooldown;

  public AuditorLevyGoal(final AuditorEntity mob) {
    this.mob = mob;
  }

  @Override
  public boolean canStart() {
    cooldown = Math.max(0, cooldown - 1);
    final LivingEntity target = mob.getTarget();
    return target != null
        && cooldown == 0
        && mob.squaredDistanceTo(target) >= MIN_REACH_SQUARED
        && mob.canSee(target);
  }

  @Override
  public boolean shouldContinue() {
    return false;
  }

  @Override
  public void start() {
    final LivingEntity target = mob.getTarget();
    final AuditorPhase phase = mob.phase();
    cooldown = phase.levyEveryTicks();
    mob.playSound(EnemySoundEvents.AUDITOR_LEVY, 2.0f, 1.0f);
    final float toward =
        (float) MathHelper.atan2(target.getZ() - mob.getZ(), target.getX() - mob.getX());
    final int lines = phase.levyLines();
    for (int line = 0; line < lines; line++) {
      final float offset =
          (line - (lines - 1) / 2.0f) * SPREAD_DEGREES * MathHelper.RADIANS_PER_DEGREE;
      layLine(toward + offset);
    }
  }

  private void layLine(final float angle) {
    final World world = mob.getWorld();
    for (int step = 1; step <= LINE_LENGTH; step++) {
      final double x = mob.getX() + MathHelper.cos(angle) * STEP * step;
      final double z = mob.getZ() + MathHelper.sin(angle) * STEP * step;
      final BlockPos floor = floorAt(x, z);
      if (floor != null) {
        world.spawnEntity(new EvokerFangsEntity(world, x, floor.getY(), z, angle, step, mob));
      }
    }
  }

  private BlockPos floorAt(final double x, final double z) {
    final World world = mob.getWorld();
    BlockPos pos = BlockPos.ofFloored(x, mob.getY() + 1.0, z);
    for (int look = 0; look < LOOK_FOR_FLOOR; look++) {
      if (world.getBlockState(pos.down()).isSolidBlock(world, pos.down())
          && world.getBlockState(pos).getCollisionShape(world, pos).isEmpty()) {
        return pos;
      }
      pos = pos.down();
    }
    return null;
  }
}
