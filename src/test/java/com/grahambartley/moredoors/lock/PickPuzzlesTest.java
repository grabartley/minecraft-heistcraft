package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.config.PickTier;
import java.util.List;
import net.minecraft.util.math.random.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class PickPuzzlesTest {

  @ParameterizedTest
  @EnumSource(PickTier.class)
  @DisplayName("a generated lock has the pins and tolerance its tier calls for")
  void followsTheTiersDifficulty(final PickTier tier) {
    final PuzzleDifficulty difficulty = PuzzleDifficulty.of(tier);
    final PickPuzzle puzzle = PickPuzzles.generate(difficulty, Random.create(7));

    assertEquals(difficulty.pins(), puzzle.pins());
    assertEquals(difficulty.tolerance(), puzzle.tolerance());
  }

  @ParameterizedTest
  @EnumSource(PickTier.class)
  @DisplayName("every pin sits far enough from the ends that it can be reached")
  void keepsEveryPinReachable(final PickTier tier) {
    final PuzzleDifficulty difficulty = PuzzleDifficulty.of(tier);
    final PickPuzzle puzzle = PickPuzzles.generate(difficulty, Random.create(11));

    for (final int point : puzzle.setPoints()) {
      assertTrue(point >= difficulty.tolerance(), "pin at " + point + " is off the near end");
      assertTrue(
          point <= PuzzleDifficulty.TRACK_LENGTH - difficulty.tolerance(),
          "pin at " + point + " is off the far end");
    }
  }

  @Test
  @DisplayName("two locks are not the same lock, so a solution cannot be memorised")
  void generatesADifferentLockEachTime() {
    final PuzzleDifficulty difficulty = PuzzleDifficulty.of(PickTier.DIAMOND);
    final List<Integer> first = PickPuzzles.generate(difficulty, Random.create(1)).setPoints();
    final List<Integer> second = PickPuzzles.generate(difficulty, Random.create(2)).setPoints();

    assertNotEquals(first, second);
  }

  @Test
  @DisplayName("the same seed gives the same lock, so a test can pick it twice")
  void isDrivenEntirelyByItsRandom() {
    final PuzzleDifficulty difficulty = PuzzleDifficulty.of(PickTier.IRON);

    assertEquals(
        PickPuzzles.generate(difficulty, Random.create(42)).setPoints(),
        PickPuzzles.generate(difficulty, Random.create(42)).setPoints());
  }
}
