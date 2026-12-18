package com.grahambartley.heistcraft.vault.heat;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.alarm.VaultAlarm;
import com.grahambartley.heistcraft.vault.alarm.VaultAudience;
import com.grahambartley.heistcraft.vault.enemy.VaultGarrison;
import com.grahambartley.heistcraft.vault.failsafe.VaultFailsafes;
import com.grahambartley.heistcraft.vault.failsafe.VaultRestoration;
import com.grahambartley.heistcraft.vault.failsafe.VaultRestores;
import com.grahambartley.heistcraft.vault.seal.SealedDoorKeeper;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.heistcraft.vault.site.SiteChunks;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class VaultTicker {

  private static final int TICKS_PER_SECOND = 20;
  private static final long TICKS_PER_MINUTE = 1200L;
  private static final long TICKS_PER_DAY = 24000L;
  private static final Map<DimensionKey, Set<UUID>> OCCUPANTS = new HashMap<>();

  private VaultTicker() {}

  public static void register() {
    ServerTickEvents.END_WORLD_TICK.register(VaultTicker::tick);
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> holdPlace(handler.getPlayer()));
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> OCCUPANTS.clear());
    VaultEvents.BAND_CHANGED.register(VaultTicker::onBandChanged);
  }

  public static List<ServerPlayerEntity> occupants(final ServerWorld world, final VaultSite site) {
    final Set<UUID> inside = OCCUPANTS.getOrDefault(DimensionKey.of(world, site), Set.of());
    return world.getPlayers(player -> inside.contains(player.getUuid()));
  }

  public static Optional<DimensionKey> siteOf(final ServerPlayerEntity player) {
    final UUID id = player.getUuid();
    final ServerWorld world = player.getServerWorld();
    final VaultSites sites = VaultSites.of(world);
    return OCCUPANTS.entrySet().stream()
        .filter(entry -> entry.getKey().dimension().equals(world.getRegistryKey()))
        .filter(entry -> entry.getValue().contains(id))
        .map(Map.Entry::getKey)
        .filter(key -> sites.byKey(key.key()).filter(site -> !site.run().retired()).isPresent())
        .findFirst();
  }

  private static void tick(final ServerWorld world) {
    if (world.getTime() % TICKS_PER_SECOND != 0) {
      return;
    }
    for (final VaultSite site : VaultSites.of(world).all()) {
      if (!site.run().retired()) {
        second(world, site);
      }
    }
  }

  static void second(final ServerWorld world, final VaultSite site) {
    final VaultConfig config = ServerConfigHolder.current().vaults();
    final VaultSites sites = VaultSites.of(world);
    final long now = world.getTime();
    final boolean present = trackOccupants(world, site);
    final boolean anyoneInside = HeatRules.countsAsInside(present, site.run().heldUntil(), now);
    VaultSite current = sites.byKey(site.key()).orElse(site);
    if (anyoneInside) {
      current = sites.updateRun(current.key(), run -> run.withLastInside(now));
    }
    final VaultRun run = current.run();
    if (run.heat() > 0
        && HeatRules.resets(now, run.lastInsideTick(), config.heatResetMinutes(), anyoneInside)) {
      VaultHeat.setHeat(world, current, 0);
    } else if (run.heat() > 0
        && present
        && HeatRules.cools(run.band(), bellringerRunning(world, current))) {
      cool(world, current, config);
    }
    current = sites.byKey(site.key()).orElse(current);
    if (current.run().failsafeRunning()) {
      tickFailsafe(world, current, now);
    }
    current = sites.byKey(site.key()).orElse(current);
    VaultAlarm.pulse(world, current, now);
    SealedDoorKeeper.closeStragglers(world, current);
    if (!anyoneInside) {
      rearm(world, current, config);
    }
  }

  private static void tickFailsafe(final ServerWorld world, final VaultSite site, final long now) {
    final boolean watched = !VaultAudience.of(world, site).isEmpty();
    if (watched) {
      SiteChunks.hold(world, site);
    }
    if (!watched || !SiteChunks.allLoaded(world, site)) {
      VaultSites.of(world)
          .updateRun(site.key(), run -> run.withFailsafeDelayedBy(TICKS_PER_SECOND));
    } else if (now >= site.run().failsafeAtTick()) {
      VaultFailsafes.at(world, site).run(world, site, now - site.run().failsafeAtTick());
    }
  }

  private static void cool(
      final ServerWorld world, final VaultSite site, final VaultConfig config) {
    final int tenths = site.run().coolingTenths() + HeatRules.coolingTenths(config.heatCooling());
    final int fall = HeatRules.wholeHeat(tenths);
    VaultSites.of(world)
        .updateRun(site.key(), run -> run.withCooling(HeatRules.tenthsLeft(tenths)));
    if (fall > 0) {
      VaultHeat.setHeat(world, site, Math.max(site.run().heat() - fall, 0));
    }
  }

  private static boolean trackOccupants(final ServerWorld world, final VaultSite site) {
    final Set<UUID> inside = new HashSet<>();
    final DimensionKey occupied = DimensionKey.of(world, site);
    final Set<UUID> before = OCCUPANTS.getOrDefault(occupied, Set.of());
    for (final ServerPlayerEntity player : world.getPlayers()) {
      if (site.contains(player.getBlockPos()) && !VaultWards.isExempt(player)) {
        inside.add(player.getUuid());
        if (!before.contains(player.getUuid())) {
          VaultSites.of(world).updateRun(site.key(), run -> run.withoutHold(player.getUuid()));
          VaultEvents.ENTERED.invoker().onPlayerAtSite(world, site, player);
        }
      }
    }
    for (final UUID left : before) {
      if (!inside.contains(left)
          && world.getServer().getPlayerManager().getPlayer(left) instanceof ServerPlayerEntity p) {
        VaultEvents.LEFT.invoker().onPlayerAtSite(world, site, p);
      }
    }
    OCCUPANTS.put(occupied, inside);
    return !inside.isEmpty();
  }

  private static void holdPlace(final ServerPlayerEntity player) {
    final ServerWorld world = player.getServerWorld();
    final long hold =
        ServerConfigHolder.current().vaults().disconnectHoldMinutes() * TICKS_PER_MINUTE;
    final VaultSites sites = VaultSites.of(world);
    sites
        .at(player.getBlockPos())
        .ifPresent(
            site ->
                sites.updateRun(
                    site.key(),
                    run -> run.withHeldUntil(player.getUuid(), world.getTime() + hold)));
  }

  private static void onBandChanged(
      final ServerWorld world, final VaultSite site, final HeatBand from, final HeatBand to) {
    final VaultConfig config = ServerConfigHolder.current().vaults();
    final VaultSites sites = VaultSites.of(world);
    if (to == HeatBand.FAILSAFE && config.failsafesEnabled()) {
      final long at = world.getTime() + config.failsafeWarningSeconds() * (long) TICKS_PER_SECOND;
      sites.updateRun(site.key(), run -> run.withFailsafe(at, 0, 0L));
    }
    if (to.atLeast(HeatBand.ALARM) && !from.atLeast(HeatBand.ALARM) && config.failsafesEnabled()) {
      VaultFailsafes.at(world, site).onAlarm(world, site);
    }
    if (to == HeatBand.QUIET) {
      final VaultSite cleared =
          sites.update(
              site.key(),
              current ->
                  current
                      .withRun(current.run().withFailsafe(VaultRun.NO_FAILSAFE, 0, 0L))
                      .withShift(current.shift().nextAlarm()));
      VaultFailsafes.at(world, site).onQuiet(world, cleared);
      VaultRestoration.afterFailsafe(world, cleared);
    }
  }

  private static void rearm(
      final ServerWorld world, final VaultSite site, final VaultConfig config) {
    final long robbed = site.run().lastRobbedDay();
    if (config.rearmDays() == 0
        || robbed == VaultRun.NEVER_ROBBED
        || world.getTimeOfDay() / TICKS_PER_DAY - robbed < config.rearmDays()
        || VaultRestores.of(world).isRunning(site.key())) {
      return;
    }
    final VaultSite rearmed =
        VaultSites.of(world)
            .update(
                site.key(),
                current ->
                    current
                        .withRun(current.run().rearmed())
                        .withShift(current.shift().nextArming()));
    VaultEvents.ARMED.invoker().onSiteChanged(world, rearmed);
  }

  private static boolean bellringerRunning(final ServerWorld world, final VaultSite site) {
    return VaultGarrison.bellringerRunning(world, site);
  }
}
