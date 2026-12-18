package com.grahambartley.heistcraft.vault.kit.gear;

public final class NoisemakerRing {

  public static final int RINGING_TICKS = 60;
  private static final int TICKS_BETWEEN_RINGS = 10;

  private NoisemakerRing() {}

  public static boolean ringsAt(final int ticksSinceLanding) {
    return ticksSinceLanding >= 0
        && ticksSinceLanding < RINGING_TICKS
        && ticksSinceLanding % TICKS_BETWEEN_RINGS == 0;
  }

  public static boolean highNoteAt(final int ticksSinceLanding) {
    return ticksSinceLanding / TICKS_BETWEEN_RINGS % 2 == 0;
  }

  public static boolean doneAt(final int ticksSinceLanding) {
    return ticksSinceLanding >= RINGING_TICKS;
  }
}
