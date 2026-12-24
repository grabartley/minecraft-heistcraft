package com.grahambartley.heistcraft.vault.result;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HeistOutcomeTest {

  @ParameterizedTest
  @CsvSource({
    "false, false, GOT_AWAY",
    "true, false, CLEANED_OUT",
    "false, true, NOT_A_SCRATCH",
    "true, true, PERFECT_JOB"
  })
  @DisplayName("the lowest row of the table that fits is the result")
  void named(final boolean loot, final boolean clean, final HeistOutcome expected) {
    assertEquals(expected, HeistOutcome.of(loot, clean));
  }
}
