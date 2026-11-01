package com.grahambartley.moredoors.vault.enemy;

import com.grahambartley.moredoors.vault.heat.HeatBand;
import com.grahambartley.moredoors.vault.site.VaultFixture;
import com.grahambartley.moredoors.vault.site.VaultSite;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.Optional;
import net.minecraft.block.BellBlock;
import net.minecraft.block.BlockState;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public final class RingBellGoal extends Goal {

  private static final double SPRINT_SPEED = 1.5;
  private static final double RING_REACH_SQUARED = 6.25;
  private static final int REPATH_TICKS = 20;
  private static final int STUCK_TICKS = 100;
  private static final int STAND_DOWN_TICKS = 600;

  private final BellringerEntity mob;
  private BlockPos bell;
  private int idle;
  private int standDown;
  private int sinceRepath;

  public RingBellGoal(final BellringerEntity mob) {
    this.mob = mob;
    setControls(EnumSet.of(Control.MOVE, Control.LOOK));
  }

  @Override
  public boolean canStart() {
    if (standDown > 0) {
      standDown--;
      return false;
    }
    bell = nearestBell().orElse(null);
    return bell != null;
  }

  @Override
  public boolean shouldContinue() {
    return bell != null && standDown == 0 && nearestBell().isPresent() && isUncut(bell);
  }

  @Override
  public void start() {
    idle = 0;
    sinceRepath = 0;
    mob.setRunning(true);
    run();
  }

  @Override
  public void stop() {
    mob.setRunning(false);
    mob.getNavigation().stop();
  }

  @Override
  public boolean shouldRunEveryTick() {
    return true;
  }

  @Override
  public void tick() {
    mob.getLookControl().lookAt(bell.toCenterPos());
    if (mob.squaredDistanceTo(bell.toCenterPos()) <= RING_REACH_SQUARED) {
      ring();
      return;
    }
    sinceRepath++;
    idle = mob.getNavigation().isIdle() ? idle + 1 : 0;
    if (idle >= STUCK_TICKS) {
      standDown = STAND_DOWN_TICKS;
    } else if (sinceRepath >= REPATH_TICKS) {
      sinceRepath = 0;
      run();
    }
  }

  private void run() {
    mob.getNavigation().startMovingTo(bell.getX(), bell.getY(), bell.getZ(), SPRINT_SPEED);
  }

  private void ring() {
    final World world = mob.getWorld();
    final BlockState state = world.getBlockState(bell);
    if (state.getBlock() instanceof BellBlock block) {
      final Direction side =
          state.contains(Properties.HORIZONTAL_FACING)
              ? state.get(Properties.HORIZONTAL_FACING)
              : Direction.NORTH;
      block.ring(mob, world, bell, side);
    }
    bell = null;
  }

  private Optional<BlockPos> nearestBell() {
    return mob.site().filter(RingBellGoal::isStirring).flatMap(this::nearestUncut);
  }

  private static boolean isStirring(final VaultSite site) {
    return site.run().band() == HeatBand.STIRRING;
  }

  private Optional<BlockPos> nearestUncut(final VaultSite site) {
    return site.fixtures(VaultFixture.BELL).stream()
        .filter(pos -> !site.run().cutBells().contains(pos))
        .filter(pos -> mob.getWorld().getBlockState(pos).getBlock() instanceof BellBlock)
        .min(Comparator.comparingDouble(pos -> pos.getSquaredDistance(mob.getPos())));
  }

  private boolean isUncut(final BlockPos pos) {
    return mob.site().filter(site -> !site.run().cutBells().contains(pos)).isPresent();
  }
}
