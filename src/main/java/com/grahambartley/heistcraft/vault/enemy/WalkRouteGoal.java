package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class WalkRouteGoal extends Goal {

  private static final double REACHED_SQUARED = 4.0;
  private static final double WALK_SPEED = 0.8;
  private static final int PAUSE_TICKS = 30;
  private static final Comparator<BlockPos> STABLE =
      Comparator.comparingInt(BlockPos::getX)
          .thenComparingInt(BlockPos::getY)
          .thenComparingInt(BlockPos::getZ);

  private final CountingOrderEntity mob;
  private List<BlockPos> route = List.of();
  private int stop = -1;
  private int pause;

  public WalkRouteGoal(final CountingOrderEntity mob) {
    this.mob = mob;
    setControls(EnumSet.of(Control.MOVE));
  }

  @Override
  public boolean canStart() {
    return onDuty() && !stops().isEmpty();
  }

  @Override
  public boolean shouldContinue() {
    return onDuty();
  }

  @Override
  public void start() {
    route = stops();
    if (route.isEmpty()) {
      return;
    }
    stop = stop < 0 ? nearestStop() : stop % route.size();
    walk();
  }

  @Override
  public void tick() {
    if (route.isEmpty()) {
      return;
    }
    if (pause > 0) {
      pause--;
      if (pause == 0) {
        stop = RouteTour.next(stop, route.size());
        walk();
      }
      return;
    }
    if (mob.squaredDistanceTo(route.get(stop).toCenterPos()) <= REACHED_SQUARED) {
      mob.getNavigation().stop();
      pause = PAUSE_TICKS;
    } else if (mob.getNavigation().isIdle()) {
      walk();
    }
  }

  private void walk() {
    final BlockPos target = route.get(stop);
    mob.getNavigation().startMovingTo(target.getX(), target.getY(), target.getZ(), WALK_SPEED);
  }

  private int nearestStop() {
    int best = 0;
    for (int index = 1; index < route.size(); index++) {
      if (route.get(index).getSquaredDistance(mob.getPos())
          < route.get(best).getSquaredDistance(mob.getPos())) {
        best = index;
      }
    }
    return best;
  }

  private boolean onDuty() {
    return mob.getTarget() == null && mob.site().filter(this::isQuietHere).isPresent();
  }

  private boolean isQuietHere(final VaultSite site) {
    final boolean heard = VaultNoise.last((ServerWorld) mob.getWorld(), site).isPresent();
    return GuardDuty.of(site.run().band(), heard, GuardLures.of(mob).isPresent())
        == GuardDuty.ROUTE;
  }

  private List<BlockPos> stops() {
    return mob.site()
        .map(site -> site.fixtures(VaultFixture.ROUTE))
        .map(
            stops ->
                RouteTour.order(stops, STABLE, (from, to) -> (double) from.getSquaredDistance(to)))
        .orElse(List.of());
  }
}
