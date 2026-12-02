package com.grahambartley.heistcraft.frame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class RectangleSearchTest {

  private static final RectangleSearch.Limits LIMITS = new RectangleSearch.Limits(1, 5, 1, 5);

  static Stream<Arguments> shapes() {
    return Stream.of(
        Arguments.of(new int[] {3}, 0, 0, 1, 3),
        Arguments.of(new int[] {2, 2, 2}, 1, 0, 3, 2),
        Arguments.of(new int[] {5, 1, 1}, 0, 0, 1, 5),
        Arguments.of(new int[] {1, 4, 4, 1}, 1, 1, 2, 4),
        Arguments.of(new int[] {5, 5, 5, 5, 5, 5, 5, 5, 5}, 4, 2, 5, 5));
  }

  @ParameterizedTest
  @MethodSource("shapes")
  @DisplayName("the biggest rectangle over the clicked column wins")
  void findsTheBiggest(
      final int[] heights, final int clicked, final int start, final int width, final int height) {
    final RectangleSearch.Found found =
        RectangleSearch.largest(heights, clicked, LIMITS).orElseThrow();

    assertEquals(start, found.start());
    assertEquals(width, found.width());
    assertEquals(height, found.height());
  }

  @Test
  @DisplayName("the clicked column has to reach the minimum")
  void refusesAShortColumn() {
    assertTrue(
        RectangleSearch.largest(new int[] {1}, 0, new RectangleSearch.Limits(1, 5, 2, 5))
            .isEmpty());
  }

  @Test
  @DisplayName("a rectangle narrower than the minimum does not count")
  void refusesANarrowRun() {
    assertTrue(
        RectangleSearch.largest(new int[] {3, 0}, 0, new RectangleSearch.Limits(2, 5, 1, 5))
            .isEmpty());
  }
}
