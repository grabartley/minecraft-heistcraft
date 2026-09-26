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
  @CsvSource({"GOLD, 1", "COPPER, 1", "IRON, 2", "DIAMOND, 3"})
  @DisplayName("a slip costs more the harder the metal")
  void chargesASlipByMetal(final PickTier tier, final int wear) {
    assertEquals(wear, PickWear.strainOn(tier));
  }

  @Test
  @DisplayName("abandoning an attempt costs more than any single slip")
  void chargesAbandoningMoreThanASlip() {
    for (final PickTier tier : PickTier.values()) {
      assertTrue(PickWear.LETTING_GO > PickWear.strainOn(tier), tier + " slips cost too much");
    }
  }
}
