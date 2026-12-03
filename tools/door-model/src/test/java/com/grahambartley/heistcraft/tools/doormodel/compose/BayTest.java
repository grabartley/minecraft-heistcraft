package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BayTest {

  private static Bay row(final int row) {
    return new Bay(new Span(0, 1), new Span(0, 1), 0, row, 1, 3);
  }

  @ParameterizedTest
  @CsvSource({
    "all, true, true, true",
    "top, false, false, true",
    "bottom, true, false, false",
    "upper, false, true, true",
    "lower, true, true, false"
  })
  void matchesRowsByName(
      final String which, final boolean bottom, final boolean middle, final boolean top) {
    assertEquals(bottom, row(0).matches(which));
    assertEquals(middle, row(1).matches(which));
    assertEquals(top, row(2).matches(which));
  }

  @Test
  void refusesAnUnknownName() {
    assertThrows(IllegalArgumentException.class, () -> row(0).matches("some"));
  }
}
