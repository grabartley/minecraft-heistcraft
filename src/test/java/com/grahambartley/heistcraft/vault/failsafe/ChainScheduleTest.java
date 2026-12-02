package com.grahambartley.heistcraft.vault.failsafe;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ChainScheduleTest {

  @ParameterizedTest
  @CsvSource({"1.0,8,0", "0.34,8,0", "0.33,8,1", "0.2,8,3", "0.1,8,5", "0.0,8,8", "0.1,0,0"})
  @DisplayName("chains start to go in the last third and are all gone at zero")
  void cutsDue(final double health, final int chains, final int expected) {
    assertEquals(expected, ChainSchedule.cutsDue(health, chains));
  }
}
