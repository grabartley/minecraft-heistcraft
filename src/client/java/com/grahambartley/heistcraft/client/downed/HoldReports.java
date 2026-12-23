package com.grahambartley.heistcraft.client.downed;

import com.grahambartley.heistcraft.network.ReviveHoldPayload;

final class HoldReports {

  static final int REPEAT_TICKS = 10;

  private int told = ReviveHoldPayload.NOBODY;
  private int sinceTold;

  boolean due(final int target) {
    sinceTold++;
    final boolean held = target != ReviveHoldPayload.NOBODY;
    if (target == told && !(held && sinceTold >= REPEAT_TICKS)) {
      return false;
    }
    told = target;
    sinceTold = 0;
    return true;
  }

  void reset() {
    told = ReviveHoldPayload.NOBODY;
    sinceTold = 0;
  }
}
