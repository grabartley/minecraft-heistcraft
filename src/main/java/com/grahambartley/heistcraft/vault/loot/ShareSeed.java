package com.grahambartley.heistcraft.vault.loot;

import java.util.UUID;

public final class ShareSeed {

  private static final long MIX = 0x9E3779B97F4A7C15L;
  private static final int HALF = 32;

  private ShareSeed() {}

  public static long of(final long site, final int run, final long box, final UUID owner) {
    long seed = stir(site);
    seed = stir(seed ^ run);
    seed = stir(seed ^ box);
    seed = stir(seed ^ owner.getMostSignificantBits());
    return stir(seed ^ owner.getLeastSignificantBits());
  }

  private static long stir(final long value) {
    final long mixed = (value + MIX) * MIX;
    return mixed ^ (mixed >>> HALF);
  }
}
