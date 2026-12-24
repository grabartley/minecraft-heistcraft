package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.hearing.HeardNoise;
import com.grahambartley.heistcraft.hearing.HeardNoises;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.Optional;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class WalkToNoiseGoal extends GuardErrandGoal {

  static final double SPEED = 1.1;
  private static final long NEVER = -1L;

  private long checkedNoiseAt = NEVER;

  public WalkToNoiseGoal(final CountingOrderEntity mob) {
    super(mob, SPEED);
  }

  void ignore(final HeardNoise heard) {
    checkedNoiseAt = heard.tick();
  }

  @Override
  protected Optional<BlockPos> destination() {
    final Optional<HeardNoise> own =
        HeardNoises.of(mob).filter(heard -> !heard.gunshot()).filter(this::stillAhead);
    return mob.isStationed()
        ? mob.site().flatMap(site -> destinationIn(site, own))
        : own.map(this::placeOf);
  }

  private Optional<BlockPos> destinationIn(final VaultSite site, final Optional<HeardNoise> own) {
    final ServerWorld world = (ServerWorld) mob.getWorld();
    final Optional<HeardNoise> last = VaultNoise.last(world, site);
    return switch (GuardDuty.of(site.run().band(), last.isPresent(), own.isPresent())) {
      case ROUTE -> Optional.empty();
      case HUNT -> VaultNoise.nearestPlayer(world, site, mob.getBlockPos());
      case INVESTIGATE -> own.or(() -> last.filter(this::notYetChecked)).map(this::placeOf);
    };
  }

  private boolean stillAhead(final HeardNoise heard) {
    if (hasReached(heard)) {
      HeardNoises.forget(mob);
      return false;
    }
    return true;
  }

  private boolean notYetChecked(final HeardNoise heard) {
    if (heard.tick() == checkedNoiseAt) {
      return false;
    }
    if (hasReached(heard)) {
      ignore(heard);
      return false;
    }
    return true;
  }
}
