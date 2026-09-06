package com.grahambartley.moredoors.config;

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

  public static MoreDoorsConfig current() {
    final ServerConfigService installed = service;
    return installed == null ? MoreDoorsConfig.DEFAULT : installed.get();
  }
}
