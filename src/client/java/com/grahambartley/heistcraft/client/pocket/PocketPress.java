package com.grahambartley.heistcraft.client.pocket;

import com.grahambartley.heistcraft.network.PocketHoldPayload;

final class PocketPress {

  private int number;
  private int target = PocketHoldPayload.NOBODY;
  private boolean answered;
  private boolean spent;

  int number() {
    return number;
  }

  int target() {
    return target;
  }

  boolean takesUse() {
    return spent || holding();
  }

  boolean holds(final int press) {
    return holding() && press == number;
  }

  boolean begin(final int guard) {
    if (answered) {
      return false;
    }
    answered = true;
    if (guard == PocketHoldPayload.NOBODY) {
      return false;
    }
    target = guard;
    number++;
    return true;
  }

  boolean release() {
    final boolean wasHolding = holding();
    target = PocketHoldPayload.NOBODY;
    answered = false;
    spent = false;
    return wasHolding;
  }

  void over() {
    if (holding()) {
      target = PocketHoldPayload.NOBODY;
      spent = true;
    }
  }

  private boolean holding() {
    return target != PocketHoldPayload.NOBODY;
  }
}
