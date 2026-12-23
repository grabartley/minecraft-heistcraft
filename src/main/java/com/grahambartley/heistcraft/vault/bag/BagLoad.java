package com.grahambartley.heistcraft.vault.bag;

public final class BagLoad {

  public static final int CAPACITY = 100;
  public static final int HEAVY_FROM = 10;
  private static final int LIGHTEST = 1;
  private static final int HEAVIEST_UNLISTED = 8;
  private static final int FULL_STACK = 64;

  private BagLoad() {}

  public static boolean isHeavy(final int weightEach) {
    return weightEach >= HEAVY_FROM;
  }

  public static int unlistedWeight(final int maxCount) {
    return Math.clamp(FULL_STACK / maxCount, LIGHTEST, HEAVIEST_UNLISTED);
  }

  public static int roomFor(final int held, final int weightEach, final int count) {
    return Math.clamp((CAPACITY - held) / weightEach, 0, count);
  }
}
