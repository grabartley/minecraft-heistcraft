package com.grahambartley.moredoors.client.config;

import com.grahambartley.moredoors.config.MoreDoorsConfig;

public final class SyncedServerConfig {

  private volatile MoreDoorsConfig config = MoreDoorsConfig.DEFAULT;

  public MoreDoorsConfig get() {
    return config;
  }

  public void receive(final MoreDoorsConfig synced) {
    config = synced == null ? MoreDoorsConfig.DEFAULT : synced;
  }

  public void clear() {
    config = MoreDoorsConfig.DEFAULT;
  }
}
