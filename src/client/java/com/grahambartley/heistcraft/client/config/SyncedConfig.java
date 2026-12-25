package com.grahambartley.heistcraft.client.config;

import com.grahambartley.heistcraft.config.ConfigSource;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.shared.config.client.api.SyncedSettings;

public final class SyncedConfig {

  private static final ConfigSource SOURCE =
      new ConfigSource(() -> SyncedSettings.values(HeistCraftConfig.SPEC));

  private SyncedConfig() {}

  public static HeistCraftConfig current() {
    return SyncedSettings.received(HeistCraftConfig.SPEC)
        ? SOURCE.current()
        : HeistCraftConfig.DEFAULT;
  }
}
