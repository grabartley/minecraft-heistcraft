package com.grahambartley.moredoors.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class ModNetworking {

  private ModNetworking() {}

  public static void registerPayloads() {
    PayloadTypeRegistry.playS2C()
        .register(SyncServerConfigPayload.ID, SyncServerConfigPayload.CODEC);
    PayloadTypeRegistry.playS2C().register(DoorLockSyncPayload.ID, DoorLockSyncPayload.CODEC);
    PayloadTypeRegistry.playS2C().register(CamouflageSyncPayload.ID, CamouflageSyncPayload.CODEC);
    PayloadTypeRegistry.playS2C().register(PickingSyncPayload.ID, PickingSyncPayload.CODEC);
    PayloadTypeRegistry.playS2C().register(PickFeelPayload.ID, PickFeelPayload.CODEC);
    PayloadTypeRegistry.playS2C().register(RangedSoundPayload.ID, RangedSoundPayload.CODEC);
    PayloadTypeRegistry.playS2C().register(VaultBandPayload.ID, VaultBandPayload.CODEC);
    PayloadTypeRegistry.playS2C().register(VaultHeatPayload.ID, VaultHeatPayload.CODEC);
    PayloadTypeRegistry.playS2C().register(DoorSwingPayload.ID, DoorSwingPayload.CODEC);
    PayloadTypeRegistry.playC2S().register(PickControlPayload.ID, PickControlPayload.CODEC);
    PayloadTypeRegistry.playC2S().register(ConfigEditPayload.ID, ConfigEditPayload.CODEC);
  }
}
