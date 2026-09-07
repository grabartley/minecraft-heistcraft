package com.grahambartley.moredoors.config;

import java.time.Instant;
import java.util.function.Consumer;

public final class ServerConfigService {

  public static final int OP_PERMISSION_LEVEL = 2;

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
  }

  public boolean update(final MoreDoorsConfig updated) {
    if (updated == null) {
      return false;
    }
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
