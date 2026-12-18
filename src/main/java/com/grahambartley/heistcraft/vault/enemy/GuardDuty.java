package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.vault.heat.HeatBand;

public enum GuardDuty {
  ROUTE,
  INVESTIGATE,
  HUNT;

  public static GuardDuty of(final HeatBand band, final boolean heardNoise, final boolean lured) {
    if (band.atLeast(HeatBand.ALARM)) {
      return HUNT;
    }
    return lured || band == HeatBand.STIRRING && heardNoise ? INVESTIGATE : ROUTE;
  }
}
