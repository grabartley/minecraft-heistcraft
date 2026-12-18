package com.grahambartley.heistcraft.stun;

public final class StunClock {

  private StunClock() {}

  public static long until(final long now, final int ticks, final long current) {
    return Math.max(current, now + Math.max(0, ticks));
  }

  public static boolean active(final long now, final long until) {
    return now < until;
  }
}
