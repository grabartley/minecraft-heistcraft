package com.grahambartley.heistcraft.crew;

import com.grahambartley.heistcraft.network.CrewSyncPayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

public final class CrewSync {

  private static final int TICKS_PER_SECOND = 20;
  private static final CrewSyncLedger LEDGER = new CrewSyncLedger();

  private CrewSync() {}

  public static void register() {
    ServerTickEvents.END_SERVER_TICK.register(
        server -> {
          if (server.getTicks() % TICKS_PER_SECOND == 0) {
            refresh(server);
          }
        });
    ServerPlayConnectionEvents.JOIN.register(
        (handler, sender, server) -> {
          LEDGER.forget(handler.getPlayer().getUuid());
          refresh(server);
        });
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> LEDGER.forget(handler.getPlayer().getUuid()));
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> LEDGER.clear());
  }

  public static void refresh(final MinecraftServer server) {
    final CrewRoster roster = Crews.of(server).roster();
    for (final ServerPlayerEntity viewer : server.getPlayerManager().getPlayerList()) {
      final CrewSyncPayload payload =
          roster
              .crewOf(viewer.getUuid())
              .map(crew -> new CrewSyncPayload(CrewViews.matesOf(server, crew, viewer)))
              .orElse(CrewSyncPayload.NO_CREW);
      if (LEDGER.isNews(viewer.getUuid(), payload)
          && ServerPlayNetworking.canSend(viewer, CrewSyncPayload.ID)) {
        ServerPlayNetworking.send(viewer, payload);
        LEDGER.sent(viewer.getUuid(), payload);
      }
    }
  }
}
