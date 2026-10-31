package com.grahambartley.moredoors.lock;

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
    PickControl control,
    int heldAngle,
    int turn,
    int strain) {

  public static final int TURN_PER_TICK = 6;
  public static final int SPRING_PER_TICK = 12;
  public static final int EASING_PER_TICK = 1;

  public PuzzleAttempt {
    if (lockId == null || world == null || anchor == null || origin == null || puzzle == null) {
      throw new IllegalArgumentException(
          "A puzzle attempt needs a lock, a world, a door, a player, and a puzzle");
    }
    control = control == null ? PickControl.RESTING : control;
    turn = Math.clamp((long) turn, 0, PickPuzzle.OPEN_TURN);
    strain = Math.max(strain, 0);
  }

  public static PuzzleAttempt starting(
      final UUID lockId,
      final RegistryKey<World> world,
      final BlockPos anchor,
      final Vec3d origin,
      final PickPuzzle puzzle) {
    return new PuzzleAttempt(lockId, world, anchor, origin, puzzle, PickControl.RESTING, 0, 0, 0);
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
      return with(
          control,
          angle,
          Math.max(turn - SPRING_PER_TICK, 0),
          Math.max(strain - EASING_PER_TICK, 0));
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

  public boolean hasSlipped() {
    return strain >= puzzle.difficulty().ticksToSlip();
  }

  public PuzzleAttempt slipped() {
    return with(control, heldAngle, 0, 0);
  }

  public float strainProgress() {
    return Math.clamp((float) strain / puzzle.difficulty().ticksToSlip(), 0.0f, 1.0f);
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
        replacement,
        replacementAngle,
        replacementTurn,
        replacementStrain);
  }
}
