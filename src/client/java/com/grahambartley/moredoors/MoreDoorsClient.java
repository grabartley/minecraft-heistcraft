package com.grahambartley.moredoors;

import com.grahambartley.moredoors.client.config.ClientStateManager;
import com.grahambartley.moredoors.client.config.ClientStatePaths;
import com.grahambartley.moredoors.client.registry.DoorRenderLayers;
import com.grahambartley.moredoors.registry.ModDoors;
import net.fabricmc.api.ClientModInitializer;

public class MoreDoorsClient implements ClientModInitializer {

  private static ClientStateManager clientState;

  public static ClientStateManager clientState() {
    return clientState;
  }

  @Override
  public void onInitializeClient() {
    clientState = new ClientStateManager(ClientStatePaths.defaultPath());
    clientState.load();
    DoorRenderLayers.register(ModDoors.doors());
  }
}
