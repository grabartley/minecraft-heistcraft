package com.grahambartley.heistcraft.client.config;

import com.grahambartley.heistcraft.config.HeistCraftConfig;

public final class SyncedServerConfig {

  private volatile HeistCraftConfig config = HeistCraftConfig.DEFAULT;

  public HeistCraftConfig get() {
    return config;
  }

  public void receive(final HeistCraftConfig synced) {
    config = synced;
  }

  public void clear() {
    config = HeistCraftConfig.DEFAULT;
  }
}
