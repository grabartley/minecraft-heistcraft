package com.grahambartley.heistcraft.vault.disguise;

import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.network.CoverPayload;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.alarm.VaultAudience;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.shared.awareness.api.AwarenessChannel;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;

public final class CoverSync {

  public static final int FULL = (int) AwarenessChannel.MAX;

  private static final Map<UUID, CoverPayload> SENT = new HashMap<>();

  private CoverSync() {}

  public static void register() {
    ServerTickEvents.END_WORLD_TICK.register(CoverSync::tick);
    VaultEvents.LEFT.register((world, site, player) -> send(player, CoverPayload.NONE));
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> SENT.remove(handler.getPlayer().getUuid()));
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> SENT.clear());
  }

  public static void refresh(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    send(player, reading(world, site, members(world, site), player));
  }

  private static CoverPayload reading(
      final ServerWorld world,
      final VaultSite site,
      final List<CountingOrderEntity> members,
      final ServerPlayerEntity player) {
    final CoverState state = Disguises.stateOf(world, site, player);
    return switch (state) {
      case NONE -> CoverPayload.NONE;
      case BLOWN -> new CoverPayload(state, FULL);
      case HELD -> new CoverPayload(state, suspicion(members, player));
    };
  }

  public static int suspicion(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    return suspicion(members(world, site), player);
  }

  private static int suspicion(
      final List<CountingOrderEntity> members, final ServerPlayerEntity player) {
    return (int) Math.floor(HeistWatchers.highestOf(members, player));
  }

  private static List<CountingOrderEntity> members(final ServerWorld world, final VaultSite site) {
    return world.getEntitiesByClass(
        CountingOrderEntity.class,
        Box.from(site.bounds()),
        member -> member.site().filter(home -> home.key() == site.key()).isPresent());
  }

  private static void tick(final ServerWorld world) {
    if (world.getTime() % AwarenessChannel.SCAN_INTERVAL_TICKS != 0) {
      return;
    }
    for (final VaultSite site : VaultSites.of(world).all()) {
      if (!site.run().retired()) {
        final List<ServerPlayerEntity> audience = VaultAudience.of(world, site);
        if (!audience.isEmpty()) {
          final List<CountingOrderEntity> members = members(world, site);
          audience.forEach(player -> send(player, reading(world, site, members, player)));
        }
      }
    }
  }

  private static void send(final ServerPlayerEntity player, final CoverPayload payload) {
    if (payload.equals(SENT.get(player.getUuid()))) {
      return;
    }
    SENT.put(player.getUuid(), payload);
    if (ServerPlayNetworking.canSend(player, CoverPayload.ID)) {
      ServerPlayNetworking.send(player, payload);
    }
  }
}
