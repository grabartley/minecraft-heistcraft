package com.grahambartley.moredoors.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class ModNetworking {

  private ModNetworking() {}

  public static void registerPayloads() {
    PayloadTypeRegistry.playS2C()
        .register(SyncServerConfigPayload.ID, SyncServerConfigPayload.CODEC);
    PayloadTypeRegistry.playS2C().register(DoorLockSyncPayload.ID, DoorLockSyncPayload.CODEC);
    PayloadTypeRegistry.playS2C().register(PickingSyncPayload.ID, PickingSyncPayload.CODEC);
    PayloadTypeRegistry.playS2C().register(PickFeelPayload.ID, PickFeelPayload.CODEC);
    PayloadTypeRegistry.playC2S().register(PickTensionPayload.ID, PickTensionPayload.CODEC);
  }
}
