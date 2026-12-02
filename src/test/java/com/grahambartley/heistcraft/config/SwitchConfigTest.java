package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class SwitchConfigTest {

  private static final SwitchConfig DEFAULT = SwitchConfig.DEFAULT;

  @Test
  @DisplayName("the defaults are the ones the PRD states")
  void documentedDefaults() {
    assertEquals(new SwitchConfig(true, 100, true, true), DEFAULT);
  }

  private static Stream<Arguments> clamped() {
    return Stream.of(
        Arguments.of(19, 20, DEFAULT.withKeyholePulseTicks(19).keyholePulseTicks()),
        Arguments.of(1201, 1200, DEFAULT.withKeyholePulseTicks(1201).keyholePulseTicks()));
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
    assertEquals(new SwitchConfig(false, 100, true, true), DEFAULT.withKeyholesEnabled(false));
    assertEquals(new SwitchConfig(true, 40, true, true), DEFAULT.withKeyholePulseTicks(40));
    assertEquals(new SwitchConfig(true, 100, false, true), DEFAULT.withKeyholeLatchEnabled(false));
    assertEquals(
        new SwitchConfig(true, 100, true, false), DEFAULT.withKeyholePickingEnabled(false));
  }
}
