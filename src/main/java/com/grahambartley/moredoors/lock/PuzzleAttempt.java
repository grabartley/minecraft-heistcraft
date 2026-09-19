package com.grahambartley.moredoors.lock;

import java.util.UUID;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public record PuzzleAttempt(
    UUID lockId,
    BlockPos anchor,
    Vec3d origin,
    PickPuzzle puzzle,
    int pinsSet,
    long lastSubmitTick) {

  public static final long COOLDOWN_TICKS = 4;

  public PuzzleAttempt {
    if (lockId == null || anchor == null || origin == null || puzzle == null) {
      throw new IllegalArgumentException(
          "A puzzle attempt needs a lock, a door, a player, and a puzzle");
    }
    pinsSet = Math.clamp((long) pinsSet, 0, puzzle.pins());
  }

  public static PuzzleAttempt starting(
      final UUID lockId, final BlockPos anchor, final Vec3d origin, final PickPuzzle puzzle) {
    return new PuzzleAttempt(lockId, anchor, origin, puzzle, 0, Long.MIN_VALUE);
  }

  public boolean strayedFrom(final Vec3d where, final double allowance) {
    return where == null || origin.squaredDistanceTo(where) > allowance * allowance;
  }

  public boolean canSubmitAt(final long tick) {
    return lastSubmitTick == Long.MIN_VALUE || tick - lastSubmitTick >= COOLDOWN_TICKS;
  }

  public PuzzleAttempt submittedAt(final long tick) {
    return new PuzzleAttempt(lockId, anchor, origin, puzzle, pinsSet, tick);
  }

  public PinOutcome judge(final int pin, final int position) {
    if (pin != pinsSet || !puzzle.accepts(pin, position)) {
      return PinOutcome.BINDING;
    }
    return pinsSet + 1 >= puzzle.pins() ? PinOutcome.SOLVED : PinOutcome.SET;
  }

  public PuzzleAttempt advanced() {
    return new PuzzleAttempt(lockId, anchor, origin, puzzle, pinsSet + 1, lastSubmitTick);
  }
}
