package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class GateLeverConfigTest {

  private static final GateLeverConfig DEFAULT = GateLeverConfig.DEFAULT;

  @Test
  @DisplayName("the defaults are the ones the PRD states")
  void documentedDefaults() {
    assertEquals(new GateLeverConfig(true, 16), DEFAULT);
  }

  private static Stream<Arguments> clamped() {
    return Stream.of(
        Arguments.of(0, 1, DEFAULT.withGateLeverRange(0).gateLeverRange()),
        Arguments.of(65, 64, DEFAULT.withGateLeverRange(65).gateLeverRange()));
  }

  @ParameterizedTest(name = "{0} is pulled back to {1}")
  @MethodSource("clamped")
  @DisplayName("a value outside the supported range is pulled back into it")
  void valuesAreClamped(final int requested, final int expected, final int actual) {
    assertEquals(expected, actual);
  }

  @Test
  @DisplayName("each change leaves the other settings alone")
  void withersKeepTheRest() {
    assertEquals(new GateLeverConfig(false, 16), DEFAULT.withGateLeversEnabled(false));
    assertEquals(new GateLeverConfig(true, 24), DEFAULT.withGateLeverRange(24));
  }
}
