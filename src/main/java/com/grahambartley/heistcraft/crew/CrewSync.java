package com.grahambartley.heistcraft.crew;

import com.grahambartley.heistcraft.network.CrewSyncPayload;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

public final class CrewSync {

  private static final int TICKS_PER_SECOND = 20;
  private static final Map<UUID, CrewSyncPayload> SENT = new HashMap<>();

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
          SENT.remove(handler.getPlayer().getUuid());
          refresh(server);
        });
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> SENT.remove(handler.getPlayer().getUuid()));
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> SENT.clear());
  }

  public static void refresh(final MinecraftServer server) {
    final CrewRoster roster = Crews.of(server).roster();
    for (final ServerPlayerEntity viewer : server.getPlayerManager().getPlayerList()) {
      final CrewSyncPayload payload =
          roster
              .crewOf(viewer.getUuid())
              .map(crew -> new CrewSyncPayload(CrewViews.matesOf(server, crew, viewer)))
              .orElse(CrewSyncPayload.NO_CREW);
      if (!payload.equals(SENT.get(viewer.getUuid()))
          && ServerPlayNetworking.canSend(viewer, CrewSyncPayload.ID)) {
        ServerPlayNetworking.send(viewer, payload);
        SENT.put(viewer.getUuid(), payload);
      }
    }
  }
}
