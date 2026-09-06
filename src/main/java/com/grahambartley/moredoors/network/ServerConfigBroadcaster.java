package com.grahambartley.moredoors.network;

import com.grahambartley.moredoors.config.MoreDoorsConfig;
import java.util.Collection;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;

public final class ServerConfigBroadcaster {

  private final BiConsumer<ServerPlayerEntity, MoreDoorsConfig> sender;

  public ServerConfigBroadcaster(final BiConsumer<ServerPlayerEntity, MoreDoorsConfig> sender) {
    this.sender = sender;
  }

  public static ServerConfigBroadcaster playNetworking() {
    return new ServerConfigBroadcaster(
        (player, config) -> ServerPlayNetworking.send(player, new SyncServerConfigPayload(config)));
  }

  public void sendTo(final ServerPlayerEntity player, final MoreDoorsConfig config) {
    if (player == null || config == null) {
      return;
    }
    sender.accept(player, config);
  }

  public void broadcast(
      final Collection<ServerPlayerEntity> players, final MoreDoorsConfig config) {
    if (players == null) {
      return;
    }
    for (final ServerPlayerEntity player : players) {
      sendTo(player, config);
    }
  }
}
