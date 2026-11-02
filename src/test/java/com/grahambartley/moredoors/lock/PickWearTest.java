package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.config.PickTier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PickWearTest {

  @ParameterizedTest
  @CsvSource({"GOLD, 1", "COPPER, 1", "IRON, 3", "DIAMOND, 3"})
  @DisplayName("a slip costs more on the harder metals")
  void chargesASlipByMetal(final PickTier tier, final int wear) {
    assertEquals(wear, PickWear.strainOn(tier));
  }

  @ParameterizedTest
  @CsvSource({"0,30,1,0", "1,30,1,1", "30,30,1,1", "1,8,3,1", "3,8,3,2", "7,8,3,3", "4,5,6,5"})
  @DisplayName("leftover strain pays the slip's rate, rounded up, so only no strain is free")
  void chargesLeftoverStrain(
      final int strain, final int ticksToSlip, final int wearPerSlip, final int wear) {
    assertEquals(
        wear, PickWear.leftOver(strain, new PuzzleDifficulty(1, 10, ticksToSlip, wearPerSlip)));
  }

  @Test
  @DisplayName("abandoning an attempt costs more than any single slip")
  void chargesAbandoningMoreThanASlip() {
    for (final PickTier tier : PickTier.values()) {
      assertTrue(PickWear.LETTING_GO > PickWear.strainOn(tier), tier + " slips cost too much");
    }
  }
}
