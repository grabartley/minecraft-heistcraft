package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.config.ServerConfigHolder;

public final class KeyringCapacity {

  private KeyringCapacity() {}

  public static int current() {
    return ServerConfigHolder.current().locks().keyringCapacity();
  }
}
