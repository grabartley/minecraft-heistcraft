package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigLoader;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;

public final class ServerConfigSync {

  private ServerConfigSync() {}

  public static void register() {
    register(ServerConfigBroadcaster.playNetworking());
  }

  static void register(final ServerConfigBroadcaster broadcaster) {
    ServerLifecycleEvents.SERVER_STARTING.register(server -> load(server, broadcaster));
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> ServerConfigHolder.clear());
    ServerPlayConnectionEvents.JOIN.register(
        (handler, sender, server) ->
            broadcaster.sendTo(handler.player, ServerConfigHolder.current()));
  }

  private static void load(
      final MinecraftServer server, final ServerConfigBroadcaster broadcaster) {
    ServerConfigHolder.install(
        ServerConfigLoader.serviceFor(
            server,
            config -> broadcaster.broadcast(server.getPlayerManager().getPlayerList(), config)));
  }
}
