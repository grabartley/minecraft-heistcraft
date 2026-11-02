package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.config.PickTier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PickFitTest {

  private static final PuzzleDifficulty LOCK = new PuzzleDifficulty(4, 18, 12, 2);

  @ParameterizedTest
  @CsvSource({
    "GOLD,COPPER,BETTER",
    "GOLD,DIAMOND,BETTER",
    "COPPER,COPPER,MATCHED",
    "IRON,IRON,MATCHED",
    "DIAMOND,DIAMOND,MATCHED",
    "IRON,COPPER,ONE_UNDER",
    "DIAMOND,IRON,ONE_UNDER",
    "DIAMOND,COPPER,FAR_UNDER"
  })
  @DisplayName("the fit is the gap between the lock's tier and the pick's rating")
  void readsTheGap(final PickTier lock, final PickTier rating, final PickFit fit) {
    assertEquals(fit, PickFit.of(lock, rating));
  }

  @Test
  @DisplayName("a matched pick plays the lock's own numbers")
  void matchedKeepsTheNumbers() {
    assertEquals(LOCK, PickFit.MATCHED.applyTo(LOCK));
  }

  @Test
  @DisplayName("a better pick only adds a little hint reach, capped at the widest a lock allows")
  void betterAddsReach() {
    assertEquals(
        new PuzzleDifficulty(4, 18 + PickFit.BETTER_PICK_EXTRA_REACH, 12, 2),
        PickFit.BETTER.applyTo(LOCK));
    assertEquals(
        PuzzleDifficulty.WIDEST_REACH,
        PickFit.BETTER
            .applyTo(new PuzzleDifficulty(4, PuzzleDifficulty.WIDEST_REACH, 12, 2))
            .reach());
  }

  @Test
  @DisplayName("one tier under halves the spot, cuts the reach and the slip, and doubles the wear")
  void oneUnderPenalises() {
    assertEquals(new PuzzleDifficulty(2, 12, 8, 4), PickFit.ONE_UNDER.applyTo(LOCK));
  }

  @Test
  @DisplayName("one tier under never leaves a lock nobody could play")
  void oneUnderStaysPlayable() {
    assertEquals(
        new PuzzleDifficulty(0, 1, 1, 2),
        PickFit.ONE_UNDER.applyTo(new PuzzleDifficulty(1, 1, 1, 1)));
  }

  @Test
  @DisplayName("two or more under is a one degree spot, almost no hint, a fast slip, triple wear")
  void farUnderPenalises() {
    final PuzzleDifficulty penalised = PickFit.FAR_UNDER.applyTo(LOCK);

    assertEquals(1, penalised.sweetWidth());
    assertEquals(PickFit.FAR_UNDER_REACH, penalised.reach());
    assertEquals(PickFit.FAR_UNDER_TICKS_TO_SLIP, penalised.ticksToSlip());
    assertEquals(6, penalised.wearPerSlip());
    assertTrue(penalised.reach() < PickFit.ONE_UNDER.applyTo(LOCK).reach());
  }
}
