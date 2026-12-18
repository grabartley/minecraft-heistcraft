package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.lock.pick.PickAttempts;
import com.grahambartley.heistcraft.lock.pick.PuzzleAttempts;
import com.grahambartley.heistcraft.vault.alarm.VaultAudience;
import com.grahambartley.heistcraft.vault.disguise.CoverBlowing;
import com.grahambartley.heistcraft.vault.disguise.Disguises;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import com.grahambartley.heistcraft.vault.heat.VaultHeat;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class GuardSight {

  public static final long SEEN_EVERY_TICKS = 100L;
  private static final int TICKS_PER_SECOND = 20;
  private static final Map<DimensionKey, Long> LAST_SEEN = new HashMap<>();

  private GuardSight() {}

  public static void register() {
    ServerTickEvents.END_WORLD_TICK.register(GuardSight::tick);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> LAST_SEEN.clear());
  }

  public static void report(
      final ServerWorld world,
      final VaultSite site,
      final ServerPlayerEntity player,
      final HeatSource crime,
      final List<CountingOrderEntity> witnesses) {
    if (witnesses.isEmpty()) {
      return;
    }
    CoverBlowing.crimeSeen(world, site, player);
    final DimensionKey key = DimensionKey.of(world, site);
    if (world.getTime() - LAST_SEEN.getOrDefault(key, Long.MIN_VALUE / 2) < SEEN_EVERY_TICKS) {
      return;
    }
    LAST_SEEN.put(key, world.getTime());
    witnesses.forEach(CountingOrderEntity::witnessedCrime);
    VaultNoise.hear(world, site, player.getBlockPos());
    VaultHeat.add(world, VaultSites.of(world).byKey(site.key()).orElse(site), crime);
  }

  private static void tick(final ServerWorld world) {
    if (world.getTime() % TICKS_PER_SECOND != 0) {
      return;
    }
    for (final VaultSite site : VaultSites.of(world).all()) {
      if (!site.run().retired()) {
        watch(world, site);
      }
    }
  }

  private static void watch(final ServerWorld world, final VaultSite site) {
    for (final ServerPlayerEntity player : VaultAudience.of(world, site)) {
      if (!VaultWards.isExempt(player)) {
        crimeOf(world, site, player)
            .ifPresent(
                crime ->
                    report(world, site, player, crime, VaultWitnesses.of(world, site, player)));
      }
    }
  }

  private static Optional<HeatSource> crimeOf(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    return VaultCrimes.of(
        PuzzleAttempts.shared().of(player.getUuid()).isPresent()
            || PickAttempts.shared().of(player.getUuid()).isPresent(),
        VaultCrimes.isStaffOnly(site, player.getBlockPos()),
        Disguises.covered(world, site, player));
  }
}
