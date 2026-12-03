package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class SpanTest {

  @Test
  void sitsAroundACentre() {
    final Span span = Span.around(10, 4);
    assertEquals(new Span(8, 12), span);
    assertEquals(4, span.length());
    assertEquals(10, span.centre());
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
