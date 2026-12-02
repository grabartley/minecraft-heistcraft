package com.grahambartley.heistcraft.client.gui.heat;

import com.grahambartley.heistcraft.vault.heat.HeatBand;

public final class HeatGauge {

  private HeatGauge() {}

  public static int pixelAt(final int value, final int width) {
    return Math.clamp((long) value * width / HeatBand.MAX_HEAT, 0, width);
  }

  public static int color(final HeatBand band) {
    return switch (band) {
      case QUIET -> 0xFF55FF55;
      case STIRRING -> 0xFFFFFF55;
      case ALARM -> 0xFFFF5555;
      case FAILSAFE -> 0xFFAA0000;
    };
  }
}
