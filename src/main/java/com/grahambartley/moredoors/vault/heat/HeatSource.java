package com.grahambartley.moredoors.vault.heat;

import com.grahambartley.moredoors.lock.LockMetal;
import java.util.Locale;

public enum HeatSource {
  SLIP(0),
  GAVE_UP(6),
  SNAPPED_PICK(20),
  SEEN(15),
  TRIPWIRE(12),
  LOUD_MOVEMENT(1),
  EXTRA_BOX(8),
  SCULK_NOISE(6),
  FOUND_OPEN(6),
  BELL_RUNG(0),
  DRILL(0),
  TOP_PRIZE(0),
  AUDITOR(0);

  private final int heat;

  HeatSource(final int heat) {
    this.heat = heat;
  }

  public int heat() {
    return heat;
  }

  public String key() {
    return name().toLowerCase(Locale.ROOT);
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
