package com.grahambartley.heistcraft.vault.heat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LoudMovementTest {

  @ParameterizedTest
  @CsvSource({
    "true,true,false,false,true",
    "false,true,false,false,false",
    "true,false,false,false,false",
    "true,true,true,false,false",
    "true,true,false,true,false"
  })
  @DisplayName("only a sprint on a hard floor with nothing masking it is loud")
  void loud(
      final boolean sprinting,
      final boolean ground,
      final boolean soft,
      final boolean masked,
      final boolean expected) {
    assertEquals(expected, LoudMovement.isLoud(sprinting, ground, soft, masked));
  }
}
