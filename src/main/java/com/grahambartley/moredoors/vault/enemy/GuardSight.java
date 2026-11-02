package com.grahambartley.moredoors.vault.enemy;

import com.grahambartley.moredoors.vault.alarm.VaultAudience;
import com.grahambartley.moredoors.vault.heat.HeatSource;
import com.grahambartley.moredoors.vault.heat.VaultHeat;
import com.grahambartley.moredoors.vault.seal.VaultWards;
import com.grahambartley.moredoors.vault.site.DimensionKey;
import com.grahambartley.moredoors.vault.site.VaultSite;
import com.grahambartley.moredoors.vault.site.VaultSites;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class GuardSight {

  public static final long SEEN_EVERY_TICKS = 100L;
  private static final int TICKS_PER_SECOND = 20;
  private static final Map<DimensionKey, Long> LAST_SEEN = new HashMap<>();

  private GuardSight() {}

  public static void register() {
    ServerTickEvents.END_WORLD_TICK.register(GuardSight::tick);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> LAST_SEEN.clear());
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
    final List<ServerPlayerEntity> players =
        VaultAudience.of(world, site).stream().filter(p -> !VaultWards.isExempt(p)).toList();
    final long last = LAST_SEEN.getOrDefault(DimensionKey.of(world, site), Long.MIN_VALUE / 2);
    if (players.isEmpty() || world.getTime() - last < SEEN_EVERY_TICKS) {
      return;
    }
    for (final CountingOrderEntity guard : guards(world, site)) {
      for (final ServerPlayerEntity player : players) {
        if (sees(guard, player)) {
          LAST_SEEN.put(DimensionKey.of(world, site), world.getTime());
          VaultNoise.hear(world, site, player.getBlockPos());
          VaultHeat.raise(world, site, HeatSource.SEEN, HeatSource.SEEN.heat());
          return;
        }
      }
    }
  }

  private static List<CountingOrderEntity> guards(final ServerWorld world, final VaultSite site) {
    return world.getEntitiesByClass(
        CountingOrderEntity.class,
        Box.from(site.bounds()),
        guard -> guard.isAlive() && guard.watchesForPlayers());
  }

  private static boolean sees(final CountingOrderEntity guard, final ServerPlayerEntity player) {
    final Vec3d facing = guard.facing();
    final Vec3d toward = player.getPos().subtract(guard.getPos());
    return SightRules.inView(
            facing.x, facing.z, toward.x, toward.z, player.isSneaking(), player.isInvisible())
        && guard.canSee(player);
  }
}
