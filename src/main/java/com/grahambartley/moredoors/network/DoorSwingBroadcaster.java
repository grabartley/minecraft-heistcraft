package com.grahambartley.moredoors.network;

import com.grahambartley.moredoors.structure.DoorSwing;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class DoorSwingBroadcaster {

  private static final DoorSwingBroadcaster SHARED = playNetworking();

  private final BiConsumer<ServerPlayerEntity, DoorSwingPayload> sender;

  public DoorSwingBroadcaster(final BiConsumer<ServerPlayerEntity, DoorSwingPayload> sender) {
    this.sender = sender;
  }

  public static DoorSwingBroadcaster playNetworking() {
    return new DoorSwingBroadcaster(
        (player, payload) -> {
          if (ServerPlayNetworking.canSend(player, DoorSwingPayload.ID)) {
            ServerPlayNetworking.send(player, payload);
          }
        });
  }

  public static DoorSwingBroadcaster shared() {
    return SHARED;
  }

  public void swung(final ServerWorld world, final DoorSwing swing) {
    if (swing.isEmpty()) {
      return;
    }
    final DoorSwingPayload payload = new DoorSwingPayload(swing);
    for (final ServerPlayerEntity player : PlayerLookup.tracking(world, swing.key())) {
      sender.accept(player, payload);
    }
  }
}
