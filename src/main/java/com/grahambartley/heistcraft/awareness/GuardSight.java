package com.grahambartley.heistcraft.awareness;

import com.grahambartley.heistcraft.passive.GhostPassives;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.shared.awareness.api.Gaze;
import com.grahambartley.shared.awareness.api.SightRange;
import com.grahambartley.shared.awareness.api.ViewCone;
import com.grahambartley.shared.awareness.api.WatcherSight;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class GuardSight {

  private GuardSight() {}

  public static Optional<CountingOrderEntity> whoSees(
      final ServerWorld world, final Vec3d point, final double within) {
    return world
        .getEntitiesByClass(
            CountingOrderEntity.class,
            Box.of(point, 2 * within, 2 * within, 2 * within).expand(1.0),
            guard -> sees(guard, point, within))
        .stream()
        .findFirst();
  }

  public static double rangeOf(final LivingEntity watcher) {
    return SightRange.nightOutdoors(watcher.getWorld(), watcher.getEyePos())
        ? SightRange.NIGHT
        : SightRange.FULL;
  }

  public static double rangeTo(final double base, final PlayerEntity player) {
    return rangeTo(base, player, visibleWithin(player));
  }

  public static double rangeTo(
      final double base, final PlayerEntity player, final double visibleWithin) {
    return SightRange.of(Math.min(base, visibleWithin), player);
  }

  public static double visibleWithin(final PlayerEntity player) {
    return GhostPassives.sightRange(player, SightRange.FULL);
  }

  public static boolean sees(final LivingEntity watcher, final Vec3d point, final double within) {
    return canLook(watcher)
        && WatcherSight.point(
                HeistWatchers.CHANNEL,
                watcher.getWorld(),
                Gaze.of(watcher),
                ViewCone.EYES,
                point,
                Math.min(within, rangeOf(watcher)))
            .isPresent();
  }

  public static boolean seesPath(final LivingEntity watcher, final Vec3d from, final Vec3d to) {
    return canLook(watcher)
        && WatcherSight.path(
                HeistWatchers.CHANNEL,
                watcher.getWorld(),
                Gaze.of(watcher),
                ViewCone.EYES,
                from,
                to,
                rangeOf(watcher))
            .isPresent();
  }

  private static boolean canLook(final LivingEntity watcher) {
    return watcher.isAlive() && !Stuns.seesNothing(watcher);
  }
}
