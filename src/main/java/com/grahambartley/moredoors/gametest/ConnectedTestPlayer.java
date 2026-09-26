package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.network.SyncServerConfigPayload;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkSide;
import net.minecraft.network.packet.c2s.common.SyncedClientOptions;
import net.minecraft.network.packet.s2c.common.CustomPayloadS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ConnectedClientData;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.TestContext;

public final class ConnectedTestPlayer implements AutoCloseable {

  private static final String PLAYER_NAME = "sync-test-player";

  private final MinecraftServer server;
  private final ServerPlayerEntity player;
  private final EmbeddedChannel channel;

  private ConnectedTestPlayer(
      final MinecraftServer server,
      final ServerPlayerEntity player,
      final EmbeddedChannel channel) {
    this.server = server;
    this.player = player;
    this.channel = channel;
  }

  public static ConnectedTestPlayer join(final TestContext context) {
    final MinecraftServer server = context.getWorld().getServer();
    final GameProfile profile = new GameProfile(UUID.randomUUID(), PLAYER_NAME);
    final ServerPlayerEntity player =
        new ServerPlayerEntity(
            server, context.getWorld(), profile, SyncedClientOptions.createDefault());
    final ClientConnection connection = new ClientConnection(NetworkSide.SERVERBOUND);
    final EmbeddedChannel channel = new EmbeddedChannel(connection);

    server
        .getPlayerManager()
        .onPlayerConnect(connection, player, ConnectedClientData.createDefault(profile, false));

    return new ConnectedTestPlayer(server, player, channel);
  }

  public ServerPlayerEntity player() {
    return player;
  }

  public List<MoreDoorsConfig> receivedConfigs() {
    final List<MoreDoorsConfig> configs = new ArrayList<>();
    for (final Object message : channel.outboundMessages()) {
      if (message instanceof CustomPayloadS2CPacket packet
          && packet.payload() instanceof SyncServerConfigPayload payload) {
        configs.add(payload.config());
      }
    }
    return configs;
  }

  public void forgetReceived() {
    channel.outboundMessages().clear();
  }

  public static void finish(final TestContext context, final ServerPlayerEntity player) {
    leave(context.getWorld().getServer().getPlayerManager(), player);
    context.complete();
  }

  @Override
  public void close() {
    leave(server.getPlayerManager(), player);
  }

  private static void leave(final PlayerManager players, final ServerPlayerEntity player) {
    if (players.getPlayer(player.getUuid()) == player) {
      players.remove(player);
    }
  }
}
