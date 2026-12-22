package com.grahambartley.heistcraft.wanted;

import com.grahambartley.heistcraft.network.SyncLedger;
import com.grahambartley.heistcraft.network.WantedLevelPayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

final class WantedSync {

  private static final SyncLedger<WantedLevelPayload> LEDGER = new SyncLedger<>();

  private WantedSync() {}

  static void register() {
    ServerPlayConnectionEvents.JOIN.register(
        (handler, sender, server) -> {
          LEDGER.forget(handler.getPlayer().getUuid());
          refresh(handler.getPlayer());
        });
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> LEDGER.forget(handler.getPlayer().getUuid()));
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> LEDGER.clear());
  }

  static void refresh(final MinecraftServer server) {
    server.getPlayerManager().getPlayerList().forEach(WantedSync::refresh);
  }

  static void refresh(final ServerPlayerEntity player) {
    final WantedLevelPayload payload = new WantedLevelPayload(WantedLevels.of(player));
    if (LEDGER.isNews(player.getUuid(), payload)
        && ServerPlayNetworking.canSend(player, WantedLevelPayload.ID)) {
      ServerPlayNetworking.send(player, payload);
      LEDGER.sent(player.getUuid(), payload);
    }
  }
}
