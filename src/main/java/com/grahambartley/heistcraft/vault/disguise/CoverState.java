package com.grahambartley.heistcraft.vault.disguise;

import java.util.Locale;

public enum CoverState {
  NONE,
  HELD,
  BLOWN;

  public String key() {
    return name().toLowerCase(Locale.ROOT);
  }
}
