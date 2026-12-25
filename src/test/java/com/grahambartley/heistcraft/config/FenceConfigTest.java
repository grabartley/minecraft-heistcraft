package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FenceConfigTest {

  @ParameterizedTest(name = "fence {0}, stolen only {1}")
  @CsvSource({"true,true,true", "true,false,false", "false,true,false", "false,false,false"})
  @DisplayName("stolen goods spend anywhere with either setting off")
  void eitherOffFreesTheMoney(
      final boolean fence, final boolean stolenOnly, final boolean refuses) {
    assertEquals(refuses, new FenceConfig(fence, 33, 100, stolenOnly).refusesStolenElsewhere());
  }
}
