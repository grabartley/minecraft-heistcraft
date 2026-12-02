package com.grahambartley.heistcraft.vault.failsafe;

import java.util.Optional;

public final class ItemRescues {

  private static ItemRescue installed;

  private ItemRescues() {}

  public static void install(final ItemRescue rescue) {
    installed = rescue;
  }

  public static Optional<ItemRescue> installed() {
    return Optional.ofNullable(installed);
  }
}
