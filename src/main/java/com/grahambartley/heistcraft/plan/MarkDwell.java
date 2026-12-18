package com.grahambartley.heistcraft.plan;

import java.util.Optional;
import java.util.UUID;

public final class MarkDwell {

  public static final int MARK_TICKS = 20;

  private UUID target;
  private int ticks;

  public Optional<UUID> advance(final Optional<UUID> sighted) {
    if (sighted.isEmpty() || !sighted.get().equals(target)) {
      target = sighted.orElse(null);
      ticks = sighted.isPresent() ? 1 : 0;
    } else {
      ticks++;
    }
    return ticks == MARK_TICKS ? Optional.of(target) : Optional.empty();
  }

  public int ticks() {
    return ticks;
  }
}
