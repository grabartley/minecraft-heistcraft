package com.grahambartley.heistcraft.config;

import java.util.function.Consumer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.WorldSavePath;

public final class ServerConfigLoader {

  private ServerConfigLoader() {}

  public static ConfigPaths pathsFor(final MinecraftServer server) {
    return new ConfigPaths(server.getSavePath(WorldSavePath.ROOT).normalize());
  }

  public static ServerConfigService serviceFor(
      final MinecraftServer server, final Consumer<HeistCraftConfig> onChanged) {
    final ServerConfigService service = new ServerConfigService(pathsFor(server), onChanged);
    service.load();
    return service;
  }
}
