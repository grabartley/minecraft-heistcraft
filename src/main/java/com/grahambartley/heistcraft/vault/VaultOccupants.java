package com.grahambartley.heistcraft.vault;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.crew.CrewRoster;
import com.grahambartley.heistcraft.crew.Crews;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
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
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class VaultOccupants {

  private static final long TICKS_PER_MINUTE = 1200L;
  private static final Map<DimensionKey, Set<UUID>> OCCUPANTS = new HashMap<>();

  private VaultOccupants() {}

  static void register() {
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> holdPlace(handler.getPlayer()));
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> OCCUPANTS.clear());
  }

  public static List<ServerPlayerEntity> of(final ServerWorld world, final VaultSite site) {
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
        .filter(key -> sites.activeByKey(key.key()).isPresent())
        .findFirst();
  }

  public static void giveUpPlace(final ServerPlayerEntity player) {
    final VaultSites sites = VaultSites.of(player.getServerWorld());
    sites
        .at(player.getBlockPos())
        .ifPresent(site -> sites.updateRun(site.key(), run -> run.withoutHold(player.getUuid())));
  }

  static boolean track(final ServerWorld world, final VaultSite site) {
    final Set<UUID> inside = new HashSet<>();
    final DimensionKey occupied = DimensionKey.of(world, site);
    final Set<UUID> warded = new HashSet<>();
    final Set<UUID> before = OCCUPANTS.getOrDefault(occupied, Set.of());
    for (final ServerPlayerEntity player : world.getPlayers()) {
      if (site.contains(player.getBlockPos()) && !VaultWards.isExempt(player)) {
        inside.add(player.getUuid());
        if (site.warded(player.getBlockPos())) {
          warded.add(player.getUuid());
        }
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
    if (!warded.isEmpty()) {
      VaultSites.of(world).updateRun(site.key(), run -> worked(world, run, warded));
    }
    return !inside.isEmpty();
  }

  private static VaultRun worked(
      final ServerWorld world, final VaultRun run, final Set<UUID> warded) {
    final CrewRoster roster = Crews.of(world.getServer()).roster();
    VaultRun worked = run.withWardSecond(warded);
    for (final UUID player : warded) {
      worked = worked.withTeam(roster.membersWith(player));
    }
    return worked;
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
}
