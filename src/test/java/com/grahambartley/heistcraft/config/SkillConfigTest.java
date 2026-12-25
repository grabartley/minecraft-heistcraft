package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SkillConfigTest {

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
}
