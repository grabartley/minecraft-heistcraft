package com.grahambartley.heistcraft.vault.site;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GameDaysTest {

  @ParameterizedTest
  @CsvSource({"0,0", "23999,0", "24000,1", "72000,3", "263999,10"})
  @DisplayName("a day is 24000 ticks and starts at dawn")
  void days(final long timeOfDay, final long day) {
    assertEquals(day, GameDays.dayOf(timeOfDay));
  }
}
