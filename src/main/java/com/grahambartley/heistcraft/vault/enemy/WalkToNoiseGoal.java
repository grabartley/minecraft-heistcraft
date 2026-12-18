package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.EnumSet;
import java.util.Optional;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class WalkToNoiseGoal extends Goal {

  private static final double ARRIVED_SQUARED = 6.0;
  private static final double SPEED = 1.1;
  private static final int REPATH_TICKS = 20;

  private final CountingOrderEntity mob;
  private BlockPos destination;
  private long reachedNoiseAt = -1L;
  private int sinceRepath;

  public WalkToNoiseGoal(final CountingOrderEntity mob) {
    this.mob = mob;
    setControls(EnumSet.of(Control.MOVE));
  }

  @Override
  public boolean canStart() {
    destination = mob.getTarget() == null ? destination().orElse(null) : null;
    return destination != null;
  }

  @Override
  public boolean shouldContinue() {
    return canStart();
  }

  @Override
  public void start() {
    sinceRepath = 0;
    walk();
  }

  @Override
  public void tick() {
    sinceRepath++;
    if (sinceRepath >= REPATH_TICKS) {
      sinceRepath = 0;
      walk();
    }
  }

  private void walk() {
    mob.getNavigation()
        .startMovingTo(destination.getX(), destination.getY(), destination.getZ(), SPEED);
  }

  private Optional<BlockPos> destination() {
    return mob.site().flatMap(this::destinationAt);
  }

  private Optional<BlockPos> destinationAt(final VaultSite site) {
    final ServerWorld world = (ServerWorld) mob.getWorld();
    final Optional<VaultNoise.Heard> lure = GuardLures.of(mob).filter(this::stillAhead);
    final Optional<VaultNoise.Heard> heard = VaultNoise.last(world, site);
    return switch (GuardDuty.of(site.run().band(), heard.isPresent(), lure.isPresent())) {
      case ROUTE -> Optional.empty();
      case HUNT -> VaultNoise.nearestPlayer(world, site, mob.getBlockPos());
      case INVESTIGATE ->
          lure.or(() -> heard.filter(this::notYetChecked)).map(VaultNoise.Heard::pos);
    };
  }

  private boolean stillAhead(final VaultNoise.Heard lure) {
    if (arrivedAt(lure.pos())) {
      GuardLures.forget(mob);
      return false;
    }
    return true;
  }

  private boolean arrivedAt(final BlockPos pos) {
    return mob.getBlockPos().getSquaredDistance(pos) <= ARRIVED_SQUARED;
  }

  private boolean notYetChecked(final VaultNoise.Heard heard) {
    if (heard.tick() == reachedNoiseAt) {
      return false;
    }
    if (arrivedAt(heard.pos())) {
      reachedNoiseAt = heard.tick();
      return false;
    }
    return true;
  }
}
