package com.grahambartley.heistcraft.vault.kit.hook;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.bag.Burden;
import com.grahambartley.shared.grapple.api.GrappleEnding;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class GrapplingHookRulesTest {

  private static final double CLOSE = 1.0E-9;

  @Test
  @DisplayName("a hook reaches 24 blocks, lasts 64 uses and rests for 2 seconds")
  void theNumbers() {
    assertEquals(24.0, GrapplingHookRules.RANGE);
    assertEquals(64, GrapplingHookRules.USES);
    assertEquals(2 * 20, GrapplingHookRules.COOLDOWN_TICKS);
  }

  @ParameterizedTest(name = "{0}: top speed {1}, acceleration {2}")
  @CsvSource({"NONE, 2.0, 0.5", "SLOWED, 1.8, 0.45", "DRAGGED, 1.5, 0.375"})
  @DisplayName("a loot bag slows the pull by the same share as it slows walking")
  void aBagSlowsThePull(final Burden burden, final double topSpeed, final double acceleration) {
    assertEquals(topSpeed, GrapplingHookRules.topSpeed(burden), CLOSE);
    assertEquals(acceleration, GrapplingHookRules.acceleration(burden), CLOSE);
  }

  @ParameterizedTest(name = "{0} costs nothing")
  @EnumSource(
      value = GrappleEnding.class,
      names = {"BLOCKED", "OUT_OF_TIME"})
  @DisplayName("a pull that could not get there costs no use")
  void aFailedPullIsFree(final GrappleEnding ending) {
    assertFalse(GrapplingHookRules.costsAUse(ending));
  }

  @ParameterizedTest(name = "{0} costs a use")
  @EnumSource(
      value = GrappleEnding.class,
      names = {"BLOCKED", "OUT_OF_TIME"},
      mode = EnumSource.Mode.EXCLUDE)
  @DisplayName("every other pull costs one use")
  void anyOtherPullCosts(final GrappleEnding ending) {
    assertTrue(GrapplingHookRules.costsAUse(ending));
  }

  @ParameterizedTest(name = "{0} of {1} uses: spent {2}")
  @CsvSource({"0, 64, false", "63, 64, false", "64, 64, true"})
  @DisplayName("a hook is spent once every use is gone")
  void spent(final int damage, final int uses, final boolean spent) {
    assertEquals(spent, GrapplingHookRules.isSpent(damage, uses));
  }

  @ParameterizedTest(name = "a hook that reaches {0} is heard within {1}")
  @CsvSource({"24.0, 26", "32.0, 34"})
  @DisplayName("the player who fires hears the hook catch at any range")
  void heardByTheShooter(final double range, final int blocks) {
    assertEquals(blocks, GrapplingHookRules.heardWithin(range));
  }

  @Test
  @DisplayName("holding use with nothing in reach clanks twice a second at most")
  void clanksAreSpaced() {
    assertFalse(GrapplingHookRules.clanksAgain(100, 109));
    assertTrue(GrapplingHookRules.clanksAgain(100, 110));
  }
}
