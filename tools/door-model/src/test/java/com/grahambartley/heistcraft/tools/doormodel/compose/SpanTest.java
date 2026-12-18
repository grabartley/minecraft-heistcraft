package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SpanTest {

  @ParameterizedTest
  @CsvSource({"10, 4, 8, 12", "0.5, 1, 0, 1", "16, 0, 16, 16"})
  void sitsAroundACentre(
      final double centre, final double thickness, final double from, final double to) {
    final Span span = Span.around(centre, thickness);
    assertEquals(new Span(from, to), span);
    assertEquals(thickness, span.length());
    assertEquals(centre, span.centre());
  }

  @ParameterizedTest
  @CsvSource({"0.5, 2, 10", "0.0, 2, 2", "1.0, 3, 17", "0.33, 0, 6.5"})
  void placesAShareOfItselfKeptAMarginInside(
      final double share, final double margin, final double expected) {
    assertEquals(expected, new Span(0, 20).at(share, margin));
  }

  @Test
  void shrinksAtBothEnds() {
    assertEquals(new Span(9, 11), new Span(8, 12).shrunk(1));
  }

  @Test
  void cannotEndBeforeItStarts() {
    assertThrows(IllegalArgumentException.class, () -> new Span(2, 1));
  }
}
