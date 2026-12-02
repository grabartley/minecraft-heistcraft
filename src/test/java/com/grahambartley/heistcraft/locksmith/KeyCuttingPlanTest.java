package com.grahambartley.heistcraft.locksmith;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.OptionalInt;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class KeyCuttingPlanTest {

  private static Stream<Arguments> plans() {
    return Stream.of(
        Arguments.of(true, 1, OptionalInt.empty(), KeyCuttingPlan.ADD),
        Arguments.of(true, 1, OptionalInt.of(1), KeyCuttingPlan.KEEP),
        Arguments.of(true, 3, OptionalInt.of(1), KeyCuttingPlan.REPRICE),
        Arguments.of(false, 1, OptionalInt.of(1), KeyCuttingPlan.REMOVE),
        Arguments.of(false, 1, OptionalInt.empty(), KeyCuttingPlan.KEEP));
  }

  @ParameterizedTest(name = "enabled {0}, price {1}, offered {2}")
  @MethodSource("plans")
  @DisplayName("the row follows the settings each time a trade opens")
  void followsTheSettings(
      final boolean enabled,
      final int emeralds,
      final OptionalInt offered,
      final KeyCuttingPlan expected) {
    assertEquals(expected, KeyCuttingPlan.of(enabled, emeralds, offered));
  }
}
