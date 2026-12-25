package com.grahambartley.heistcraft.vault.enemy;

public record ShiftBreak(long startedAt) {

  private static final long WALKS_OFF_TICKS = 200L;
  private static final long STANDS_EMPTY_TICKS = 200L;
  private static final long WALKS_BACK_TICKS = 200L;
  private static final long WALKS_BACK_AFTER_TICKS = WALKS_OFF_TICKS + STANDS_EMPTY_TICKS;
  private static final long LASTS_TICKS = WALKS_BACK_AFTER_TICKS + WALKS_BACK_TICKS;

  public Phase at(final long now) {
    final long elapsed = now - startedAt;
    if (elapsed >= WALKS_BACK_AFTER_TICKS) {
      return Phase.WALK_BACK;
    }
    return elapsed >= WALKS_OFF_TICKS ? Phase.EMPTY : Phase.WALK_OFF;
  }

  public boolean isOver(final long now) {
    return now - startedAt >= LASTS_TICKS;
  }

  public ShiftBreak cutShort(final long now) {
    return new ShiftBreak(Math.min(startedAt, now - WALKS_BACK_AFTER_TICKS));
  }

  public enum Phase {
    WALK_OFF,
    EMPTY,
    WALK_BACK
  }
}
