package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.time.GameDays;
import java.util.Optional;

final class ShiftClock {

  private static final long DUSK = 13_000L;
  private static final long CHANGES_PER_DAY = 2L;
  private static final long BEGINS_WITHIN_TICKS = 20L;
  private static final long NONE = Long.MIN_VALUE;
  private static final long UNSEEN = NONE + 1L;

  private long under = UNSEEN;
  private long startedAt = NONE;

  void tick(final long now, final long timeOfDay) {
    final long latest = latestChange(timeOfDay);
    final long current = timeOfDay - timeOf(latest) < BEGINS_WITHIN_TICKS ? latest : NONE;
    if (current != NONE && current != under && under != UNSEEN) {
      startedAt = now;
    }
    under = current;
  }

  Optional<ShiftBreak> beginning(final long now) {
    return startedAt != NONE && now - startedAt < BEGINS_WITHIN_TICKS
        ? Optional.of(new ShiftBreak(startedAt))
        : Optional.empty();
  }

  static long next(final long timeOfDay) {
    return timeOf(latestChange(timeOfDay) + 1);
  }

  private static long latestChange(final long timeOfDay) {
    final long dawn = Math.floorDiv(timeOfDay, GameDays.TICKS_PER_DAY) * CHANGES_PER_DAY;
    return Math.floorMod(timeOfDay, GameDays.TICKS_PER_DAY) >= DUSK ? dawn + 1 : dawn;
  }

  private static long timeOf(final long change) {
    final long dawn = Math.floorDiv(change, CHANGES_PER_DAY) * GameDays.TICKS_PER_DAY;
    return Math.floorMod(change, CHANGES_PER_DAY) == 0 ? dawn : dawn + DUSK;
  }
}
