package com.grahambartley.heistcraft.keyhole;

import com.grahambartley.heistcraft.config.SwitchConfig;

public final class KeyholeUseDecision {

  private KeyholeUseDecision() {}

  public static KeyholeOutcome decide(
      final KeyholeAttempt attempt, final SwitchConfig config, final boolean lockpickingEnabled) {
    if (!config.keyholesEnabled()) {
      return KeyholeOutcome.DISABLED;
    }
    if (!attempt.bound()) {
      return attempt.holdingAKey() ? KeyholeOutcome.BIND : KeyholeOutcome.RATTLE;
    }
    if (attempt.hasMatchingKey()) {
      return attempt.sneaking() && config.keyholeLatchEnabled()
          ? KeyholeOutcome.LATCH
          : KeyholeOutcome.PULSE;
    }
    if (!attempt.holdingALockpick() || !lockpickingEnabled || !config.keyholePickingEnabled()) {
      return KeyholeOutcome.RATTLE;
    }
    return attempt.pickableMetal() ? KeyholeOutcome.PICK : KeyholeOutcome.UNPICKABLE;
  }
}
