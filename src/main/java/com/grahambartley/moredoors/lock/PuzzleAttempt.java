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
    PickTension tension) {

  public PuzzleAttempt {
    if (lockId == null || world == null || anchor == null || origin == null || puzzle == null) {
      throw new IllegalArgumentException(
          "A puzzle attempt needs a lock, a world, a door, a player, and a puzzle");
    }
    pinsSet = Math.clamp((long) pinsSet, 0, puzzle.pins());
    tension = tension == null ? PickTension.SLACK : tension;
  }

  public static PuzzleAttempt starting(
      final UUID lockId,
      final RegistryKey<World> world,
      final BlockPos anchor,
      final Vec3d origin,
      final PickPuzzle puzzle) {
    return new PuzzleAttempt(lockId, world, anchor, origin, puzzle, 0, PickTension.SLACK);
  }

  public boolean isIn(final ServerWorld candidate) {
    return candidate != null && world.equals(candidate.getRegistryKey());
  }

  public boolean strayedFrom(final Vec3d where, final double allowance) {
    return where == null || origin.squaredDistanceTo(where) > allowance * allowance;
  }

  public PuzzleAttempt with(final PickTension replacement) {
    return new PuzzleAttempt(lockId, world, anchor, origin, puzzle, pinsSet, replacement);
  }

  public PinFeel feel() {
    return puzzle.feelAt(pinsSet, tension.position());
  }

  public boolean isSolved() {
    return pinsSet >= puzzle.pins();
  }

  public PuzzleAttempt advanced() {
    return new PuzzleAttempt(lockId, world, anchor, origin, puzzle, pinsSet + 1, tension.eased());
  }
}
