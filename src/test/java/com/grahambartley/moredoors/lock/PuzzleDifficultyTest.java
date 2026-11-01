package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.config.PickTier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class PuzzleDifficultyTest {

  @Test
  @DisplayName("every harder metal has a narrower sweet spot, less reach, and slips sooner")
  void harderMetalsAreStrictlyHarder() {
    final PickTier[] tiers = PickTier.values();
    for (int index = 1; index < tiers.length; index++) {
      final PuzzleDifficulty softer = PuzzleDifficulty.of(tiers[index - 1]);
      final PuzzleDifficulty harder = PuzzleDifficulty.of(tiers[index]);

      assertTrue(harder.sweetSpread() < softer.sweetSpread(), tiers[index] + " is too forgiving");
      assertTrue(harder.reach() < softer.reach(), tiers[index] + " hints from too far");
      assertTrue(harder.ticksToSlip() < softer.ticksToSlip(), tiers[index] + " slips too late");
    }
  }

  @ParameterizedTest
  @CsvSource({"GOLD,21", "COPPER,13", "IRON,7", "DIAMOND,5"})
  @DisplayName("a sweet spot's width counts both sides and its centre")
  void measuresTheSweetSpot(final PickTier tier, final int width) {
    assertEquals(width, PuzzleDifficulty.of(tier).sweetWidth());
  }

  @ParameterizedTest
  @CsvSource({"-1,10,10,1", "46,10,10,1", "1,0,10,1", "1,91,10,1", "1,10,0,1", "1,10,10,0"})
  @DisplayName("a difficulty the lock could not play is refused")
  void refusesImpossibleDifficulties(
      final int spread, final int reach, final int ticks, final int wear) {
    assertThrows(
        IllegalArgumentException.class, () -> new PuzzleDifficulty(spread, reach, ticks, wear));
  }

  @ParameterizedTest
  @EnumSource(PickTier.class)
  @DisplayName("a lock on its own charges its metal's wear for a slip")
  void aLockChargesItsMetal(final PickTier tier) {
    assertEquals(PickWear.strainOn(tier), PuzzleDifficulty.of(tier).wearPerSlip());
  }

  @ParameterizedTest
  @CsvSource({"IRON,COPPER", "DIAMOND,IRON", "DIAMOND,COPPER", "GOLD,DIAMOND"})
  @DisplayName("a rated difficulty is the lock's own numbers with the pick's fit applied")
  void aRatingAppliesItsFit(final PickTier lock, final PickTier rating) {
    assertEquals(
        PickFit.of(lock, rating).applyTo(PuzzleDifficulty.of(lock)),
        PuzzleDifficulty.of(lock, rating));
  }
}
