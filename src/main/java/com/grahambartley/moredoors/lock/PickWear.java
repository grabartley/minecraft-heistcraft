package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.config.PickTier;

public final class PickWear {

  public static final int LETTING_GO = 4;

  private PickWear() {}

  public static int strainOn(final PickTier tier) {
    return switch (tier) {
      case GOLD -> 1;
      case COPPER -> 1;
      case IRON -> 2;
      case DIAMOND -> 3;
    };
  }
}
