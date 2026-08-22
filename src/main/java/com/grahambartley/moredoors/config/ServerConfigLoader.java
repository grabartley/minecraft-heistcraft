package com.grahambartley.moredoors.config;

import java.time.Instant;
import net.minecraft.util.WorldSavePath;
import net.minecraft.world.level.storage.LevelStorage;

public final class ServerConfigLoader {

  private ServerConfigLoader() {}

  public static MoreDoorsConfig loadFrom(final LevelStorage.Session session) {
    return ConfigFile.load(pathsFor(session), Instant.now());
  }

  public static ConfigPaths pathsFor(final LevelStorage.Session session) {
    return new ConfigPaths(session.getDirectory(WorldSavePath.ROOT));
  }
}
