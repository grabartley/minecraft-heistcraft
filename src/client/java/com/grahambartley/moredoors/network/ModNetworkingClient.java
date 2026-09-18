package com.grahambartley.moredoors.network;

import com.grahambartley.moredoors.MoreDoorsClient;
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
    ClientPlayConnectionEvents.DISCONNECT.register(
        (handler, client) -> {
          MoreDoorsClient.serverConfig().clear();
          MoreDoorsClient.doorLocks().clear();
        });
  }
}
