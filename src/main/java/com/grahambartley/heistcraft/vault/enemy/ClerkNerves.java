package com.grahambartley.heistcraft.vault.enemy;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

final class ClerkNerves {

  static final int FRIGHT_TICKS = 100;

  private final Map<UUID, Long> frightenedUntil = new HashMap<>();

  void saw(final UUID player, final long now) {
    frightenedUntil.values().removeIf(until -> until <= now);
    frightenedUntil.put(player, now + FRIGHT_TICKS);
  }

  boolean fears(final UUID player, final long now) {
    return now < frightenedUntil.getOrDefault(player, now);
  }
}
