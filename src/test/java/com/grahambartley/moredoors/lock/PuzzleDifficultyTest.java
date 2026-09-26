package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.config.PickTier;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class PuzzleDifficultyTest {

  @ParameterizedTest
  @EnumSource(PickTier.class)
  @DisplayName("every pickable tier has a difficulty a player can actually solve")
  void everyTierIsSolvable(final PickTier tier) {
    final PuzzleDifficulty difficulty = PuzzleDifficulty.of(tier);

    assertTrue(difficulty.pins() >= PuzzleDifficulty.FEWEST_PINS);
    assertTrue(difficulty.tolerance() >= PuzzleDifficulty.TIGHTEST_TOLERANCE);
  }

  @Test
  @DisplayName("a harder metal is never easier to pick than a softer one")
  void hardensAcrossTheTiers() {
    final List<PuzzleDifficulty> difficulties =
        PickTier.values() == null
            ? List.of()
            : java.util.Arrays.stream(PickTier.values()).map(PuzzleDifficulty::of).toList();
    for (int index = 1; index < difficulties.size(); index++) {
      final PuzzleDifficulty softer = difficulties.get(index - 1);
      final PuzzleDifficulty harder = difficulties.get(index);
      assertTrue(
          harder.tolerance() <= softer.tolerance() && harder.pins() >= softer.pins(),
          harder + " is easier than " + softer);
    }
  }

  @ParameterizedTest
  @CsvSource({"0, 10", "9, 10", "3, 0", "3, 50", "3, 80"})
  @DisplayName("a difficulty that cannot be picked or cannot be failed is refused")
  void refusesAnImpossibleDifficulty(final int pins, final int tolerance) {
    assertThrows(IllegalArgumentException.class, () -> new PuzzleDifficulty(pins, tolerance));
  }
}
