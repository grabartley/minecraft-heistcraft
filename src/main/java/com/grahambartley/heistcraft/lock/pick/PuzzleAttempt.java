package com.grahambartley.heistcraft.lock.pick;

import com.grahambartley.heistcraft.config.PickTier;
import java.util.UUID;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public record PuzzleAttempt(
    UUID lockId,
    RegistryKey<World> world,
    BlockPos anchor,
    Vec3d origin,
    PickPuzzle puzzle,
    PickTier rating,
    PickCondition condition,
    PickControl control,
    int heldAngle,
    int turn,
    int strain,
    int picksLeft,
    PickPause pause) {

  public static final int TURN_PER_TICK = 6;
  public static final int SPRING_PER_TICK = 12;
  public static final int RELOAD_TICKS = 24;

  public PuzzleAttempt {
    if (lockId == null
        || world == null
        || anchor == null
        || origin == null
        || puzzle == null
        || rating == null
        || condition == null) {
      throw new IllegalArgumentException(
          "A puzzle attempt needs a lock, a world, a door, a player, a puzzle, and a rated pick");
    }
    control = control == null ? PickControl.RESTING : control;
    turn = Math.clamp((long) turn, 0, PickPuzzle.OPEN_TURN);
    strain = Math.max(strain, 0);
    picksLeft = Math.max(picksLeft, 1);
    pause = pause == null ? PickPause.NONE : pause;
  }

  public static PuzzleAttempt starting(
      final UUID lockId,
      final RegistryKey<World> world,
      final BlockPos anchor,
      final Vec3d origin,
      final PickPuzzle puzzle,
      final PickTier rating,
      final PickCondition condition,
      final int picks) {
    return new PuzzleAttempt(
        lockId,
        world,
        anchor,
        origin,
        puzzle,
        rating,
        condition,
        PickControl.RESTING,
        0,
        0,
        0,
        picks,
        PickPause.NONE);
  }

  public boolean isIn(final ServerWorld candidate) {
    return candidate != null && world.equals(candidate.getRegistryKey());
  }

  public boolean strayedFrom(final Vec3d where, final double allowance) {
    return where == null || origin.squaredDistanceTo(where) > allowance * allowance;
  }

  public PuzzleAttempt steer(final PickControl next) {
    return with(next == null ? PickControl.RESTING : next, heldAngle, turn, strain);
  }

  public PuzzleAttempt worked() {
    final int angle = turn > 0 ? heldAngle : control.angle();
    if (!control.turning()) {
      return with(control, angle, Math.max(turn - SPRING_PER_TICK, 0), strain);
    }
    final int limit = puzzle.turnLimit(angle);
    if (turn < limit) {
      return with(control, angle, Math.min(turn + TURN_PER_TICK, limit), strain);
    }
    return with(control, angle, turn, strain + 1);
  }

  public boolean isSolved() {
    return turn >= PickPuzzle.OPEN_TURN;
  }

  public boolean isStuck() {
    return control.turning() && !isSolved() && turn > 0 && turn >= puzzle.turnLimit(heldAngle);
  }

  public boolean hasSnapped() {
    return strain >= strainLimit();
  }

  public int strainLimit() {
    return PickWear.strainLimit(puzzle.difficulty(), condition);
  }

  public boolean isPaused() {
    return pause.isRunning();
  }

  boolean isReloading() {
    return isPaused() && pause.reason() == PickFinish.RELOADING;
  }

  public PuzzleAttempt reloading(
      final PuzzleDifficulty nextDifficulty,
      final PickTier nextRating,
      final PickCondition nextCondition) {
    return new PuzzleAttempt(
        lockId,
        world,
        anchor,
        origin,
        new PickPuzzle(puzzle.sweetSpot(), nextDifficulty),
        nextRating,
        nextCondition,
        PickControl.RESTING,
        0,
        0,
        0,
        picksLeft,
        new PickPause(PickFinish.RELOADING, RELOAD_TICKS));
  }

  public boolean hasPicksLeft() {
    return picksLeft > 1;
  }

  public PuzzleAttempt pickedOnce(final PickPuzzle next) {
    return new PuzzleAttempt(
        lockId,
        world,
        anchor,
        origin,
        next,
        rating,
        condition,
        PickControl.RESTING,
        0,
        0,
        strain,
        picksLeft - 1,
        new PickPause(PickFinish.HALF_DONE, RELOAD_TICKS));
  }

  public PuzzleAttempt pauseTicked() {
    return new PuzzleAttempt(
        lockId,
        world,
        anchor,
        origin,
        puzzle,
        rating,
        condition,
        PickControl.RESTING,
        0,
        0,
        strain,
        picksLeft,
        pause.ticked());
  }

  public PuzzleAttempt eased(final int amount) {
    return with(control, heldAngle, turn, strain - Math.max(amount, 0));
  }

  public int leftoverWear() {
    return PickWear.leftOver(strain, strainLimit(), condition);
  }

  public float strainProgress() {
    return Math.clamp((float) strain / strainLimit(), 0.0f, 1.0f);
  }

  public float shownStrain() {
    return PickWear.shownStrain(strain, puzzle.difficulty(), condition);
  }

  private PuzzleAttempt with(
      final PickControl replacement,
      final int replacementAngle,
      final int replacementTurn,
      final int replacementStrain) {
    return new PuzzleAttempt(
        lockId,
        world,
        anchor,
        origin,
        puzzle,
        rating,
        condition,
        replacement,
        replacementAngle,
        replacementTurn,
        replacementStrain,
        picksLeft,
        pause);
  }
}
