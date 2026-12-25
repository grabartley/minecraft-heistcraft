package com.grahambartley.heistcraft.stealth;

import com.grahambartley.heistcraft.awareness.GuardSight;
import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.stun.StunEvents;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.shared.awareness.api.AwarenessChannel;
import com.grahambartley.shared.awareness.api.Gaze;
import com.grahambartley.shared.awareness.api.SightRange;
import com.grahambartley.shared.awareness.api.ViewCone;
import com.grahambartley.shared.awareness.api.WatcherSight;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class Unaware {

  private static final Sightings SIGHTINGS = new Sightings();

  private Unaware() {}

  static void register() {
    ServerTickEvents.END_WORLD_TICK.register(Unaware::watch);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> SIGHTINGS.clear());
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> SIGHTINGS.forgetPlayer(handler.getPlayer().getUuid()));
    StunEvents.SLEPT.register(mob -> SIGHTINGS.forgetCreature(mob.getUuid()));
    StunEvents.KNOCKED_OUT.register(mob -> SIGHTINGS.forgetCreature(mob.getUuid()));
  }

  public static boolean of(
      final LivingEntity target, final ServerPlayerEntity attacker, final Vec3d from) {
    return UnawareRules.fromBehind(target.getEyePos(), facing(target), from)
        && !knowsOf(target, attacker);
  }

  static boolean knowsOf(final LivingEntity target, final ServerPlayerEntity attacker) {
    if (SIGHTINGS.sawLately(
        target.getUuid(), attacker.getUuid(), attacker.getServerWorld().getTime())) {
      return true;
    }
    if (HeistWatchers.canWatch(target)) {
      return HeistWatchers.alertedTo(target, attacker);
    }
    return target instanceof MobEntity mob && mob.getTarget() == attacker
        || sees(target, attacker, GuardSight.visibleWithin(attacker));
  }

  static void noticed(final LivingEntity target, final ServerPlayerEntity attacker) {
    SIGHTINGS.saw(target.getUuid(), attacker.getUuid(), attacker.getServerWorld().getTime());
  }

  private static float facing(final LivingEntity target) {
    return target instanceof PlayerEntity ? target.getYaw() : target.getBodyYaw();
  }

  private static void watch(final ServerWorld world) {
    if (world.getTime() % AwarenessChannel.SCAN_INTERVAL_TICKS != 0) {
      return;
    }
    SIGHTINGS.prune(world.getTime());
    for (final ServerPlayerEntity player : world.getPlayers(Unaware::worthWatching)) {
      final double visibleWithin = GuardSight.visibleWithin(player);
      for (final LivingEntity creature : near(world, player)) {
        if (sees(creature, player, visibleWithin)) {
          SIGHTINGS.saw(creature.getUuid(), player.getUuid(), world.getTime());
        }
      }
    }
  }

  private static boolean worthWatching(final ServerPlayerEntity player) {
    return WatcherSight.seeable(player)
        && player.getInventory().contains(StealthWeapons::needsUnawareTarget);
  }

  private static List<LivingEntity> near(final ServerWorld world, final ServerPlayerEntity player) {
    final double across = 2 * SightRange.FULL;
    return world.getEntitiesByClass(
        LivingEntity.class,
        Box.of(player.getEyePos(), across, across, across),
        creature ->
            creature != player
                && StealthTargets.creature(creature)
                && !HeistWatchers.canWatch(creature));
  }

  private static boolean sees(
      final LivingEntity creature, final ServerPlayerEntity player, final double visibleWithin) {
    return creature.isAlive()
        && !creature.isSleeping()
        && !Stuns.seesNothing(creature)
        && WatcherSight.player(
                HeistWatchers.CHANNEL,
                Gaze.of(creature),
                ViewCone.EYES,
                player,
                GuardSight.rangeTo(eyesight(creature), player, visibleWithin))
            .isPresent();
  }

  private static double eyesight(final Entity creature) {
    return SightRange.nightOutdoors(creature.getWorld(), creature.getEyePos())
        ? SightRange.NIGHT
        : SightRange.FULL;
  }
}
