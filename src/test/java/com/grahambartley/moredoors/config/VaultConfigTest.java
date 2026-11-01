package com.grahambartley.moredoors.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class VaultConfigTest {

  private static final VaultConfig DEFAULT = VaultConfig.DEFAULT;

  @Test
  @DisplayName("the defaults are the ones the PRD states")
  void documentedDefaults() {
    assertFalse(DEFAULT.vaultsEnabled());
    assertTrue(DEFAULT.waystationEnabled());
    assertEquals(100, DEFAULT.vaultRarity());
    assertEquals(25, DEFAULT.heatStirring());
    assertEquals(60, DEFAULT.heatAlarm());
    assertEquals(90, DEFAULT.heatFailsafe());
    assertEquals(5, DEFAULT.heatResetMinutes());
    assertEquals(60, DEFAULT.disconnectHoldMinutes());
    assertEquals(1, DEFAULT.sealsPerReserve());
    assertEquals(100, DEFAULT.heatGain());
    assertEquals(100, DEFAULT.heatCooling());
    assertTrue(DEFAULT.failsafesEnabled());
    assertEquals(30, DEFAULT.failsafeWarningSeconds());
    assertTrue(DEFAULT.failsafeLavaDestroysItems());
    assertEquals(7, DEFAULT.rearmDays());
    assertTrue(DEFAULT.perPlayerLoot());
    assertEquals(180, DEFAULT.drillSeconds());
    assertEquals(3, DEFAULT.sealsRequired());
    assertEquals(5, DEFAULT.deedChance());
  }

  private static Stream<Arguments> clamped() {
    return Stream.of(
        Arguments.of(25, DEFAULT.withVaultRarity(1).vaultRarity()),
        Arguments.of(400, DEFAULT.withMintRarity(999).mintRarity()),
        Arguments.of(1, DEFAULT.withHeatResetMinutes(0).heatResetMinutes()),
        Arguments.of(240, DEFAULT.withDisconnectHoldMinutes(999).disconnectHoldMinutes()),
        Arguments.of(10, DEFAULT.withHeatGain(1).heatGain()),
        Arguments.of(0, DEFAULT.withHeatCooling(-5).heatCooling()),
        Arguments.of(5, DEFAULT.withFailsafeWarningSeconds(1).failsafeWarningSeconds()),
        Arguments.of(120, DEFAULT.withFailsafeWarningSeconds(999).failsafeWarningSeconds()),
        Arguments.of(100, DEFAULT.withRearmDays(999).rearmDays()),
        Arguments.of(30, DEFAULT.withDrillSeconds(1).drillSeconds()),
        Arguments.of(9, DEFAULT.withSealsRequired(99).sealsRequired()),
        Arguments.of(100, DEFAULT.withDeedChance(101).deedChance()));
  }

  @ParameterizedTest
  @MethodSource("clamped")
  @DisplayName("a value outside the supported range is pulled back into it")
  void clampsValues(final int expected, final int actual) {
    assertEquals(expected, actual);
  }

  @Test
  @DisplayName("bands out of order fall back to the defaults")
  void disorderedBands() {
    final VaultConfig broken = DEFAULT.withHeatStirring(95);
    assertEquals(25, broken.heatStirring());
    assertEquals(60, broken.heatAlarm());
    assertEquals(90, broken.heatFailsafe());
  }

  @Test
  @DisplayName("the band order check names the problem")
  void violations() {
    assertEquals(Optional.empty(), VaultConfig.violationOf(1, 2, 3));
    assertEquals(
        Optional.of(BoundsViolation.HEAT_BANDS_OUT_OF_ORDER), VaultConfig.violationOf(3, 2, 1));
  }

  @Test
  @DisplayName("each change leaves the other settings alone")
  void withersKeepTheRest() {
    final VaultConfig changed = DEFAULT.withFailsafesEnabled(false);
    assertFalse(changed.failsafesEnabled());
    assertEquals(DEFAULT, changed.withFailsafesEnabled(true));
  }
}
