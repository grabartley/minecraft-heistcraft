package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class PickTierTest {

  private static final PickDurations STARTING = new PickDurations(40, 60, 100, 160);

  @ParameterizedTest
  @CsvSource({"GOLD,gold,40", "COPPER,copper,60", "IRON,iron,100", "DIAMOND,diamond,160"})
  @DisplayName("each tier names itself and reads its own duration")
  void eachTierDescribesItself(
      final PickTier tier, final String optionName, final int ticksInStartingDurations) {
    assertEquals(optionName, tier.optionName());
    assertEquals(ticksInStartingDurations, tier.readFrom(STARTING));
  }

  @Test
  @DisplayName("the tiers run softest to hardest, each defaulting to at least the one before it")
  void defaultsRunSoftestToHardest() {
    int softest = 0;
    for (final PickTier tier : PickTier.values()) {
      assertTrue(
          tier.defaultTicks() >= softest,
          tier + " defaults to a quicker pick than the softer metal before it");
      softest = tier.defaultTicks();
    }
  }

  @Test
  @DisplayName("netherite is absent, because no pick turns it")
  void netheriteIsNotATier() {
    assertEquals(4, PickTier.values().length);
  }

  @ParameterizedTest
  @EnumSource(PickTier.class)
  @DisplayName("setting a tier reads back exactly what was set")
  void settingATierReadsBack(final PickTier tier) {
    assertEquals(7, tier.readFrom(tier.setOn(STARTING, 7)));
  }

  @ParameterizedTest
  @EnumSource(PickTier.class)
  @DisplayName("setting a tier leaves every other tier untouched")
  void settingOneTierLeavesTheOthersAlone(final PickTier tier) {
    final PickDurations updated = tier.setOn(STARTING, 7);

    for (final PickTier other : PickTier.values()) {
      if (other != tier) {
        assertEquals(
            other.readFrom(STARTING),
            other.readFrom(updated),
            other + " changed while setting " + tier);
      }
    }
  }

  @ParameterizedTest
  @EnumSource(PickTier.class)
  @DisplayName("setting a tier to what it already is changes nothing")
  void settingATierToItsOwnValueChangesNothing(final PickTier tier) {
    assertEquals(STARTING, tier.setOn(STARTING, tier.readFrom(STARTING)));
  }
}
