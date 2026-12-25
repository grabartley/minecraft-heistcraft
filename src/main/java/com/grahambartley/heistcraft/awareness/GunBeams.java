package com.grahambartley.heistcraft.awareness;

import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.shared.awareness.api.SightRange;
import com.grahambartley.shared.awareness.api.Watcher;
import com.grahambartley.shared.guns.api.GunEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class GunBeams {

  public static final double BLINDS_WITHIN = 8.0;
  public static final int BLIND_TICKS = 20;

  private GunBeams() {}

  static void register() {
    GunEvents.BEAM.register(GunBeams::laser);
    GunEvents.TRACER.register(GunBeams::tracer);
    GunEvents.LIGHT.register(GunBeams::flashlight);
  }

  private static void laser(final GunEvents.Beam beam) {
    Provocations.culprit(beam.holder())
        .ifPresent(player -> giveAway(player, beam.from(), beam.from(), beam.to()));
  }

  private static void tracer(final GunEvents.Tracer tracer) {
    Provocations.culprit(tracer.shooter())
        .ifPresent(player -> giveAway(player, player.getEyePos(), tracer.from(), tracer.to()));
  }

  private static void giveAway(
      final ServerPlayerEntity player, final Vec3d source, final Vec3d from, final Vec3d to) {
    player
        .getServerWorld()
        .getEntitiesByClass(
            CountingOrderEntity.class,
            new Box(from, to).expand(SightRange.FULL),
            guard -> HeistWatchers.notices(guard, player) && GuardSight.seesPath(guard, from, to))
        .forEach(
            guard -> {
              HeistWatchers.alert(guard, player);
              HeistWatchers.CHANNEL.saw(Watcher.of(guard), player, source);
            });
  }

  private static void flashlight(final GunEvents.Light light) {
    for (final LivingEntity lit : light.lit()) {
      if (lit instanceof MobEntity mob
          && HeistWatchers.isWatcher(mob)
          && mob.getEyePos().isInRange(light.from(), BLINDS_WITHIN)) {
        Stuns.blind(mob, BLIND_TICKS);
      }
    }
  }
}
