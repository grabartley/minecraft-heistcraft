package com.grahambartley.heistcraft.camouflage;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CopyableLooksTest {

  @ParameterizedTest(name = "cube {0}, model {1}, glows {2}, door {3}, tinted {4}, allowed {5}")
  @CsvSource({
    "true, true, false, false, false, true, true",
    "false, true, false, false, false, true, false",
    "true, false, false, false, false, true, false",
    "true, true, true, false, false, true, false",
    "true, true, false, true, false, true, false",
    "true, true, false, false, true, true, true",
    "true, true, false, false, true, false, false",
    "true, true, false, false, false, false, true"
  })
  @DisplayName("only a plain solid opaque cube copies, and a tinted one only when allowed")
  void judges(
      final boolean cube,
      final boolean model,
      final boolean glows,
      final boolean door,
      final boolean tinted,
      final boolean allowed,
      final boolean expected) {
    assertEquals(expected, CopyableLooks.judge(cube, model, glows, door, tinted, allowed));
  }
}
