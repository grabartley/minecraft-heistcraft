package com.grahambartley.heistcraft.client.gui.heat;

import com.grahambartley.heistcraft.vault.disguise.SuspicionRules;

public final class SuspicionGauge {

  public static final int UNEASY = 34;
  public static final int WARY = 67;

  private SuspicionGauge() {}

  public static int pixelAt(final int suspicion, final int width) {
    return Math.clamp((long) suspicion * width / SuspicionRules.FULL, 0, width);
  }

  public static int color(final int suspicion) {
    if (suspicion >= WARY) {
      return 0xFFFF5555;
    }
    return suspicion >= UNEASY ? 0xFFFFAA00 : 0xFFAAAAAA;
  }
}
