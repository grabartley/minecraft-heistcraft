package com.grahambartley.heistcraft.plan.follow;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PlanTallyTest {

  @ParameterizedTest
  @CsvSource({
    "0, 15, 0",
    "1, 15, 1",
    "20, 15, 3",
    "21, 15, 4",
    "100, 15, 15",
    "64, 0, 0",
    "64, 100, 64",
    "2000000000, 100, 2000000000"
  })
  @DisplayName("the bonus is a share of the take, rounded up")
  void bonus(final int take, final int percent, final int expected) {
    assertEquals(expected, PlanTally.NONE.paying(take, percent).paid());
  }

  @Test
  @DisplayName("many small trips pay the same as one big one")
  void roundsOnce() {
    PlanTally tally = PlanTally.NONE;
    for (int trip = 0; trip < 100; trip++) {
      tally = tally.paying(1, 15);
    }

    assertEquals(PlanTally.NONE.paying(100, 15), tally);
    assertEquals(15, tally.paid());
  }

  @Test
  @DisplayName("a changed setting only prices what is taken after it")
  void settingChanges() {
    assertEquals(15 + 40, PlanTally.NONE.paying(100, 15).paying(100, 40).paid());
    assertEquals(40 + 5, PlanTally.NONE.paying(100, 40).paying(100, 5).paid());
  }
}
