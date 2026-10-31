package com.grahambartley.moredoors.camouflage;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CamouflagePickDecisionTest {

  @ParameterizedTest
  @CsvSource({
    "true, true, true, true, true, true",
    "false, true, true, true, true, false",
    "true, false, true, true, true, false",
    "true, true, false, true, true, false",
    "true, true, true, false, true, false",
    "true, true, true, true, false, false"
  })
  @DisplayName("a look is picked only by a sneaking player who may edit, with a copyable block")
  void picks(
      final boolean door,
      final boolean sneaking,
      final boolean mayEdit,
      final boolean enabled,
      final boolean copyable,
      final boolean expected) {
    assertEquals(
        expected, CamouflagePickDecision.picks(door, sneaking, mayEdit, enabled, copyable));
  }
}
