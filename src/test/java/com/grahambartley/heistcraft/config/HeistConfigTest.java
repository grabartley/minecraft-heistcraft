package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
    assertEquals(100, HeistConfig.DEFAULT.noticeSpeed());
    assertTrue(HeistConfig.DEFAULT.awarenessIndicators());
    assertEquals(60, HeistConfig.DEFAULT.markSeconds());
    assertTrue(HeistConfig.DEFAULT.interiorRerollEnabled());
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

  @ParameterizedTest
  @CsvSource({"0,25", "24,25", "25,25", "150,150", "400,400", "401,400"})
  @DisplayName("the notice speed is held between 25 and 400 percent")
  void noticeSpeedIsHeld(final int given, final int kept) {
    assertEquals(kept, HeistConfig.DEFAULT.withNoticeSpeed(given).noticeSpeed());
  }

  @ParameterizedTest
  @CsvSource({"0,10", "9,10", "10,10", "90,90", "600,600", "601,600"})
  @DisplayName("the mark time is held between 10 and 600 seconds")
  void markSecondsIsHeld(final int given, final int kept) {
    assertEquals(kept, HeistConfig.DEFAULT.withMarkSeconds(given).markSeconds());
  }

  @ParameterizedTest
  @CsvSource({"-1,0", "0,0", "15,15", "100,100", "101,100"})
  @DisplayName("the plan bonus is held between 0 and 100 percent")
  void planBonusIsHeld(final int given, final int kept) {
    assertEquals(kept, HeistConfig.DEFAULT.withPlanBonus(given).planBonus());
  }

  @Test
  @DisplayName("changing one setting keeps the others")
  void withersKeepTheOtherField() {
    final HeistConfig config = new HeistConfig(6, 300, 200, true, 90, true, 15);
    assertEquals(new HeistConfig(3, 300, 200, true, 90, true, 15), config.withCrewMaxSize(3));
    assertEquals(new HeistConfig(6, 50, 200, true, 90, true, 15), config.withSuspicionGain(50));
    assertEquals(new HeistConfig(6, 300, 50, true, 90, true, 15), config.withNoticeSpeed(50));
    assertEquals(
        new HeistConfig(6, 300, 200, false, 90, true, 15), config.withAwarenessIndicators(false));
    assertEquals(new HeistConfig(6, 300, 200, true, 30, true, 15), config.withMarkSeconds(30));
    assertEquals(
        new HeistConfig(6, 300, 200, true, 90, false, 15), config.withInteriorRerollEnabled(false));
    assertEquals(new HeistConfig(6, 300, 200, true, 90, true, 40), config.withPlanBonus(40));
  }

  @Test
  @DisplayName("building a config clamps every setting")
  void constructorClamps() {
    final HeistConfig config = new HeistConfig(99, 1, 1, true, 9999, true, 999);
    assertEquals(8, config.crewMaxSize());
    assertEquals(10, config.suspicionGain());
    assertEquals(25, config.noticeSpeed());
    assertEquals(600, config.markSeconds());
    assertEquals(100, config.planBonus());
  }
}
