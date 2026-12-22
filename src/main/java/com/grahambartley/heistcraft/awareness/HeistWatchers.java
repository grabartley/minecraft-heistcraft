package com.grahambartley.heistcraft.awareness;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.explosive.ExplosiveClouds;
import com.grahambartley.heistcraft.sight.SightLine;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.shared.awareness.api.AwarenessChannel;
import com.grahambartley.shared.awareness.api.Gaze;
import com.grahambartley.shared.awareness.api.SightRange;
import com.grahambartley.shared.awareness.api.Sighting;
import com.grahambartley.shared.awareness.api.ViewCone;
import com.grahambartley.shared.awareness.api.Watcher;
import com.grahambartley.shared.awareness.api.WatcherSight;
import com.grahambartley.shared.awareness.level.FallRule;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;

public final class HeistWatchers {

  public static final int QUIET_TICKS = 40;
  public static final double FALL_PER_SECOND = 10.0;

  public static final AwarenessChannel CHANNEL =
      AwarenessChannel.builder(
              Identifier.of(HeistCraft.MOD_ID, "watchers"),
              FallRule.of(QUIET_TICKS, FALL_PER_SECOND))
          .seeThrough(SightLine.SEE_THROUGH)
          .blocksSight(ExplosiveClouds::hides)
          .indicators(server -> ServerConfigHolder.current().heists().awarenessIndicators())
          .register();

  private HeistWatchers() {}

  public static void register() {
    AwarenessScan.register();
    Provocations.register();
  }

  public static void committed(
      final ServerPlayerEntity player, final VaultSite site, final Crime crime) {
    CrimeLog.shared().commit(player.getUuid(), crime, site.key(), player.getServer().getTicks());
  }

  public static double highestOf(
      final List<? extends LivingEntity> watchers, final ServerPlayerEntity player) {
    return CHANNEL.highest(watchers.stream().map(Watcher::of).toList(), player);
  }

  public static boolean isWatcher(final Entity entity) {
    return entity.isAlive()
        && kind(entity)
        && !(entity instanceof VillagerEntity villager && villager.isSleeping());
  }

  public static boolean kind(final Entity entity) {
    return entity instanceof CountingOrderEntity
        || entity instanceof IronGolemEntity
        || entity instanceof VillagerEntity;
  }

  public static double rangeOf(final LivingEntity watcher, final ServerPlayerEntity player) {
    final double base =
        watcher instanceof CountingOrderEntity
                && SightRange.nightOutdoors(watcher.getWorld(), watcher.getEyePos())
            ? SightRange.NIGHT
            : SightRange.FULL;
    return SightRange.of(base, player);
  }

  public static Optional<Sighting> sighting(
      final LivingEntity watcher, final ServerPlayerEntity player) {
    if (Stuns.seesNothing(watcher)) {
      return Optional.empty();
    }
    return WatcherSight.player(
        CHANNEL, Gaze.of(watcher), ViewCone.EYES, player, rangeOf(watcher, player));
  }

  public static List<LivingEntity> near(final ServerWorld world, final ServerPlayerEntity player) {
    return world.getEntitiesByClass(
        LivingEntity.class,
        Box.of(player.getEyePos(), 2 * SightRange.FULL, 2 * SightRange.FULL, 2 * SightRange.FULL),
        HeistWatchers::isWatcher);
  }

  public static boolean alertedTo(final LivingEntity watcher, final ServerPlayerEntity player) {
    return CHANNEL.value(Watcher.of(watcher), player) >= AwarenessChannel.MAX;
  }

  public static void alert(final LivingEntity watcher, final ServerPlayerEntity player) {
    final Watcher key = Watcher.of(watcher);
    CHANNEL.set(key, player, AwarenessChannel.MAX);
    CHANNEL.hold(key, player, AwarenessChannel.ALERT_HOLD_TICKS);
  }

  public static void alertThoseWhoSee(final ServerWorld world, final ServerPlayerEntity player) {
    for (final LivingEntity watcher : near(world, player)) {
      sighting(watcher, player)
          .ifPresent(
              seen -> {
                alert(watcher, player);
                CHANNEL.saw(Watcher.of(watcher), player, seen.at());
              });
    }
  }

  public static boolean searchDue(final LivingEntity watcher) {
    if (!(watcher.getWorld() instanceof ServerWorld world)) {
      return false;
    }
    final Watcher key = Watcher.of(watcher);
    for (final UUID id : CHANNEL.playersOf(key)) {
      final ServerPlayerEntity player = world.getServer().getPlayerManager().getPlayer(id);
      if (player != null && player.getWorld() == world && CHANNEL.searches(key, player)) {
        return true;
      }
    }
    return false;
  }

  public static void forget(final Entity watcher) {
    final Watcher key = Watcher.of(watcher);
    CHANNEL.clear(key);
    CrimeLog.shared().forget(key);
  }

  public static void blinded(final Entity watcher) {
    CHANNEL.forgetUnalerted(Watcher.of(watcher));
  }
}
