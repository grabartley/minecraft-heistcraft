package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.config.PickTier;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.util.math.random.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class PickPuzzlesTest {

  @ParameterizedTest
  @EnumSource(PickTier.class)
  @DisplayName("a generated lock has the pins and window its tier calls for")
  void followsTheTiersDifficulty(final PickTier tier) {
    final PuzzleDifficulty difficulty = PuzzleDifficulty.of(tier);
    final PickPuzzle puzzle = PickPuzzles.generate(difficulty, Random.create(7));

    assertEquals(difficulty.pins(), puzzle.size());
    assertEquals(difficulty.window(), puzzle.window());
  }

  @ParameterizedTest
  @EnumSource(PickTier.class)
  @DisplayName("every pin binds under exactly as many tension levels as its tier allows")
  void everySweetSpotIsTheTiersWidth(final PickTier tier) {
    final PuzzleDifficulty difficulty = PuzzleDifficulty.of(tier);
    for (int seed = 0; seed < 50; seed++) {
      for (final LockPin pin : PickPuzzles.generate(difficulty, Random.create(seed)).pins()) {
        assertEquals(difficulty.sweetSpot(), pin.heaviest() - pin.lightest() + 1);
      }
    }
  }

  @ParameterizedTest
  @EnumSource(PickTier.class)
  @DisplayName("no one tension level binds every pin a tier can generate, so tension is a choice")
  void noTensionFitsEveryPin(final PickTier tier) {
    final PuzzleDifficulty difficulty = PuzzleDifficulty.of(tier);
    int lightestOfAll = 1;
    int heaviestOfAll = PuzzleDifficulty.MOST_TENSION;
    for (int seed = 0; seed < 200; seed++) {
      for (final LockPin pin : PickPuzzles.generate(difficulty, Random.create(seed)).pins()) {
        lightestOfAll = Math.max(lightestOfAll, pin.lightest());
        heaviestOfAll = Math.min(heaviestOfAll, pin.heaviest());
      }
    }

    assertTrue(lightestOfAll > heaviestOfAll, tier + " pins all bind at one tension");
  }

  @Test
  @DisplayName("pins do not always bind left to right, so the order has to be found")
  void theBindingOrderIsShuffled() {
    final PuzzleDifficulty difficulty = PuzzleDifficulty.of(PickTier.DIAMOND);
    final Set<Object> orders = new HashSet<>();
    for (int seed = 0; seed < 20; seed++) {
      orders.add(PickPuzzles.generate(difficulty, Random.create(seed)).bindingOrder());
    }

    assertTrue(orders.size() > 1, "every lock bound in the same order");
  }

  @Test
  @DisplayName("pins in the same lock do not all want the same tension")
  void sweetSpotsDifferPerPin() {
    final PuzzleDifficulty difficulty = PuzzleDifficulty.of(PickTier.DIAMOND);
    final Set<Integer> lightest = new HashSet<>();
    for (final LockPin pin : PickPuzzles.generate(difficulty, Random.create(3)).pins()) {
      lightest.add(pin.lightest());
    }

    assertTrue(lightest.size() > 1, "every pin wanted the same tension");
  }

  @Test
  @DisplayName("two locks are not the same lock, so a solution cannot be memorised")
  void generatesADifferentLockEachTime() {
    final PuzzleDifficulty difficulty = PuzzleDifficulty.of(PickTier.DIAMOND);

    assertNotEquals(
        PickPuzzles.generate(difficulty, Random.create(1)),
        PickPuzzles.generate(difficulty, Random.create(2)));
  }

  @Test
  @DisplayName("the same seed gives the same lock, so a test can pick it twice")
  void isDrivenEntirelyByItsRandom() {
    final PuzzleDifficulty difficulty = PuzzleDifficulty.of(PickTier.IRON);

    assertEquals(
        PickPuzzles.generate(difficulty, Random.create(42)),
        PickPuzzles.generate(difficulty, Random.create(42)));
  }
}
