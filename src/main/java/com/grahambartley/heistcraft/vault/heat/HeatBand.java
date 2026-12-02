package com.grahambartley.heistcraft.vault.heat;

import com.grahambartley.heistcraft.config.VaultConfig;
import java.util.Locale;
import net.minecraft.util.StringIdentifiable;

public enum HeatBand implements StringIdentifiable {
  QUIET,
  STIRRING,
  ALARM,
  FAILSAFE;

  public static final int MAX_HEAT = 100;

  public static HeatBand of(final int heat, final VaultConfig config) {
    if (heat >= config.heatFailsafe()) {
      return FAILSAFE;
    }
    if (heat >= config.heatAlarm()) {
      return ALARM;
    }
    return heat >= config.heatStirring() ? STIRRING : QUIET;
  }

  @Override
  public String asString() {
    return name().toLowerCase(Locale.ROOT);
  }

  public boolean atLeast(final HeatBand other) {
    return ordinal() >= other.ordinal();
  }

  public static int floorOf(final HeatBand band, final VaultConfig config) {
    return switch (band) {
      case QUIET -> 0;
      case STIRRING -> config.heatStirring();
      case ALARM -> config.heatAlarm();
      case FAILSAFE -> config.heatFailsafe();
    };
  }
}
