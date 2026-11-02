package com.grahambartley.moredoors.lock.pick;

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
  @CsvSource({"0,10,24,0", "1,10,24,3", "5,10,24,12", "10,10,24,24", "1,5,12,3", "20,10,24,24"})
  @DisplayName("a part full bar spends that share of what the pick has left, rounded up")
  void chargesLeftoverStrain(final int strain, final int limit, final int left, final int wear) {
    assertEquals(wear, PickWear.leftOver(strain, limit, new PickCondition(left, 24)));
  }
}
