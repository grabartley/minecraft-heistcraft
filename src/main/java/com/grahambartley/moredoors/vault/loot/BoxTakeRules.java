package com.grahambartley.moredoors.vault.loot;

import com.grahambartley.moredoors.vault.heat.HeatBand;

public record BoxTakeRules(boolean extraBox, boolean topPrize, boolean cleanRun) {

  public static BoxTakeRules of(
      final DepositBoxKind kind, final HeatBand bandBefore, final int boxesBefore) {
    final boolean topPrize = kind == DepositBoxKind.TOP;
    return new BoxTakeRules(boxesBefore > 0, topPrize, topPrize && bandBefore == HeatBand.QUIET);
  }
}
