package com.grahambartley.heistcraft.vault.disguise;

import com.grahambartley.heistcraft.network.CoverPayload;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class CoverSync {

  private static final Map<UUID, CoverPayload> SENT = new HashMap<>();

  private CoverSync() {}

  public static void register() {
    VaultEvents.LEFT.register((world, site, player) -> send(player, CoverPayload.NONE));
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> SENT.remove(handler.getPlayer().getUuid()));
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> SENT.clear());
  }

  public static void refresh(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    send(player, reading(world, site, player));
  }

  static CoverPayload reading(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    final CoverState state = Disguises.stateOf(world, site, player);
    return switch (state) {
      case NONE -> CoverPayload.NONE;
      case BLOWN -> new CoverPayload(state, SuspicionRules.FULL);
      case HELD ->
          new CoverPayload(
              state, CoverLedger.of(world).cover(site.key(), player.getUuid()).suspicion());
    };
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
