package com.grahambartley.heistcraft.vault.heat;

import java.util.Locale;

public enum CleanRun {
  ON,
  SLIPPING,
  BLOWN,
  BANKED;

  public static CleanRun of(final HeatBand band, final boolean banked) {
    if (banked) {
      return BANKED;
    }
    return switch (band) {
      case QUIET -> ON;
      case STIRRING -> SLIPPING;
      case ALARM, FAILSAFE -> BLOWN;
    };
  }

  public String key() {
    return name().toLowerCase(Locale.ROOT);
  }
}
