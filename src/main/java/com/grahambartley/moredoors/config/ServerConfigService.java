package com.grahambartley.moredoors.config;

import com.grahambartley.moredoors.MoreDoors;
import java.time.Instant;
import java.util.function.Consumer;

public final class ServerConfigService {

  private final ConfigPaths paths;
  private final Consumer<MoreDoorsConfig> onChanged;

  private volatile MoreDoorsConfig config = MoreDoorsConfig.DEFAULT;

  public ServerConfigService(final ConfigPaths paths, final Consumer<MoreDoorsConfig> onChanged) {
    this.paths = paths;
    this.onChanged = onChanged;
  }

  public MoreDoorsConfig get() {
    return config;
  }

  void load() {
    config = ConfigFile.load(paths, Instant.now());
    MoreDoors.LOGGER.info("More Doors server config loaded from {}", paths.getServerConfigPath());
  }

  public synchronized boolean update(final MoreDoorsConfig updated) {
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
