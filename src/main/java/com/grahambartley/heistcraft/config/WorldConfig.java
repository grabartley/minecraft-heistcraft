package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.WorldSettings;

public final class WorldConfig {

  private static final ConfigSource SOURCE =
      new ConfigSource(() -> WorldSettings.values(HeistCraftConfig.SPEC));

  private WorldConfig() {}

  public static HeistCraftConfig current() {
    return SOURCE.current();
  }
}
