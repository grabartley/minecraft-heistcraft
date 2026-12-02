package com.grahambartley.heistcraft.vault.deed;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DeedRulesTest {

  @ParameterizedTest
  @CsvSource({
    "true,5,0.04,true",
    "true,5,0.06,false",
    "false,100,0.0,false",
    "true,0,0.0,false",
    "true,100,0.99,true"
  })
  void aDeedRollsAtItsChanceWhileDeedsAreOn(
      final boolean enabled, final int chance, final float roll, final boolean rolled) {
    assertEquals(rolled, DeedRules.rolled(enabled, chance, roll));
  }

  @ParameterizedTest
  @CsvSource({
    "false,true,true,true,DISABLED",
    "true,false,true,true,WRONG_VAULT",
    "true,true,false,true,NOT_QUIET",
    "true,true,true,false,ASK_TO_CONFIRM",
    "true,true,true,true,RETIRE"
  })
  void aDeedWorksOnlyOnItsOwnQuietVaultAndAsksFirst(
      final boolean enabled,
      final boolean own,
      final boolean quiet,
      final boolean confirming,
      final DeedRules.Verdict verdict) {
    assertEquals(verdict, DeedRules.judge(enabled, own, quiet, confirming));
  }
}
