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
    int pinsSet,
    boolean overset,
    PickControl control,
    int strain) {

  public static final int TICKS_TO_STRAIN = 20;
  public static final int EASING_PER_TICK = 2;
  public static final int CLOSE_REACH = 6;

  public PuzzleAttempt {
    if (lockId == null || world == null || anchor == null || origin == null || puzzle == null) {
      throw new IllegalArgumentException(
          "A puzzle attempt needs a lock, a world, a door, a player, and a puzzle");
    }
    pinsSet = Math.clamp((long) pinsSet, 0, puzzle.size());
    control = control == null ? PickControl.RESTING : control;
    strain = Math.max(strain, 0);
  }

  public static PuzzleAttempt starting(
      final UUID lockId,
      final RegistryKey<World> world,
      final BlockPos anchor,
      final Vec3d origin,
      final PickPuzzle puzzle) {
    return new PuzzleAttempt(
        lockId, world, anchor, origin, puzzle, 0, false, PickControl.RESTING, 0);
  }

  public boolean isIn(final ServerWorld candidate) {
    return candidate != null && world.equals(candidate.getRegistryKey());
  }

  public boolean strayedFrom(final Vec3d where, final double allowance) {
    return where == null || origin.squaredDistanceTo(where) > allowance * allowance;
  }

  public PinFeel feel() {
    return puzzle.feelOf(control.pin(), control.tension(), pinsSet, overset);
  }

  public boolean isSolved() {
    return pinsSet >= puzzle.size();
  }

  public PuzzleStep steer(final PickControl next) {
    final PickControl steered = next == null ? PickControl.RESTING : next;
    if (steered.isSlack() && (pinsSet > 0 || overset)) {
      return new PuzzleStep(with(steered, 0, false), PickEvent.DROPPED);
    }
    final PuzzleAttempt moved = with(steered, pinsSet, overset);
    if (!liftsTheBindingPin(steered) || moved.feel() != PinFeel.BINDING) {
      return new PuzzleStep(moved, PickEvent.NONE);
    }
    final int shearLine = puzzle.pin(steered.pin()).shearLine();
    if (steered.lift() >= shearLine + puzzle.window()) {
      return new PuzzleStep(with(steered, pinsSet, true), PickEvent.OVERSET);
    }
    if (steered.lift() >= shearLine) {
      return new PuzzleStep(with(steered, pinsSet + 1, false), PickEvent.SET);
    }
    return new PuzzleStep(moved, PickEvent.NONE);
  }

  private boolean liftsTheBindingPin(final PickControl next) {
    return next.pin() == control.pin() && next.lift() > control.lift() && feel() == PinFeel.BINDING;
  }

  public PuzzleAttempt worked() {
    final PinFeel feel = feel();
    final boolean forcing =
        control.isLifting() && (feel == PinFeel.SEIZED || feel == PinFeel.OVERSET);
    return withStrain(forcing ? strain + 1 : strain - EASING_PER_TICK);
  }

  public boolean hasStrained() {
    return strain >= TICKS_TO_STRAIN;
  }

  public PuzzleAttempt eased() {
    return withStrain(0);
  }

  public float strainProgress() {
    return Math.clamp((float) strain / TICKS_TO_STRAIN, 0.0f, 1.0f);
  }

  public int liftShown() {
    return switch (feel()) {
      case SPRINGY, BINDING -> control.lift();
      case SEIZED, SET -> 0;
      case OVERSET -> PuzzleDifficulty.LIFT_TOP;
    };
  }

  public float closeness() {
    if (feel() != PinFeel.BINDING) {
      return 0.0f;
    }
    final int below = puzzle.pin(control.pin()).shearLine() - control.lift();
    return Math.clamp(1.0f - (float) below / CLOSE_REACH, 0.0f, 1.0f);
  }

  private PuzzleAttempt with(
      final PickControl replacement, final int replacementPinsSet, final boolean nowOverset) {
    return new PuzzleAttempt(
        lockId, world, anchor, origin, puzzle, replacementPinsSet, nowOverset, replacement, strain);
  }

  private PuzzleAttempt withStrain(final int replacement) {
    return new PuzzleAttempt(
        lockId, world, anchor, origin, puzzle, pinsSet, overset, control, replacement);
  }
}
