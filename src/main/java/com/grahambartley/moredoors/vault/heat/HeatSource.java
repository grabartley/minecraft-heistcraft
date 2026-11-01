package com.grahambartley.moredoors.vault.heat;

import com.grahambartley.moredoors.lock.LockMetal;

public enum HeatSource {
  SLIP(0),
  GAVE_UP(6),
  SNAPPED_PICK(20),
  SEEN(15),
  TRIPWIRE(12),
  LOUD_MOVEMENT(1),
  EXTRA_BOX(8),
  SCULK_NOISE(6);

  private final int heat;

  HeatSource(final int heat) {
    this.heat = heat;
  }

  public int heat() {
    return heat;
  }

  public static int slipHeat(final LockMetal metal) {
    return switch (metal) {
      case GOLD -> 5;
      case COPPER -> 7;
      case IRON -> 10;
      case DIAMOND, NETHERITE -> 14;
    };
  }
}
