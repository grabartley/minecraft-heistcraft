package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PuzzleAttemptTest {

  private static final UUID LOCK = UUID.fromString("11111111-2222-3333-4444-555555555555");
  private static final BlockPos DOOR = new BlockPos(4, 65, 9);
  private static final PickPuzzle PUZZLE = new PickPuzzle(List.of(20, 55), 5);

  private static final Vec3d STOOD = new Vec3d(4.5, 65.0, 10.5);

  private static PuzzleAttempt starting() {
    return PuzzleAttempt.starting(LOCK, World.OVERWORLD, DOOR, STOOD, PUZZLE);
  }

  @Test
  @DisplayName("an attempt counts the pins it has set")
  void countsThePinsItHasSet() {
    assertEquals(0, starting().pinsSet());
    assertEquals(1, starting().advanced().pinsSet());
    assertEquals(PUZZLE.pins(), starting().advanced().advanced().pinsSet());
  }

  @Test
  @DisplayName("an attempt cannot set more pins than the lock has")
  void neverSetsMorePinsThanTheLockHas() {
    assertEquals(PUZZLE.pins(), starting().advanced().advanced().advanced().pinsSet());
  }

  @Test
  @DisplayName("an attempt knows when the player has wandered away from where they started")
  void noticesAPlayerStraying() {
    assertFalse(starting().strayedFrom(STOOD.add(1.0, 0.0, 0.0), 2.0));
    assertTrue(starting().strayedFrom(STOOD.add(8.0, 0.0, 0.0), 2.0));
    assertTrue(starting().strayedFrom(null, 2.0));
  }

  @Test
  @DisplayName("an attempt without a world is refused, so a door in another dimension is not read")
  void refusesAnAttemptWithoutAWorld() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new PuzzleAttempt(LOCK, null, DOOR, STOOD, PUZZLE, 0, PickTension.SLACK));
    assertFalse(starting().isIn(null));
  }

  @Test
  @DisplayName("an attempt without a player is refused")
  void refusesAnAttemptWithoutAPlayer() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new PuzzleAttempt(LOCK, World.OVERWORLD, DOOR, null, PUZZLE, 0, PickTension.SLACK));
  }

  @Test
  @DisplayName("an attempt without a lock, a door, or a puzzle is refused")
  void refusesAnIncompleteAttempt() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new PuzzleAttempt(null, World.OVERWORLD, DOOR, STOOD, PUZZLE, 0, PickTension.SLACK));
    assertThrows(
        IllegalArgumentException.class,
        () -> new PuzzleAttempt(LOCK, World.OVERWORLD, null, STOOD, PUZZLE, 0, PickTension.SLACK));
    assertThrows(
        IllegalArgumentException.class,
        () -> new PuzzleAttempt(LOCK, World.OVERWORLD, DOOR, STOOD, null, 0, PickTension.SLACK));
  }

  @Test
  @DisplayName("an attempt feels for the pin it is on, not for one already set")
  void feelsForThePinItIsOn() {
    final PuzzleAttempt attempt = starting().with(PickTension.SLACK.movedTo(20, true));

    assertEquals(PinFeel.BINDING, attempt.feel());
    assertEquals(PinFeel.COLD, attempt.advanced().with(attempt.tension()).feel());
  }

  @Test
  @DisplayName("setting the last pin solves the lock")
  void solvesOnTheLastPin() {
    assertFalse(starting().isSolved());
    assertFalse(starting().advanced().isSolved());
    assertTrue(starting().advanced().advanced().isSolved());
  }

  @Test
  @DisplayName("setting a pin lets go of the hold that set it")
  void easesTheHoldOnceThePinSets() {
    final PuzzleAttempt held =
        starting().with(PickTension.SLACK.movedTo(20, true).worked(PinFeel.BINDING));

    assertEquals(0.0f, held.advanced().tension().settleProgress());
  }
}
