package com.grahambartley.heistcraft.vault.enemy;

import java.util.Locale;

public enum EnemyCue {
  FOOTSTEP,
  HEAVY_STEP,
  ARMOUR_CLANK,
  KEY_JINGLE,
  KEY_SCATTER,
  PAPER_RUSTLE,
  PAPER_SCATTER,
  COIN_CLINK,
  COIN_SCATTER;

  public static EnemyCue named(final String name) {
    return valueOf(name.toUpperCase(Locale.ROOT));
  }
}
