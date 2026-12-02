package com.grahambartley.heistcraft.locksmith;

import java.util.OptionalInt;

public enum KeyCuttingPlan {
  KEEP,
  ADD,
  REMOVE,
  REPRICE;

  public static KeyCuttingPlan of(
      final boolean enabled, final int emeralds, final OptionalInt offeredAt) {
    if (!enabled) {
      return offeredAt.isPresent() ? REMOVE : KEEP;
    }
    if (offeredAt.isEmpty()) {
      return ADD;
    }
    return offeredAt.getAsInt() == emeralds ? KEEP : REPRICE;
  }
}
