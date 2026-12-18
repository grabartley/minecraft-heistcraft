package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HeistConfigTest {

  @Test
  @DisplayName("a crew holds four players and suspicion gains at full rate by default")
  void defaults() {
    assertEquals(4, HeistConfig.DEFAULT.crewMaxSize());
    assertEquals(100, HeistConfig.DEFAULT.suspicionGain());
  }

  @ParameterizedTest
  @CsvSource({"1,2", "2,2", "5,5", "8,8", "9,8"})
  @DisplayName("the crew size is held between two and eight")
  void crewSizeIsHeld(final int given, final int kept) {
    assertEquals(kept, HeistConfig.DEFAULT.withCrewMaxSize(given).crewMaxSize());
  }

  @ParameterizedTest
  @CsvSource({"0,10", "9,10", "10,10", "250,250", "500,500", "501,500"})
  @DisplayName("the suspicion gain is held between 10 and 500 percent")
  void suspicionGainIsHeld(final int given, final int kept) {
    assertEquals(kept, HeistConfig.DEFAULT.withSuspicionGain(given).suspicionGain());
  }

  @Test
  @DisplayName("changing one setting keeps the other")
  void withersKeepTheOtherField() {
    final HeistConfig config = new HeistConfig(6, 300);
    assertEquals(300, config.withCrewMaxSize(3).suspicionGain());
    assertEquals(6, config.withSuspicionGain(50).crewMaxSize());
  }

  @Test
  @DisplayName("building a config clamps both settings")
  void constructorClamps() {
    final HeistConfig config = new HeistConfig(99, 1);
    assertEquals(8, config.crewMaxSize());
    assertEquals(10, config.suspicionGain());
  }
}
