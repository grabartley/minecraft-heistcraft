package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.vault.alarm.VaultBells;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.EnumSet;
import java.util.Optional;
import net.minecraft.block.BellBlock;
import net.minecraft.block.BlockState;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class RingBellGoal extends Goal {

  private static final double SPRINT_SPEED = 1.5;
  private static final double REACH_SQUARED = 4.0;
  private static final int HAUL_TICKS = 16;
  private static final int REPATH_TICKS = 20;
  private static final int STUCK_TICKS = 100;
  private static final int STAND_DOWN_TICKS = 600;

  private final BellringerEntity mob;
  private BlockPos pull;
  private int idle;
  private int standDown;
  private int sinceRepath;
  private int hauling;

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
    pull = nearestPull().orElse(null);
    return pull != null;
  }

  @Override
  public boolean shouldContinue() {
    return pull != null
        && standDown == 0
        && nearestPull().isPresent()
        && mob.site().filter(site -> !VaultBells.isPullCut(site, pull)).isPresent();
  }

  @Override
  public void start() {
    idle = 0;
    sinceRepath = 0;
    hauling = 0;
    mob.setRunning(true);
    run();
  }

  @Override
  public void stop() {
    mob.setRunning(false);
    mob.setRinging(false);
    mob.getNavigation().stop();
  }

  @Override
  public boolean shouldRunEveryTick() {
    return true;
  }

  @Override
  public void tick() {
    if (pull == null) {
      return;
    }
    mob.getLookControl().lookAt(pull.toCenterPos());
    if (hauling > 0) {
      hauling--;
      if (hauling == 0) {
        ring();
      }
      return;
    }
    if (mob.squaredDistanceTo(pull.toCenterPos()) <= REACH_SQUARED) {
      mob.getNavigation().stop();
      mob.setRinging(true);
      hauling = HAUL_TICKS;
      return;
    }
    sinceRepath++;
    final Path path = mob.getNavigation().getCurrentPath();
    final boolean getsThere = path != null && path.reachesTarget() && !mob.getNavigation().isIdle();
    idle = getsThere ? 0 : idle + 1;
    if (idle >= STUCK_TICKS) {
      standDown = STAND_DOWN_TICKS;
    } else if (sinceRepath >= REPATH_TICKS) {
      sinceRepath = 0;
      run();
    }
  }

  private void run() {
    mob.getNavigation().startMovingTo(pull.getX(), pull.getY(), pull.getZ(), SPRINT_SPEED);
  }

  private void ring() {
    final Optional<BlockPos> bell = mob.site().flatMap(site -> VaultBells.bellOf(site, pull));
    bell.ifPresent(
        pos -> {
          final BlockState state = mob.getWorld().getBlockState(pos);
          if (state.getBlock() instanceof BellBlock block) {
            final Direction side =
                state.contains(Properties.HORIZONTAL_FACING)
                    ? state.get(Properties.HORIZONTAL_FACING)
                    : Direction.NORTH;
            block.ring(mob, mob.getWorld(), pos, side);
          }
        });
    mob.setRinging(false);
    pull = null;
  }

  private Optional<BlockPos> nearestPull() {
    return mob.getWorld() instanceof ServerWorld world
        ? mob.site()
            .filter(RingBellGoal::isStirring)
            .flatMap(site -> VaultBells.nearestUncutPull(world, site, mob.getBlockPos()))
        : Optional.empty();
  }

  private static boolean isStirring(final VaultSite site) {
    return site.run().band() == HeatBand.STIRRING;
  }
}
