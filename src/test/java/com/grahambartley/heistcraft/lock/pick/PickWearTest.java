package com.grahambartley.heistcraft.lock.pick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PickWearTest {

  @ParameterizedTest
  @CsvSource({"10,24,24,10", "10,12,24,5", "10,6,24,3", "10,1,24,1", "8,10,10,8"})
  @DisplayName("a worn pick reaches a full bar sooner, in step with what it has left")
  void scalesTheBarByCondition(final int ticks, final int left, final int total, final int limit) {
    assertEquals(
        limit,
        PickWear.strainLimit(new PuzzleDifficulty(1, 10, ticks), new PickCondition(left, total)));
  }

  @ParameterizedTest
  @CsvSource({
    "0,24,24,0.0",
    "5,24,24,0.5",
    "0,12,24,0.5",
    "5,12,24,1.0",
    "2,12,24,0.7",
    "0,6,24,0.7",
    "9,6,24,1.0",
    "0,0,24,0.9"
  })
  @DisplayName("the bar starts with the share a pick has already spent and fills from there")
  void showsWornShareOnTheBar(
      final int strain, final int left, final int total, final float shown) {
    assertEquals(
        shown,
        PickWear.shownStrain(
            strain, new PuzzleDifficulty(1, 10, 10), new PickCondition(left, total)));
  }

  @ParameterizedTest
  @CsvSource({"0,10,24,0", "1,10,24,3", "5,10,24,12", "10,10,24,24", "1,5,12,3", "20,10,24,24"})
  @DisplayName("a part full bar spends that share of what the pick has left, rounded up")
  void chargesLeftoverStrain(final int strain, final int limit, final int left, final int wear) {
    assertEquals(wear, PickWear.leftOver(strain, limit, new PickCondition(left, 24)));
  }
}
