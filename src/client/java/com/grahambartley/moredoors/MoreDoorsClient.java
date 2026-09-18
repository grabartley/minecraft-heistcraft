package com.grahambartley.moredoors;

import com.grahambartley.moredoors.client.config.ClientStateManager;
import com.grahambartley.moredoors.client.config.ClientStatePaths;
import com.grahambartley.moredoors.client.config.SyncedServerConfig;
import com.grahambartley.moredoors.client.lock.ClientDoorLocks;
import com.grahambartley.moredoors.client.lock.DoorLockRenderer;
import com.grahambartley.moredoors.client.registry.DoorRenderLayers;
import com.grahambartley.moredoors.network.ModNetworkingClient;
import com.grahambartley.moredoors.registry.ModDoors;
import net.fabricmc.api.ClientModInitializer;

public class MoreDoorsClient implements ClientModInitializer {

  private static final SyncedServerConfig serverConfig = new SyncedServerConfig();
  private static final ClientDoorLocks doorLocks = new ClientDoorLocks();

  private static ClientStateManager clientState;

  public static ClientStateManager clientState() {
    return clientState;
  }

  public static SyncedServerConfig serverConfig() {
    return serverConfig;
  }

  public static ClientDoorLocks doorLocks() {
    return doorLocks;
  }

  @Override
  public void onInitializeClient() {
    clientState = new ClientStateManager(ClientStatePaths.defaultPath());
    clientState.load();
    ModNetworkingClient.register();
    DoorRenderLayers.register(ModDoors.doors());
    DoorLockRenderer.register();
  }
}
