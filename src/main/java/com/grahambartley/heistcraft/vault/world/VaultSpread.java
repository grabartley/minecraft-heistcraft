package com.grahambartley.heistcraft.vault.world;

public final class VaultSpread {

  private static final int PERCENT = 100;

  private VaultSpread() {}

  public static int scaled(final int chunks, final int globalPercent, final int ownPercent) {
    return Math.max(1, (int) ((long) chunks * globalPercent * ownPercent / (PERCENT * PERCENT)));
  }

  public static int separation(final int spacing, final int separation) {
    return Math.clamp(separation, 0, spacing - 1);
  }
}
