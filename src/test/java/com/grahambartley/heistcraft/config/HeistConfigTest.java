package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HeistConfigTest {

  @Test
  @DisplayName("a crew holds four players by default")
  void defaults() {
    assertEquals(4, HeistConfig.DEFAULT.crewMaxSize());
  }

  @ParameterizedTest
  @CsvSource({"1,2", "2,2", "5,5", "8,8", "9,8"})
  @DisplayName("the crew size is held between two and eight")
  void crewSizeIsHeld(final int given, final int kept) {
    assertEquals(kept, HeistConfig.DEFAULT.withCrewMaxSize(given).crewMaxSize());
  }
}
