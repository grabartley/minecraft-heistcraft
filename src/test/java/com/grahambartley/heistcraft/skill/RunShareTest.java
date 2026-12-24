package com.grahambartley.heistcraft.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RunShareTest {

  @ParameterizedTest
  @CsvSource({
    "200, true, 0, 200",
    "200, false, 0, 50",
    "200, false, 50, 0",
    "200, true, 50, 150",
    "200, true, 200, 0",
    "200, false, 200, 0",
    "300, false, 0, 75",
    "400, false, 0, 100",
    "600, false, 0, 150",
    "700, false, 0, 175",
    "900, false, 0, 225",
    "900, true, 225, 675",
    "0, true, 0, 0"
  })
  @DisplayName("a run pays a quarter once, and success pays what is left of the full amount")
  void due(final int full, final boolean succeeded, final int alreadyPaid, final int due) {
    assertEquals(due, RunShare.due(full, succeeded, alreadyPaid));
  }
}
