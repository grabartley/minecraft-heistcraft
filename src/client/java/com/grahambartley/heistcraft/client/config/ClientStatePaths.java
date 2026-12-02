package com.grahambartley.heistcraft.client.config;

import com.grahambartley.heistcraft.HeistCraft;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class ClientStatePaths {

  private static final String CLIENT_STATE_FILE = "client-state.json";

  private ClientStatePaths() {}

  public static Path in(final Path configDirectory) {
    return configDirectory.resolve(HeistCraft.MOD_ID).resolve(CLIENT_STATE_FILE);
  }

  public static Path defaultPath() {
    return in(FabricLoader.getInstance().getConfigDir());
  }
}
