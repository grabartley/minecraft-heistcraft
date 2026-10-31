package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class PickPuzzleTest {

  private static final PuzzleDifficulty DIFFICULTY = new PuzzleDifficulty(5, 20, 10);
  private static final PickPuzzle PUZZLE = new PickPuzzle(100, DIFFICULTY);

  @ParameterizedTest
  @ValueSource(ints = {95, 100, 105})
  @DisplayName("anywhere inside the sweet spot turns the lock all the way")
  void theSweetSpotOpensTheLock(final int angle) {
    assertEquals(PickPuzzle.OPEN_TURN, PUZZLE.turnLimit(angle));
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 75, 125, 180})
  @DisplayName("beyond the reach the lock barely moves")
  void farAwayTheLockSticks(final int angle) {
    assertEquals(PickPuzzle.STUCK_TURN, PUZZLE.turnLimit(angle));
  }

  @Test
  @DisplayName("the closer a miss, the further the lock turns, from either side")
  void aNearMissTurnsFurther() {
    for (int off = 1; off < DIFFICULTY.reach(); off++) {
      final int nearer = PUZZLE.turnLimit(105 + off);
      assertEquals(nearer, PUZZLE.turnLimit(95 - off));
      assertTrue(nearer > PUZZLE.turnLimit(105 + off + 1), "no step down at " + off);
    }
  }

  @Test
  @DisplayName("no miss ever reaches the turn that opens the lock")
  void aMissNeverOpens() {
    for (int angle = 0; angle <= PuzzleDifficulty.ANGLE_TOP; angle++) {
      final boolean inside = Math.abs(angle - 100) <= DIFFICULTY.sweetSpread();
      assertEquals(inside, PUZZLE.turnLimit(angle) >= PickPuzzle.OPEN_TURN, "at " + angle);
    }
  }

  @ParameterizedTest
  @ValueSource(ints = {-1, 181})
  @DisplayName("a sweet spot outside the pick's sweep is refused")
  void refusesAnUnreachableSweetSpot(final int sweetSpot) {
    assertThrows(IllegalArgumentException.class, () -> new PickPuzzle(sweetSpot, DIFFICULTY));
  }

  @ParameterizedTest
  @CsvSource({"90"})
  @DisplayName("a lock with no difficulty is refused")
  void refusesAMissingDifficulty(final int sweetSpot) {
    assertThrows(IllegalArgumentException.class, () -> new PickPuzzle(sweetSpot, null));
  }
}
