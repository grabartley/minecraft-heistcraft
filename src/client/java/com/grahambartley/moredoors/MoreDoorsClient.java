package com.grahambartley.moredoors;

import com.grahambartley.moredoors.client.config.ClientStateManager;
import com.grahambartley.moredoors.client.config.ClientStatePaths;
import com.grahambartley.moredoors.client.config.SyncedServerConfig;
import com.grahambartley.moredoors.client.registry.DoorRenderLayers;
import com.grahambartley.moredoors.network.ModNetworkingClient;
import com.grahambartley.moredoors.registry.ModDoors;
import net.fabricmc.api.ClientModInitializer;

public class MoreDoorsClient implements ClientModInitializer {

  private static final SyncedServerConfig serverConfig = new SyncedServerConfig();

  private static ClientStateManager clientState;

  public static ClientStateManager clientState() {
    return clientState;
  }

  public static SyncedServerConfig serverConfig() {
    return serverConfig;
  }

  @Override
  public void onInitializeClient() {
    clientState = new ClientStateManager(ClientStatePaths.defaultPath());
    clientState.load();
    ModNetworkingClient.registerReceivers();
    DoorRenderLayers.register(ModDoors.doors());
  }
}
