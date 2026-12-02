package com.grahambartley.heistcraft.gate;

import com.grahambartley.heistcraft.frame.RefusalReason;
import java.util.Optional;

public final class GateLeverPullDecision {

  private GateLeverPullDecision() {}

  public static Optional<RefusalReason> refusalFor(
      final boolean enabled, final boolean linked, final boolean loaded, final boolean standing) {
    if (!enabled) {
      return Optional.of(RefusalReason.GATE_LEVERS_DISABLED);
    }
    if (!linked) {
      return Optional.of(RefusalReason.GATE_LEVER_UNLINKED);
    }
    if (!loaded) {
      return Optional.of(RefusalReason.GATE_NOT_LOADED);
    }
    return standing ? Optional.empty() : Optional.of(RefusalReason.GATE_MISSING);
  }
}
