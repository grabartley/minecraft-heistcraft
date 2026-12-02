package com.grahambartley.heistcraft.config;

import java.util.Optional;

public final class ServerConfigHolder {

  private static volatile ServerConfigService service;

  private ServerConfigHolder() {}

  public static void install(final ServerConfigService installed) {
    service = installed;
  }

  public static void clear() {
    service = null;
  }

  public static Optional<ServerConfigService> service() {
    return Optional.ofNullable(service);
  }

  public static HeistCraftConfig current() {
    final ServerConfigService installed = service;
    return installed == null ? HeistCraftConfig.DEFAULT : installed.get();
  }
}
