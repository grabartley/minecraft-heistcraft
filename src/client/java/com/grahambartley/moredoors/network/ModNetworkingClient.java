package com.grahambartley.moredoors.network;

import com.grahambartley.moredoors.MoreDoorsClient;
import com.grahambartley.moredoors.client.gui.heat.VaultHeatHud;
import com.grahambartley.moredoors.client.render.CellRebuilds;
import com.grahambartley.moredoors.client.render.siren.VaultSiren;
import com.grahambartley.moredoors.client.sound.ClientSoundPlayer;
import com.grahambartley.moredoors.menu.LockpickingScreenHandler;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.world.ClientWorld;

public final class ModNetworkingClient {

  private ModNetworkingClient() {}

  public static void register() {
    ClientPlayNetworking.registerGlobalReceiver(
        SyncServerConfigPayload.ID,
        (payload, context) -> MoreDoorsClient.serverConfig().receive(payload.config()));
    ClientPlayNetworking.registerGlobalReceiver(
        DoorLockSyncPayload.ID,
        (payload, context) ->
            MoreDoorsClient.doorLocks().receive(payload.replacesEverything(), payload.entries()));
    ClientPlayNetworking.registerGlobalReceiver(
        CamouflageSyncPayload.ID,
        (payload, context) ->
            CellRebuilds.rebuild(
                context.client().world,
                MoreDoorsClient.camouflage()
                    .receive(payload.replacesEverything(), payload.entries())));
    ClientPlayNetworking.registerGlobalReceiver(
        PickingSyncPayload.ID,
        (payload, context) -> MoreDoorsClient.picking().receive(payload.pickers()));
    ClientPlayNetworking.registerGlobalReceiver(
        PickFeelPayload.ID,
        (payload, context) -> {
          if (context.player().currentScreenHandler instanceof LockpickingScreenHandler handler) {
            handler.reportFeel(payload.turn(), payload.strain(), payload.stuck(), payload.finish());
          }
        });
    ClientPlayNetworking.registerGlobalReceiver(
        VaultBandPayload.ID, (payload, context) -> VaultSiren.receive(payload.band()));
    ClientPlayNetworking.registerGlobalReceiver(
        VaultHeatPayload.ID, (payload, context) -> VaultHeatHud.receive(payload));
    ClientPlayNetworking.registerGlobalReceiver(
        DoorSwingPayload.ID,
        (payload, context) -> {
          final ClientWorld world = context.client().world;
          if (world != null) {
            CellRebuilds.rebuild(
                world,
                MoreDoorsClient.doorSwings().receive(world, payload.swing(), world.getTime()));
          }
        });
    ClientPlayNetworking.registerGlobalReceiver(
        RangedSoundPayload.ID,
        (payload, context) -> ClientSoundPlayer.of(context.client()).playRanged(payload));
    ClientPlayConnectionEvents.DISCONNECT.register(
        (handler, client) -> {
          MoreDoorsClient.serverConfig().clear();
          MoreDoorsClient.doorLocks().clear();
          MoreDoorsClient.camouflage().clear();
          MoreDoorsClient.picking().clear();
          MoreDoorsClient.doorSwings().clear();
        });
  }
}
