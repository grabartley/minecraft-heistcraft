package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.config.PickTier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PuzzleDifficultyTest {

  @Test
  @DisplayName("a harder metal never has fewer pins, a wider sweet spot, or a wider window")
  void harderMetalsAreNeverEasier() {
    final PickTier[] tiers = PickTier.values();
    for (int index = 1; index < tiers.length; index++) {
      final PuzzleDifficulty softer = PuzzleDifficulty.of(tiers[index - 1]);
      final PuzzleDifficulty harder = PuzzleDifficulty.of(tiers[index]);

      assertTrue(harder.pins() >= softer.pins(), tiers[index] + " has fewer pins");
      assertTrue(harder.sweetSpot() <= softer.sweetSpot(), tiers[index] + " is more forgiving");
      assertTrue(harder.window() <= softer.window(), tiers[index] + " has a wider window");
    }
  }

  @Test
  @DisplayName("the hardest tier is strictly harder than the softest on every axis")
  void theTiersSpanARealRange() {
    final PuzzleDifficulty gold = PuzzleDifficulty.of(PickTier.GOLD);
    final PuzzleDifficulty diamond = PuzzleDifficulty.of(PickTier.DIAMOND);

    assertTrue(diamond.pins() > gold.pins());
    assertTrue(diamond.sweetSpot() < gold.sweetSpot());
    assertTrue(diamond.window() < gold.window());
  }

  @ParameterizedTest
  @CsvSource({"0,2,2", "9,2,2", "3,0,2", "3,6,2", "3,2,0", "3,2,8"})
  @DisplayName("a difficulty no lock could be built to is refused")
  void refusesAnImpossibleDifficulty(final int pins, final int sweetSpot, final int window) {
    assertThrows(
        IllegalArgumentException.class, () -> new PuzzleDifficulty(pins, sweetSpot, window));
  }
}
