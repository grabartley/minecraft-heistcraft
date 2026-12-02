package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AdvancementConfigTest {

  @Test
  @DisplayName("goals give 50 experience and challenges 100 by default")
  void documentedDefaults() {
    assertEquals(50, AdvancementConfig.DEFAULT.goalXp());
    assertEquals(100, AdvancementConfig.DEFAULT.challengeXp());
  }

  @ParameterizedTest
  @CsvSource({"-1,0", "0,0", "1000,1000", "1001,1000"})
  @DisplayName("experience outside the supported range is pulled back into it")
  void experienceIsClamped(final int requested, final int expected) {
    assertEquals(expected, new AdvancementConfig(requested, 0).goalXp());
    assertEquals(expected, new AdvancementConfig(0, requested).challengeXp());
  }

  @Test
  @DisplayName("changing one amount leaves the other alone")
  void withersKeepTheOtherValue() {
    assertEquals(new AdvancementConfig(7, 100), AdvancementConfig.DEFAULT.withGoalXp(7));
    assertEquals(new AdvancementConfig(50, 9), AdvancementConfig.DEFAULT.withChallengeXp(9));
  }
}
