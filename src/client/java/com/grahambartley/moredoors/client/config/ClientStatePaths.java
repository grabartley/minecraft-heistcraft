package com.grahambartley.moredoors.client.config;

import com.grahambartley.moredoors.MoreDoors;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class ClientStatePaths {

  private static final String CLIENT_STATE_FILE = "client-state.json";

  private ClientStatePaths() {}

  public static Path in(final Path configDirectory) {
    return configDirectory.resolve(MoreDoors.MOD_ID).resolve(CLIENT_STATE_FILE);
  }

  public static Path defaultPath() {
    return in(FabricLoader.getInstance().getConfigDir());
  }
}
