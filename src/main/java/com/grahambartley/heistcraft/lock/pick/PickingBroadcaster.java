package com.grahambartley.heistcraft.lock.pick;

import com.grahambartley.heistcraft.network.PickingSyncPayload;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

public final class PickingBroadcaster {

  private static final PickingBroadcaster SHARED = playNetworking();

  private final BiConsumer<ServerPlayerEntity, PickingSyncPayload> sender;

  public PickingBroadcaster(final BiConsumer<ServerPlayerEntity, PickingSyncPayload> sender) {
    this.sender = sender;
  }

  public static PickingBroadcaster playNetworking() {
    return new PickingBroadcaster(
        (player, payload) -> {
          if (ServerPlayNetworking.canSend(player, PickingSyncPayload.ID)) {
            ServerPlayNetworking.send(player, payload);
          }
        });
  }

  public static PickingBroadcaster shared() {
    return SHARED;
  }

  public static PickingSyncPayload payloadFor(final Set<UUID> pickers) {
    return PickingSyncPayload.of(pickers == null ? Set.of() : pickers);
  }

  public void pickersChanged(final MinecraftServer server, final Set<UUID> pickers) {
    final PickingSyncPayload payload = payloadFor(pickers);
    for (final ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
      sender.accept(player, payload);
    }
  }

  public void sendSnapshot(final ServerPlayerEntity player, final Set<UUID> pickers) {
    sender.accept(player, payloadFor(pickers));
  }
}
