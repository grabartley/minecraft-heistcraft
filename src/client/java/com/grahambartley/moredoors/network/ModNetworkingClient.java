package com.grahambartley.moredoors.network;

import com.grahambartley.moredoors.MoreDoorsClient;
import com.grahambartley.moredoors.client.sound.ClientSoundPlayer;
import com.grahambartley.moredoors.menu.LockpickingScreenHandler;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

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
        PickingSyncPayload.ID,
        (payload, context) -> MoreDoorsClient.picking().receive(payload.pickers()));
    ClientPlayNetworking.registerGlobalReceiver(
        PickFeelPayload.ID,
        (payload, context) -> {
          if (context.player().currentScreenHandler instanceof LockpickingScreenHandler handler) {
            handler.reportFeel(
                payload.feel(),
                payload.lift(),
                payload.closeness(),
                payload.strain(),
                payload.setMask());
          }
        });
    ClientPlayNetworking.registerGlobalReceiver(
        RangedSoundPayload.ID,
        (payload, context) -> ClientSoundPlayer.of(context.client()).playRanged(payload));
    ClientPlayConnectionEvents.DISCONNECT.register(
        (handler, client) -> {
          MoreDoorsClient.serverConfig().clear();
          MoreDoorsClient.doorLocks().clear();
          MoreDoorsClient.picking().clear();
        });
  }
}
