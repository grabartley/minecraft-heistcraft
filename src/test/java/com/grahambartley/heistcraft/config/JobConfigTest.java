package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class JobConfigTest {

  @Test
  @DisplayName("village chests are owned and a grudge falls by 20 a day")
  void defaults() {
    assertEquals(new JobConfig(true, 20), JobConfig.DEFAULT);
  }

  @ParameterizedTest
  @CsvSource({"0,1", "1,1", "75,75", "200,200", "201,200"})
  @DisplayName("how much a grudge falls in a day is held between 1 and 200")
  void fadeIsHeld(final int given, final int kept) {
    assertEquals(kept, JobConfig.DEFAULT.withGrudgeFadePerDay(given).grudgeFadePerDay());
  }

  @Test
  @DisplayName("each wither changes only its own field")
  void withersKeepTheOtherField() {
    final JobConfig custom = new JobConfig(false, 35);

    assertEquals(new JobConfig(true, 35), custom.withVillageChestsOwned(true));
    assertEquals(new JobConfig(false, 50), custom.withGrudgeFadePerDay(50));
  }
}
