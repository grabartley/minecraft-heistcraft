package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SkillConfigTest {

  @Test
  @DisplayName("skills are on and pay in full by default")
  void defaults() {
    assertEquals(new SkillConfig(true, 100), SkillConfig.DEFAULT);
  }

  @ParameterizedTest
  @CsvSource({"9, 10", "10, 10", "100, 100", "500, 500", "501, 500"})
  @DisplayName("the scale stays from 10 to 500")
  void scaleLimits(final int asked, final int kept) {
    assertEquals(kept, new SkillConfig(true, asked).skillXpScale());
  }

  @ParameterizedTest
  @CsvSource({
    "200, 100, 200",
    "200, 10, 20",
    "200, 500, 1000",
    "75, 50, 38",
    "50, 33, 17",
    "0, 500, 0"
  })
  @DisplayName("the scale multiplies the experience paid, to the nearest whole number")
  void scaled(final int experience, final int scale, final int paid) {
    assertEquals(paid, new SkillConfig(true, scale).scaled(experience));
  }

  @Test
  @DisplayName("each wither changes only its own field")
  void withersKeepTheOtherField() {
    assertEquals(new SkillConfig(false, 100), SkillConfig.DEFAULT.withSkillsEnabled(false));
    assertEquals(new SkillConfig(true, 40), SkillConfig.DEFAULT.withSkillXpScale(40));
  }
}
