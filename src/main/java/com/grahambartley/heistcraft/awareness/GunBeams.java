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

public final class GunBeams {

  public static final double BLINDS_WITHIN = 8.0;
  public static final int BLIND_TICKS = 20;

  private GunBeams() {}

  static void register() {
    GunEvents.BEAM.register(GunBeams::laser);
    GunEvents.LIGHT.register(GunBeams::flashlight);
  }

  private static void laser(final GunEvents.Beam beam) {
    Provocations.culprit(beam.holder()).ifPresent(player -> giveAway(player, beam));
  }

  private static void giveAway(final ServerPlayerEntity player, final GunEvents.Beam beam) {
    player
        .getServerWorld()
        .getEntitiesByClass(
            CountingOrderEntity.class,
            new Box(beam.from(), beam.to()).expand(SightRange.FULL),
            guard ->
                HeistWatchers.notices(guard, player)
                    && GuardSight.seesPath(guard, beam.from(), beam.to()))
        .forEach(
            guard -> {
              HeistWatchers.alert(guard, player);
              HeistWatchers.CHANNEL.saw(Watcher.of(guard), player, beam.from());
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
