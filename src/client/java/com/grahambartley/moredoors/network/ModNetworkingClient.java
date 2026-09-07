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
    ClientPlayConnectionEvents.DISCONNECT.register(
        (handler, client) -> MoreDoorsClient.serverConfig().clear());
  }
}
