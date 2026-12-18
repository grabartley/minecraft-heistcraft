package com.grahambartley.heistcraft.lock.pick;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.config.PickTier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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
      assertTrue(harder.ticksToSnap() < softer.ticksToSnap(), tiers[index] + " slips too late");
    }
  }

  @ParameterizedTest
  @CsvSource({"GOLD,21", "COPPER,13", "IRON,7", "DIAMOND,5"})
  @DisplayName("a sweet spot's width counts both sides and its centre")
  void measuresTheSweetSpot(final PickTier tier, final int width) {
    assertEquals(width, PuzzleDifficulty.of(tier).sweetWidth());
  }

  @ParameterizedTest
  @CsvSource({"-1,10,10", "46,10,10", "1,0,10", "1,91,10", "1,10,0"})
  @DisplayName("a difficulty the lock could not play is refused")
  void refusesImpossibleDifficulties(final int spread, final int reach, final int ticks) {
    assertThrows(IllegalArgumentException.class, () -> new PuzzleDifficulty(spread, reach, ticks));
  }

  @ParameterizedTest
  @CsvSource({"GOLD,24", "COPPER,18", "IRON,15", "DIAMOND,14"})
  @DisplayName("the strain bar fills quickly on every metal")
  void fillsQuickly(final PickTier tier, final int ticks) {
    assertEquals(ticks, PuzzleDifficulty.of(tier).ticksToSnap());
  }

  @ParameterizedTest
  @CsvSource({"IRON,COPPER", "DIAMOND,IRON", "DIAMOND,COPPER", "GOLD,DIAMOND"})
  @DisplayName("a rated difficulty is the lock's own numbers with the pick's fit applied")
  void aRatingAppliesItsFit(final PickTier lock, final PickTier rating) {
    assertEquals(
        PickFit.of(lock, rating).applyTo(PuzzleDifficulty.of(lock)),
        PuzzleDifficulty.of(lock, rating));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"GOLD,21,25", "COPPER,13,15", "IRON,7,9", "DIAMOND,5,7"})
  @DisplayName(
      "a Locksmith's sweet spot is the nearest width to 20% wider, and at least one step wider")
  void locksmithWidensTheSweetSpot(final PickTier tier, final int width, final int widened) {
    final PuzzleDifficulty lock = PuzzleDifficulty.of(tier);

    assertEquals(width, lock.sweetWidth());
    assertEquals(widened, lock.withLocksmithPerk().sweetWidth());
    assertEquals(lock.reach(), lock.withLocksmithPerk().reach());
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"GOLD,32", "COPPER,24", "IRON,20", "DIAMOND,19"})
  @DisplayName("a Locksmith's pick takes a third longer to snap, so it snaps 25% less often")
  void locksmithSnapsLessOften(final PickTier tier, final int ticks) {
    assertEquals(ticks, PuzzleDifficulty.of(tier).withLocksmithPerk().ticksToSnap());
  }

  @ParameterizedTest(name = "{0} lock, {1} pick")
  @CsvSource({"IRON,COPPER", "DIAMOND,IRON"})
  @DisplayName("a Locksmith one tier under still gets a wider sweet spot than the narrowest")
  void oneUnderStillWidens(final PickTier lock, final PickTier pick) {
    final PuzzleDifficulty oneUnder = PuzzleDifficulty.of(lock, pick);

    assertEquals(3, oneUnder.sweetWidth());
    assertEquals(5, oneUnder.withLocksmithPerk().sweetWidth());
  }

  @Test
  @DisplayName("a pick far under the lock keeps no sweet spot, even for a Locksmith")
  void farUnderStaysShut() {
    final PuzzleDifficulty farUnder = PuzzleDifficulty.of(PickTier.DIAMOND, PickTier.GOLD);

    assertEquals(0, farUnder.withLocksmithPerk().sweetSpread());
  }

  @Test
  @DisplayName("a Locksmith's sweet spot never outgrows the lock")
  void widestStaysInside() {
    final PuzzleDifficulty widest =
        new PuzzleDifficulty(PuzzleDifficulty.WIDEST_SPREAD, PuzzleDifficulty.WIDEST_REACH, 1);

    assertEquals(PuzzleDifficulty.WIDEST_SPREAD, widest.withLocksmithPerk().sweetSpread());
  }
}
