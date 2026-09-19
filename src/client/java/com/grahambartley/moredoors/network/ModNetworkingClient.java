package com.grahambartley.moredoors.network;

import com.grahambartley.moredoors.MoreDoorsClient;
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
        PickProgressPayload.ID,
        (payload, context) -> {
          if (context.player().currentScreenHandler instanceof LockpickingScreenHandler handler) {
            handler.reportProgress(payload.pinsSet(), payload.outcome());
          }
        });
    ClientPlayConnectionEvents.DISCONNECT.register(
        (handler, client) -> {
          MoreDoorsClient.serverConfig().clear();
          MoreDoorsClient.doorLocks().clear();
          MoreDoorsClient.picking().clear();
        });
  }
}
