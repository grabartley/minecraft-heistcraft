package com.grahambartley.heistcraft.network;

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
    PayloadTypeRegistry.playS2C().register(CrewSyncPayload.ID, CrewSyncPayload.CODEC);
    PayloadTypeRegistry.playS2C().register(PlanSheetPayload.ID, PlanSheetPayload.CODEC);
    PayloadTypeRegistry.playS2C().register(PlanAnswerPayload.ID, PlanAnswerPayload.CODEC);
    PayloadTypeRegistry.playC2S().register(PlanCommitPayload.ID, PlanCommitPayload.CODEC);
    PayloadTypeRegistry.playS2C().register(HeistResultPayload.ID, HeistResultPayload.CODEC);
    PayloadTypeRegistry.playS2C().register(CoverPayload.ID, CoverPayload.CODEC);
    PayloadTypeRegistry.playS2C().register(GuardMarksPayload.ID, GuardMarksPayload.CODEC);
    PayloadTypeRegistry.playS2C().register(WantedLevelPayload.ID, WantedLevelPayload.CODEC);
    PayloadTypeRegistry.playC2S().register(PickControlPayload.ID, PickControlPayload.CODEC);
    PayloadTypeRegistry.playC2S().register(ConfigEditPayload.ID, ConfigEditPayload.CODEC);
    PayloadTypeRegistry.playC2S().register(PutBodyDownPayload.ID, PutBodyDownPayload.CODEC);
    PayloadTypeRegistry.playS2C().register(DownedPayload.ID, DownedPayload.CODEC);
    PayloadTypeRegistry.playC2S().register(ReviveHoldPayload.ID, ReviveHoldPayload.CODEC);
    PayloadTypeRegistry.playC2S().register(PocketHoldPayload.ID, PocketHoldPayload.CODEC);
    PayloadTypeRegistry.playS2C().register(PocketProgressPayload.ID, PocketProgressPayload.CODEC);
    PayloadTypeRegistry.playS2C().register(GlassCutPayload.ID, GlassCutPayload.CODEC);
  }
}
