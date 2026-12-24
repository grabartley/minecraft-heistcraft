package com.grahambartley.heistcraft.vault.pocket;

public enum PocketFind {
  IMPRESSION,
  STAFF_KEY,
  LOOT;

  static PocketFind of(final boolean waxTablet, final boolean keyLeft) {
    if (waxTablet) {
      return IMPRESSION;
    }
    return keyLeft ? STAFF_KEY : LOOT;
  }
}
