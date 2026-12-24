package com.grahambartley.heistcraft.client.pocket;

final class PocketFill {

  private int needed;
  private int ticks;

  void start(final int ticksNeeded) {
    needed = ticksNeeded;
    ticks = 0;
  }

  void clear() {
    start(0);
  }

  void tick() {
    if (ticks < needed) {
      ticks++;
    }
  }

  boolean showing() {
    return needed > 0;
  }

  float progress(final float tickDelta) {
    return showing() ? Math.min(1.0f, (ticks + tickDelta) / needed) : 0.0f;
  }
}
