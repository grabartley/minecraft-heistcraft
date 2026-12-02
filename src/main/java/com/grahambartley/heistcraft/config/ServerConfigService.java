package com.grahambartley.heistcraft.config;

import com.grahambartley.heistcraft.HeistCraft;
import java.time.Instant;
import java.util.function.Consumer;

public final class ServerConfigService {

  private final ConfigPaths paths;
  private final Consumer<HeistCraftConfig> onChanged;

  private volatile HeistCraftConfig config = HeistCraftConfig.DEFAULT;

  public ServerConfigService(final ConfigPaths paths, final Consumer<HeistCraftConfig> onChanged) {
    this.paths = paths;
    this.onChanged = onChanged;
  }

  public HeistCraftConfig get() {
    return config;
  }

  void load() {
    config = ConfigFile.load(paths, Instant.now());
    HeistCraft.LOGGER.info("HeistCraft server config loaded from {}", paths.getServerConfigPath());
  }

  public synchronized boolean update(final HeistCraftConfig updated) {
    if (updated.equals(config)) {
      return true;
    }
    if (!ConfigFile.save(paths, updated)) {
      return false;
    }
    config = updated;
    onChanged.accept(updated);
    return true;
  }
}
