package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.hearing.Approach;
import com.grahambartley.heistcraft.hearing.HeardNoise;
import com.grahambartley.heistcraft.hearing.HeardNoises;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.EnumSet;
import java.util.Optional;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class WalkToNoiseGoal extends Goal {

  private static final double ARRIVED_SQUARED = 6.0;
  private static final double WALK_SPEED = 1.1;
  private static final double RUN_TIMES_WALK = 1.3;
  private static final int REPATH_TICKS = 20;
  private static final long NEVER = -1L;

  private final CountingOrderEntity mob;
  private final Approach approach = new Approach();
  private Errand errand;
  private long reachedNoiseAt = NEVER;
  private int sinceRepath;
  private boolean running;

  public WalkToNoiseGoal(final CountingOrderEntity mob) {
    this.mob = mob;
    setControls(EnumSet.of(Control.MOVE));
  }

  @Override
  public boolean canStart() {
    errand = mob.getTarget() == null ? errand().orElse(null) : null;
    return errand != null;
  }

  @Override
  public boolean shouldContinue() {
    return canStart();
  }

  @Override
  public void start() {
    approach.reset();
    walk();
  }

  @Override
  public void tick() {
    sinceRepath++;
    if (errand.runs() && hasStopped()) {
      walkOnOrGiveUp();
    } else if (sinceRepath >= REPATH_TICKS || errand.runs() && !running) {
      walk();
    }
  }

  private boolean hasStopped() {
    return mob.isOnGround() && mob.getNavigation().isIdle();
  }

  private void walkOnOrGiveUp() {
    final double left = Math.sqrt(mob.squaredDistanceTo(Vec3d.ofBottomCenter(errand.to())));
    if (approach.isStuck(errand.to(), left)) {
      HeardNoises.forget(mob);
      reachedNoiseAt = errand.heardAt();
      sinceRepath = REPATH_TICKS;
    } else {
      walk();
    }
  }

  private void walk() {
    sinceRepath = 0;
    running = errand.runs();
    final BlockPos to = errand.to();
    final Path path = mob.getNavigation().findPathTo(to.getX(), to.getY(), to.getZ(), 1);
    if (path != null) {
      stopAtTheWayOut(path);
    }
    mob.getNavigation().startMovingAlong(path, speed(running));
  }

  private void stopAtTheWayOut(final Path path) {
    for (int step = 1; step < path.getLength(); step++) {
      if (!mob.isInWalkTargetRange(path.getNodePos(step))) {
        path.setLength(step);
        return;
      }
    }
  }

  static double speed(final boolean running) {
    return running ? WALK_SPEED * RUN_TIMES_WALK : WALK_SPEED;
  }

  private Optional<Errand> errand() {
    final Optional<HeardNoise> own = HeardNoises.of(mob).filter(this::stillAhead);
    return mob.isStationed()
        ? mob.site().flatMap(site -> errandIn(site, own))
        : own.map(heard -> Errand.to(heard.pos(), heard));
  }

  private Optional<Errand> errandIn(final VaultSite site, final Optional<HeardNoise> own) {
    final ServerWorld world = (ServerWorld) mob.getWorld();
    final Optional<HeardNoise> last = VaultNoise.last(world, site);
    return switch (GuardDuty.of(site.run().band(), last.isPresent(), own.isPresent())) {
      case ROUTE -> Optional.empty();
      case HUNT ->
          own.filter(HeardNoise::gunshot)
              .map(shot -> errandTo(site, shot))
              .or(() -> VaultNoise.nearestPlayer(world, site, mob.getBlockPos()).map(Errand::hunt));
      case INVESTIGATE ->
          own.or(() -> last.filter(this::notYetChecked)).map(heard -> errandTo(site, heard));
    };
  }

  private static Errand errandTo(final VaultSite site, final HeardNoise heard) {
    return Errand.to(site.nearestInside(heard.pos()), heard);
  }

  private BlockPos placeOf(final HeardNoise heard) {
    return mob.site().map(site -> site.nearestInside(heard.pos())).orElse(heard.pos());
  }

  private boolean stillAhead(final HeardNoise heard) {
    if (arrivedAt(placeOf(heard))) {
      approach.reset();
      HeardNoises.forget(mob);
      return false;
    }
    return true;
  }

  private boolean arrivedAt(final BlockPos pos) {
    return mob.getBlockPos().getSquaredDistance(pos) <= ARRIVED_SQUARED;
  }

  private boolean notYetChecked(final HeardNoise heard) {
    if (heard.tick() == reachedNoiseAt) {
      return false;
    }
    if (arrivedAt(placeOf(heard))) {
      reachedNoiseAt = heard.tick();
      return false;
    }
    return true;
  }

  private record Errand(BlockPos to, boolean runs, long heardAt) {

    private static Errand to(final BlockPos place, final HeardNoise heard) {
      return new Errand(place, heard.gunshot(), heard.tick());
    }

    private static Errand hunt(final BlockPos player) {
      return new Errand(player, false, NEVER);
    }
  }
}
