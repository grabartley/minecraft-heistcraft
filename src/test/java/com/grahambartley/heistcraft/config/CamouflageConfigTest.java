package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class CamouflageConfigTest {

  @Test
  @DisplayName("everything is on by default")
  void documentedDefaults() {
    assertTrue(CamouflageConfig.DEFAULT.hidesLock());
    assertTrue(CamouflageConfig.DEFAULT.pickByHand());
    assertTrue(CamouflageConfig.DEFAULT.copiesTinted());
  }

  private static Stream<Arguments> edits() {
    return Stream.of(
        Arguments.of(
            (UnaryOperator<CamouflageConfig>) config -> config.withHidesLock(false),
            new CamouflageConfig(false, true, true)),
        Arguments.of(
            (UnaryOperator<CamouflageConfig>) config -> config.withPickByHand(false),
            new CamouflageConfig(true, false, true)),
        Arguments.of(
            (UnaryOperator<CamouflageConfig>) config -> config.withCopiesTinted(false),
            new CamouflageConfig(true, true, false)));
  }

  @ParameterizedTest
  @MethodSource("edits")
  @DisplayName("each setting changes alone")
  void eachSettingChangesAlone(
      final UnaryOperator<CamouflageConfig> edit, final CamouflageConfig expected) {
    assertEquals(expected, edit.apply(CamouflageConfig.DEFAULT));
  }
}
