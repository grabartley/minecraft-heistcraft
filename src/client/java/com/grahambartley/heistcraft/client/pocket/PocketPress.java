package com.grahambartley.heistcraft.client.pocket;

import com.grahambartley.heistcraft.network.PocketHoldPayload;

final class PocketPress {

  private int target = PocketHoldPayload.NOBODY;
  private boolean spent;

  int target() {
    return target;
  }

  boolean takesUse() {
    return spent || target != PocketHoldPayload.NOBODY;
  }

  boolean begin(final int guard) {
    if (takesUse() || guard == PocketHoldPayload.NOBODY) {
      return false;
    }
    target = guard;
    return true;
  }

  boolean release() {
    final boolean wasHolding = target != PocketHoldPayload.NOBODY;
    target = PocketHoldPayload.NOBODY;
    spent = false;
    return wasHolding;
  }

  void over() {
    if (target != PocketHoldPayload.NOBODY) {
      target = PocketHoldPayload.NOBODY;
      spent = true;
    }
  }
}
