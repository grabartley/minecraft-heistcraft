package com.grahambartley.heistcraft.awareness;

import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.shared.awareness.api.Gaze;
import com.grahambartley.shared.awareness.api.SightRange;
import com.grahambartley.shared.awareness.api.ViewCone;
import com.grahambartley.shared.awareness.api.WatcherSight;
import java.util.Optional;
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

  public static double rangeOf(final CountingOrderEntity guard) {
    return SightRange.nightOutdoors(guard.getWorld(), guard.getEyePos())
        ? SightRange.NIGHT
        : SightRange.FULL;
  }

  private static boolean sees(
      final CountingOrderEntity guard, final Vec3d point, final double within) {
    return guard.isAlive()
        && !Stuns.seesNothing(guard)
        && WatcherSight.point(
                HeistWatchers.CHANNEL,
                guard.getWorld(),
                Gaze.of(guard),
                ViewCone.EYES,
                point,
                Math.min(within, rangeOf(guard)))
            .isPresent();
  }
}
