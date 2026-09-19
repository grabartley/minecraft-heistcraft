package com.grahambartley.moredoors.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.moredoors.config.PickTier;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.PuzzleDifficulty;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class LockpickingScreenDataTest {

  @ParameterizedTest
  @EnumSource(PickTier.class)
  @DisplayName("the screen is told the pins and tolerance its tier calls for")
  void carriesTheTiersDifficulty(final PickTier tier) {
    final PuzzleDifficulty difficulty = PuzzleDifficulty.of(tier);
    final LockpickingScreenData data = LockpickingScreenData.of(LockMetal.IRON, difficulty);

    assertEquals(difficulty.pins(), data.pins());
    assertEquals(difficulty.tolerance(), data.tolerance());
    assertEquals(LockMetal.IRON, data.metal());
  }

  @Test
  @DisplayName("a screen without a metal is refused")
  void refusesAScreenWithoutAMetal() {
    assertThrows(IllegalArgumentException.class, () -> new LockpickingScreenData(null, 3, 5));
  }

  @Test
  @DisplayName("pins and tolerance from a hostile packet are pulled into the possible range")
  void clampsAnImpossibleScreen() {
    final LockpickingScreenData data = new LockpickingScreenData(LockMetal.GOLD, 900, 900);

    assertEquals(PuzzleDifficulty.MOST_PINS, data.pins());
    assertEquals(PuzzleDifficulty.TRACK_LENGTH, data.tolerance());
    assertEquals(
        PuzzleDifficulty.FEWEST_PINS, new LockpickingScreenData(LockMetal.GOLD, -4, -4).pins());
  }
}
