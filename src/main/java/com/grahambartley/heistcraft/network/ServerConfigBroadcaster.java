package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import java.util.Collection;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;

public final class ServerConfigBroadcaster {

  private final BiConsumer<ServerPlayerEntity, HeistCraftConfig> sender;

  public ServerConfigBroadcaster(final BiConsumer<ServerPlayerEntity, HeistCraftConfig> sender) {
    this.sender = sender;
  }

  public static ServerConfigBroadcaster playNetworking() {
    return new ServerConfigBroadcaster(
        (player, config) -> ServerPlayNetworking.send(player, new SyncServerConfigPayload(config)));
  }

  public void sendTo(final ServerPlayerEntity player, final HeistCraftConfig config) {
    sender.accept(player, config);
  }

  public void broadcast(
      final Collection<ServerPlayerEntity> players, final HeistCraftConfig config) {
    for (final ServerPlayerEntity player : players) {
      sendTo(player, config);
    }
  }
}
