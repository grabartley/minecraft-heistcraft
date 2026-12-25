package com.grahambartley.heistcraft.vault.enemy;

import java.util.Optional;

final class ShiftClock {

  private static final long TICKS_PER_DAY = 24_000L;
  private static final long DUSK = 13_000L;
  private static final long CHANGES_PER_DAY = 2L;
  private static final long NONE = Long.MIN_VALUE;

  private long under = NONE;
  private long startedAt = NONE;

  void tick(final long now, final long timeOfDay) {
    final long latest = latestChange(timeOfDay);
    final long elapsed = timeOfDay - timeOf(latest);
    final long current = elapsed < ShiftBreak.LASTS_TICKS ? latest : NONE;
    if (current != NONE && current != under) {
      startedAt = now - elapsed;
    }
    under = current;
  }

  Optional<ShiftBreak> running(final long now) {
    return Optional.of(startedAt)
        .filter(at -> at != NONE)
        .map(ShiftBreak::new)
        .filter(change -> !change.isOver(now));
  }

  static long next(final long timeOfDay) {
    return timeOf(latestChange(timeOfDay) + 1);
  }

  private static long latestChange(final long timeOfDay) {
    final long dawn = Math.floorDiv(timeOfDay, TICKS_PER_DAY) * CHANGES_PER_DAY;
    return Math.floorMod(timeOfDay, TICKS_PER_DAY) >= DUSK ? dawn + 1 : dawn;
  }

  private static long timeOf(final long change) {
    final long dawn = Math.floorDiv(change, CHANGES_PER_DAY) * TICKS_PER_DAY;
    return Math.floorMod(change, CHANGES_PER_DAY) == 0 ? dawn : dawn + DUSK;
  }
}
