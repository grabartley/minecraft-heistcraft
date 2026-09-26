package com.grahambartley.moredoors.lock;

public record PickTension(int position, boolean held, int settling, int straining) {

  public static final int TICKS_TO_SET = 10;
  public static final int TICKS_TO_STRAIN = 14;

  public static final PickTension SLACK = new PickTension(0, false, 0, 0);

  public PickTension {
    position = Math.clamp((long) position, 0, PuzzleDifficulty.TRACK_LENGTH);
    settling = Math.max(settling, 0);
    straining = Math.max(straining, 0);
  }

  public PickTension movedTo(final int where, final boolean nowHeld) {
    final boolean steady = nowHeld && where == position;
    return new PickTension(where, nowHeld, steady ? settling : 0, nowHeld ? straining : 0);
  }

  public PickTension worked(final PinFeel feel) {
    if (!held) {
      return new PickTension(position, false, 0, 0);
    }
    return feel == PinFeel.BINDING
        ? new PickTension(position, true, settling + 1, 0)
        : new PickTension(position, true, 0, straining + 1);
  }

  public boolean hasSet() {
    return held && settling >= TICKS_TO_SET;
  }

  public boolean hasStrained() {
    return held && straining >= TICKS_TO_STRAIN;
  }

  public PickTension eased() {
    return new PickTension(position, held, 0, 0);
  }

  public float settleProgress() {
    return Math.clamp((float) settling / TICKS_TO_SET, 0.0f, 1.0f);
  }
}
