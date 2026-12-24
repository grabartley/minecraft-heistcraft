package com.grahambartley.heistcraft.client.hold;

public final class HoldFill {

  private int needed;
  private int ticks;

  public void start(final int ticksNeeded) {
    start(ticksNeeded, 0);
  }

  public void start(final int ticksNeeded, final int ticksHeld) {
    needed = ticksNeeded;
    ticks = Math.min(ticksHeld, ticksNeeded);
  }

  public void clear() {
    start(0);
  }

  public void tick() {
    if (ticks < needed) {
      ticks++;
    }
  }

  public boolean showing() {
    return needed > 0;
  }

  public float progress(final float tickDelta) {
    return showing() ? Math.min(1.0f, (ticks + tickDelta) / needed) : 0.0f;
  }
}
