package com.grahambartley.heistcraft.client.gui;

import com.grahambartley.heistcraft.lock.pick.PickPuzzle;
import java.util.Optional;

public final class PickCues {

  public static final int CREAK_EVERY = 4;
  public static final int SWEEP_EVERY = 6;
  public static final float SWEEP_VOLUME = 0.12f;
  public static final float SWEEP_PITCH = 1.4f;
  public static final float TURN_VOLUME = 0.3f;
  public static final float TURN_LOWEST = 0.8f;
  public static final float TURN_RANGE = 0.8f;
  public static final float CREAK_VOLUME = 0.5f;
  public static final float CREAK_LOWEST = 0.5f;
  public static final float CREAK_RANGE = 0.5f;

  private PickCues() {}

  public static Optional<Cue> sweep(final int angleBefore, final int angleNow, final int tick) {
    if (angleBefore == angleNow || tick % SWEEP_EVERY != 0) {
      return Optional.empty();
    }
    return Optional.of(new Cue(SWEEP_VOLUME, SWEEP_PITCH));
  }

  public static Optional<Cue> turn(final int turnBefore, final int turnNow) {
    if (turnNow <= turnBefore) {
      return Optional.empty();
    }
    final float pitch = TURN_LOWEST + TURN_RANGE * turnNow / PickPuzzle.OPEN_TURN;
    return Optional.of(new Cue(TURN_VOLUME, pitch));
  }

  public static Optional<Cue> creak(
      final float strainBefore, final float strainNow, final int tick) {
    if (strainNow <= strainBefore || tick % CREAK_EVERY != 0) {
      return Optional.empty();
    }
    return Optional.of(new Cue(CREAK_VOLUME, CREAK_LOWEST + CREAK_RANGE * strainNow));
  }

  public record Cue(float volume, float pitch) {}
}
