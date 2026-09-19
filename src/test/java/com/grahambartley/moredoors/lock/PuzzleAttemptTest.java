package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PuzzleAttemptTest {

  private static final UUID LOCK = UUID.fromString("11111111-2222-3333-4444-555555555555");
  private static final BlockPos DOOR = new BlockPos(4, 65, 9);
  private static final PickPuzzle PUZZLE = new PickPuzzle(List.of(20, 55), 5);

  private static PuzzleAttempt starting() {
    return PuzzleAttempt.starting(LOCK, DOOR, PUZZLE);
  }

  @ParameterizedTest
  @CsvSource({"0, 20, SET", "0, 24, SET", "0, 40, BINDING", "1, 55, BINDING", "2, 20, BINDING"})
  @DisplayName("only the pin the player is actually on, at its own set point, sets")
  void judgesEachSubmission(final int pin, final int position, final PinOutcome expected) {
    assertEquals(expected, starting().judge(pin, position));
  }

  @Test
  @DisplayName("setting the last pin solves the lock rather than merely setting a pin")
  void solvesOnTheLastPin() {
    assertEquals(PinOutcome.SOLVED, starting().advanced().judge(1, 55));
  }

  @Test
  @DisplayName("an attempt counts the pins it has set")
  void countsThePinsItHasSet() {
    assertEquals(0, starting().pinsSet());
    assertEquals(1, starting().advanced().pinsSet());
    assertTrue(starting().advanced().advanced().isSolved());
    assertFalse(starting().advanced().isSolved());
  }

  @Test
  @DisplayName("an attempt cannot set more pins than the lock has")
  void neverSetsMorePinsThanTheLockHas() {
    assertEquals(PUZZLE.pins(), starting().advanced().advanced().advanced().pinsSet());
  }

  @Test
  @DisplayName("a submission is refused until the cooldown since the last one has passed")
  void holdsOffASecondSubmission() {
    final PuzzleAttempt submitted = starting().submittedAt(100L);

    assertTrue(starting().canSubmitAt(0L));
    assertFalse(submitted.canSubmitAt(100L + PuzzleAttempt.COOLDOWN_TICKS - 1));
    assertTrue(submitted.canSubmitAt(100L + PuzzleAttempt.COOLDOWN_TICKS));
  }

  @Test
  @DisplayName("setting a pin keeps the cooldown the submission started")
  void carriesTheCooldownForward() {
    assertEquals(100L, starting().submittedAt(100L).advanced().lastSubmitTick());
  }

  @Test
  @DisplayName("an attempt without a lock, a door, or a puzzle is refused")
  void refusesAnIncompleteAttempt() {
    assertThrows(IllegalArgumentException.class, () -> new PuzzleAttempt(null, DOOR, PUZZLE, 0, 0));
    assertThrows(IllegalArgumentException.class, () -> new PuzzleAttempt(LOCK, null, PUZZLE, 0, 0));
    assertThrows(IllegalArgumentException.class, () -> new PuzzleAttempt(LOCK, DOOR, null, 0, 0));
  }
}
